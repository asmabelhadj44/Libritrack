package com.libitrack.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.libitrack.R;
import com.libitrack.model.Reservation;
import com.libitrack.viewmodel.ReservationViewModel;

import java.text.SimpleDateFormat;
import java.util.Locale;

/**
 * ReservationDetailActivity
 * Affiche les détails complets d'une réservation :
 *  - Statut en temps réel
 *  - Heure de début / fin
 *  - Check-in time / lastPresenceTime
 *  - Boutons Check-In et Check-Out contextuels
 *  - Lien vers le simulateur capteur (pour les tests)
 */
public class ReservationDetailActivity extends AppCompatActivity {

    public static final String EXTRA_RESERVATION_ID = "extra_reservation_id";

    private ReservationViewModel viewModel;
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.FRANCE);

    private TextView    tvStatus, tvTableId, tvHeureDebut, tvHeureFin;
    private TextView    tvCheckInTime, tvLastPresence, tvCheckOutTime;
    private Button      btnCheckIn, btnCheckOut, btnSimulateur;
    private ProgressBar progressBar;

    private String reservationId;
    private String tableId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation_detail);

        if (getSupportActionBar() != null)
            getSupportActionBar().setTitle("Détail Réservation");

        reservationId = getIntent().getStringExtra(EXTRA_RESERVATION_ID);
        if (reservationId == null) { finish(); return; }

        viewModel = new ViewModelProvider(this).get(ReservationViewModel.class);

        tvStatus       = findViewById(R.id.tvStatus);
        tvTableId      = findViewById(R.id.tvTableId);
        tvHeureDebut   = findViewById(R.id.tvHeureDebut);
        tvHeureFin     = findViewById(R.id.tvHeureFin);
        tvCheckInTime  = findViewById(R.id.tvCheckInTime);
        tvLastPresence = findViewById(R.id.tvLastPresence);
        tvCheckOutTime = findViewById(R.id.tvCheckOutTime);
        btnCheckIn     = findViewById(R.id.btnCheckIn);
        btnCheckOut    = findViewById(R.id.btnCheckOut);
        btnSimulateur  = findViewById(R.id.btnSimulateur);
        progressBar    = findViewById(R.id.progressBar);

        setupObservers();

        // Écouter la réservation en temps réel
        viewModel.listenToActiveReservation(reservationId);

        // ── Check-In ─────────────────────────────────────────────
        btnCheckIn.setOnClickListener(v -> {
            if (tableId != null)
                viewModel.checkIn(reservationId, tableId);
        });

        // ── Check-Out ─────────────────────────────────────────────
        btnCheckOut.setOnClickListener(v -> {
            if (tableId != null)
                viewModel.checkOut(reservationId, tableId);
        });

        // ── Simulateur capteur ────────────────────────────────────
        btnSimulateur.setOnClickListener(v -> {
            Intent intent = new Intent(this, SensorSimulatorActivity.class);
            intent.putExtra(SensorSimulatorActivity.EXTRA_TABLE_ID, tableId);
            startActivity(intent);
        });
    }

    private void setupObservers() {

        viewModel.getIsLoading().observe(this, loading ->
                progressBar.setVisibility(loading ? View.VISIBLE : View.GONE));

        // Réservation en temps réel
        viewModel.getActiveReservation().observe(this, reservation -> {
            if (reservation == null) return;
            tableId = reservation.getIdTable();
            bindReservation(reservation);
        });

        viewModel.getStatusMessage().observe(this, msg -> {
            if (msg == null) return;
            if (msg.equals("CHECKIN_CONFIRMED")) {
                Toast.makeText(this, "✅ Check-in confirmé !", Toast.LENGTH_SHORT).show();
            } else if (msg.equals("CHECKOUT_CONFIRMED")) {
                Toast.makeText(this, "👋 Check-out confirmé.", Toast.LENGTH_SHORT).show();
                finish();
            } else if (msg.startsWith("ERREUR:")) {
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void bindReservation(Reservation r) {

        // Statut
        String statusLabel;
        int    statusColor;
        switch (r.getStatus()) {
            case "active":
                statusLabel = "🟢 Active";   statusColor = 0xFF2E7D32; break;
            case "annulée":
                statusLabel = "🔴 Annulée";  statusColor = 0xFFB71C1C; break;
            case "terminée":
                statusLabel = "⚫ Terminée"; statusColor = 0xFF424242; break;
            default:
                statusLabel = "🟡 En attente"; statusColor = 0xFFF57F17;
        }
        tvStatus.setText(statusLabel);
        tvStatus.setTextColor(statusColor);

        tvTableId.setText("Table : " + r.getIdTable());

        tvHeureDebut.setText("Début  : " + formatTs(r.getHeureDebut()));
        tvHeureFin.setText("Fin    : " + formatTs(r.getHeureFin()));
        tvCheckInTime.setText("Check-in       : " + formatTs(r.getCheckInTime()));
        tvLastPresence.setText("Dernière prés. : " + formatTs(r.getLastPresenceTime()));
        tvCheckOutTime.setText("Check-out      : " + formatTs(r.getCheckOutTime()));

        // Boutons contextuels selon le statut
        btnCheckIn.setEnabled(r.getStatus().equals("en_attente"));
        btnCheckOut.setEnabled(r.getStatus().equals("active"));
        btnSimulateur.setVisibility(r.getStatus().equals("active") ? View.VISIBLE : View.GONE);
    }

    private String formatTs(Timestamp ts) {
        if (ts == null) return "—";
        return sdf.format(ts.toDate());
    }
}
