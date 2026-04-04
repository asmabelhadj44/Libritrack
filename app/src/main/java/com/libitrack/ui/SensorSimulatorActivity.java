package com.libitrack.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.libitrack.R;
import com.libitrack.viewmodel.SensorViewModel;

/**
 * SensorSimulatorActivity
 * Simule le capteur IoT de présence depuis l'application Android.
 * Utile pendant le développement avant de brancher le vrai capteur.
 *
 * Usage : l'admin ou le testeur peut appuyer sur "Présent" / "Absent"
 * pour déclencher les mêmes événements que le capteur physique.
 * La Cloud Function onSensorWrite réagit en temps réel.
 */
public class SensorSimulatorActivity extends AppCompatActivity {

    private SensorViewModel viewModel;

    private TextView    tvSensorId, tvPresenceStatus, tvInstructions;
    private Button      btnPresent, btnAbsent;
    private ImageView   ivPresenceIcon;
    private ProgressBar progressBar;

    // ID de la table à surveiller (passé via Intent)
    public static final String EXTRA_TABLE_ID  = "extra_table_id";
    public static final String EXTRA_SENSOR_ID = "extra_sensor_id";

    private String tableId;
    private String sensorId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sensor_simulator);

        if (getSupportActionBar() != null)
            getSupportActionBar().setTitle("Simulateur Capteur");

        viewModel   = new ViewModelProvider(this).get(SensorViewModel.class);

        tvSensorId       = findViewById(R.id.tvSensorId);
        tvPresenceStatus = findViewById(R.id.tvPresenceStatus);
        tvInstructions   = findViewById(R.id.tvInstructions);
        btnPresent       = findViewById(R.id.btnPresent);
        btnAbsent        = findViewById(R.id.btnAbsent);
        ivPresenceIcon   = findViewById(R.id.ivPresenceIcon);
        progressBar      = findViewById(R.id.progressBar);

        tableId  = getIntent().getStringExtra(EXTRA_TABLE_ID);
        sensorId = getIntent().getStringExtra(EXTRA_SENSOR_ID);

        setupObservers();

        if (sensorId != null && !sensorId.isEmpty()) {
            // Capteur déjà créé → écouter en temps réel
            tvSensorId.setText("Capteur ID : " + sensorId);
            viewModel.listenToSensor(sensorId);
        } else if (tableId != null && !tableId.isEmpty()) {
            // Chercher le capteur existant pour cette table
            viewModel.loadSensorByTable(tableId);
        } else {
            tvInstructions.setText("Erreur : aucune table sélectionnée.");
            btnPresent.setEnabled(false);
            btnAbsent.setEnabled(false);
        }

        // ── Bouton Présent ───────────────────────────────────────
        btnPresent.setOnClickListener(v -> {
            String sid = viewModel.getCurrentSensorId().getValue();
            if (sid == null) {
                Toast.makeText(this, "Capteur non trouvé.", Toast.LENGTH_SHORT).show();
                return;
            }
            viewModel.simulatePresenceDetected(sid);
        });

        // ── Bouton Absent ────────────────────────────────────────
        btnAbsent.setOnClickListener(v -> {
            String sid = viewModel.getCurrentSensorId().getValue();
            if (sid == null) {
                Toast.makeText(this, "Capteur non trouvé.", Toast.LENGTH_SHORT).show();
                return;
            }
            viewModel.simulatePresenceAbsent(sid);
        });
    }

    private void setupObservers() {

        // Présence en temps réel
        viewModel.getPresenceStatus().observe(this, present -> {
            if (present) {
                tvPresenceStatus.setText("🟢 Étudiant PRÉSENT");
                tvPresenceStatus.setTextColor(0xFF2E7D32);
                ivPresenceIcon.setImageResource(android.R.drawable.presence_online);
            } else {
                tvPresenceStatus.setText("🔴 Étudiant ABSENT");
                tvPresenceStatus.setTextColor(0xFFB71C1C);
                ivPresenceIcon.setImageResource(android.R.drawable.presence_busy);
            }
        });

        // ID capteur récupéré
        viewModel.getCurrentSensorId().observe(this, sid -> {
            if (sid != null) {
                sensorId = sid;
                tvSensorId.setText("Capteur ID : " + sid);
            }
        });

        // Messages
        viewModel.getStatusMessage().observe(this, msg -> {
            if (msg == null) return;
            if (msg.equals("PRESENCE_TRUE")) {
                Toast.makeText(this,
                        "✅ Présence envoyée → Cloud Function notifiée.", Toast.LENGTH_SHORT).show();
            } else if (msg.equals("PRESENCE_FALSE")) {
                Toast.makeText(this,
                        "⚠️ Absence envoyée → minuterie déclenchée.", Toast.LENGTH_SHORT).show();
            } else if (msg.startsWith("ERREUR:")) {
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
            }
        });
    }
}
