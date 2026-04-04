package com.libitrack.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.libitrack.R;
import com.libitrack.viewmodel.AuthViewModel;

/**
 * HomeActivity
 * Écran principal après connexion.
 * Détecte le rôle (ETUDIANT / ADMIN) et affiche les boutons correspondants.
 */
public class HomeActivity extends AppCompatActivity {

    private AuthViewModel authViewModel;

    private TextView tvWelcome;
    private Button   btnReservation;
    private Button   btnMesReservations;
    private Button   btnAdminPanel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        authViewModel      = new ViewModelProvider(this).get(AuthViewModel.class);

        tvWelcome          = findViewById(R.id.tvWelcome);
        btnReservation     = findViewById(R.id.btnReservation);
        btnMesReservations = findViewById(R.id.btnMesReservations);
        btnAdminPanel      = findViewById(R.id.btnAdminPanel);

        // Rediriger si non connecté
        if (!authViewModel.isLoggedIn()) {
            goToLogin();
            return;
        }

        // Charger le profil pour détecter le rôle
        FirebaseUser user = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            loadUserProfile(user.getUid());
        }

        // ── Bouton Nouvelle Réservation ──────────────────────────
        btnReservation.setOnClickListener(v ->
                startActivity(new Intent(this, ReservationActivity.class)));

        // ── Bouton Mes Réservations ──────────────────────────────
        btnMesReservations.setOnClickListener(v ->
                startActivity(new Intent(this, MesReservationsActivity.class)));

        // ── Bouton Panel Admin ───────────────────────────────────
        btnAdminPanel.setOnClickListener(v ->
                startActivity(new Intent(this, AdminActivity.class)));
    }

    private void loadUserProfile(String uid) {
        FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) return;

                    String prenom = doc.getString("prenom");
                    String nom    = doc.getString("nom");
                    String role   = doc.getString("role");

                    tvWelcome.setText("Bonjour, " + prenom + " " + nom + " 👋");

                    // Afficher les boutons selon le rôle
                    if ("ADMIN".equals(role)) {
                        btnReservation.setVisibility(View.GONE);
                        btnMesReservations.setVisibility(View.GONE);
                        btnAdminPanel.setVisibility(View.VISIBLE);
                    } else {
                        btnReservation.setVisibility(View.VISIBLE);
                        btnMesReservations.setVisibility(View.VISIBLE);
                        btnAdminPanel.setVisibility(View.GONE);
                    }
                });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            authViewModel.logout();
            goToLogin();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void goToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
