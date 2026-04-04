package com.libitrack.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.libitrack.R;
import com.libitrack.model.Table;
import com.libitrack.viewmodel.ReservationViewModel;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * ReservationActivity
 * Permet à l'étudiant de :
 *  - Voir les tables libres
 *  - Faire une réservation
 *  - Effectuer son check-in
 *  - Effectuer son check-out
 */
public class ReservationActivity extends AppCompatActivity {

    private ReservationViewModel viewModel;

    private Spinner     spinnerTables;
    private Button      btnReserver, btnCheckIn, btnCheckOut;
    private ProgressBar progressBar;
    private TextView    tvStatus;

    private List<Table>   tablesList    = new ArrayList<>();
    private String        idReservation = null;
    private String        idTable       = null;

    // ID de la bibliothèque (à passer via Intent dans une vraie appli)
    private static final String ID_LIBRARY = "biblio_principale";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation);

        viewModel    = new ViewModelProvider(this).get(ReservationViewModel.class);

        spinnerTables = findViewById(R.id.spinnerTables);
        btnReserver   = findViewById(R.id.btnReserver);
        btnCheckIn    = findViewById(R.id.btnCheckIn);
        btnCheckOut   = findViewById(R.id.btnCheckOut);
        progressBar   = findViewById(R.id.progressBar);
        tvStatus      = findViewById(R.id.tvStatus);

        setupObservers();
        viewModel.loadFreeTables(ID_LIBRARY);

        // ── Bouton Réserver ──────────────────────────────────────
        btnReserver.setOnClickListener(v -> {
            if (tablesList.isEmpty()) {
                Toast.makeText(this, "Aucune table disponible.", Toast.LENGTH_SHORT).show();
                return;
            }
            Table selected = tablesList.get(spinnerTables.getSelectedItemPosition());
            String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

            // Réservation pour la prochaine heure
            Calendar debut = Calendar.getInstance();
            Calendar fin   = Calendar.getInstance();
            fin.add(Calendar.HOUR_OF_DAY, 2);

            viewModel.createReservation(
                    uid,
                    selected.getIdTable(),
                    new Timestamp(debut.getTime()),
                    new Timestamp(fin.getTime())
            );
        });

        // ── Bouton Check-In ──────────────────────────────────────
        btnCheckIn.setOnClickListener(v -> {
            if (idReservation == null || idTable == null) {
                Toast.makeText(this, "Aucune réservation active.", Toast.LENGTH_SHORT).show();
                return;
            }
            viewModel.checkIn(idReservation, idTable);
        });

        // ── Bouton Check-Out ─────────────────────────────────────
        btnCheckOut.setOnClickListener(v -> {
            if (idReservation == null || idTable == null) {
                Toast.makeText(this, "Aucune réservation active.", Toast.LENGTH_SHORT).show();
                return;
            }
            viewModel.checkOut(idReservation, idTable);
        });
    }

    private void setupObservers() {

        // Tables libres → remplir le Spinner
        viewModel.getFreeTables().observe(this, tables -> {
            tablesList = tables;
            List<String> labels = new ArrayList<>();
            for (Table t : tables) {
                labels.add("Table n°" + t.getNumero());
            }
            spinnerTables.setAdapter(new ArrayAdapter<>(
                    this, android.R.layout.simple_spinner_item, labels));
        });

        // Messages de statut → réagir selon le résultat
        viewModel.getStatusMessage().observe(this, msg -> {
            if (msg == null) return;

            if (msg.startsWith("RESERVATION_CONFIRMED:")) {
                idReservation = msg.replace("RESERVATION_CONFIRMED:", "");
                idTable = tablesList.isEmpty() ? null :
                        tablesList.get(spinnerTables.getSelectedItemPosition()).getIdTable();
                tvStatus.setText("✅ Réservation confirmée ! ID : " + idReservation);
                btnCheckIn.setEnabled(true);
                btnReserver.setEnabled(false);
                // Écouter la réservation en temps réel
                viewModel.listenToActiveReservation(idReservation);

            } else if (msg.equals("CHECKIN_CONFIRMED")) {
                tvStatus.setText("✅ Check-in effectué. Bonne session !");
                btnCheckIn.setEnabled(false);
                btnCheckOut.setEnabled(true);

            } else if (msg.equals("CHECKOUT_CONFIRMED")) {
                tvStatus.setText("👋 Check-out effectué. À bientôt !");
                idReservation = null;
                idTable       = null;
                btnCheckOut.setEnabled(false);
                btnReserver.setEnabled(true);
                viewModel.loadFreeTables(ID_LIBRARY);

            } else if (msg.startsWith("ERREUR:")) {
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
            }
        });

        // Réservation en temps réel → détecter annulation automatique par Cloud Functions
        viewModel.getActiveReservation().observe(this, reservation -> {
            if (reservation != null && reservation.getStatus().equals("annulée")) {
                tvStatus.setText("❌ Votre réservation a été annulée automatiquement (absence > 30 min).");
                idReservation = null;
                idTable       = null;
                btnCheckOut.setEnabled(false);
                btnReserver.setEnabled(true);
            }
        });

        // Chargement
        viewModel.getIsLoading().observe(this, loading ->
                progressBar.setVisibility(loading ? View.VISIBLE : View.GONE));
    }
}
