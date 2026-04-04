package com.libitrack.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.libitrack.R;
import com.libitrack.viewmodel.AuthViewModel;

/**
 * RegisterActivity
 * Écran d'inscription pour les étudiants.
 */
public class RegisterActivity extends AppCompatActivity {

    private AuthViewModel authViewModel;

    private EditText    etNom, etPrenom, etEmail, etPassword, etStudentId;
    private Spinner     spinnerNiveau;
    private Button      btnRegister;
    private TextView    tvGoToLogin;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        etNom       = findViewById(R.id.etNom);
        etPrenom    = findViewById(R.id.etPrenom);
        etEmail     = findViewById(R.id.etEmail);
        etPassword  = findViewById(R.id.etPassword);
        etStudentId = findViewById(R.id.etStudentId);
        spinnerNiveau = findViewById(R.id.spinnerNiveau);
        btnRegister = findViewById(R.id.btnRegister);
        tvGoToLogin = findViewById(R.id.tvGoToLogin);
        progressBar = findViewById(R.id.progressBar);

        // Remplir le Spinner des niveaux
        String[] niveaux = {"L1", "L2", "L3", "M1", "M2", "DOCTORAT"};
        spinnerNiveau.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, niveaux));

        setupObservers();

        btnRegister.setOnClickListener(v -> attemptRegister());

        tvGoToLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void attemptRegister() {
        String nom       = etNom.getText().toString().trim();
        String prenom    = etPrenom.getText().toString().trim();
        String email     = etEmail.getText().toString().trim();
        String password  = etPassword.getText().toString().trim();
        String studentId = etStudentId.getText().toString().trim();
        String niveau    = spinnerNiveau.getSelectedItem().toString();

        authViewModel.register(nom, prenom, email, password, niveau, studentId);
    }

    private void setupObservers() {
        authViewModel.getIsLoading().observe(this, loading -> {
            progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            btnRegister.setEnabled(!loading);
        });

        authViewModel.getAuthSuccess().observe(this, success -> {
            if ("REGISTER_SUCCESS".equals(success)) {
                Toast.makeText(this, "Compte créé avec succès !", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, HomeActivity.class));
                finish();
            }
        });

        authViewModel.getAuthError().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });
    }
}
