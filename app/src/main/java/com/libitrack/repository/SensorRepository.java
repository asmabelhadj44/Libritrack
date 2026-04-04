package com.libitrack.repository;

import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.libitrack.model.Sensor;

import java.util.HashMap;
import java.util.Map;

/**
 * SensorRepository
 * Gère les opérations Firestore sur la collection "sensors".
 * Dans une installation réelle, le capteur physique (ESP32/Raspberry Pi)
 * écrit directement dans Firestore via le SDK Firebase Admin.
 * Sur Android, cette classe simule ce comportement pour les tests.
 */
public class SensorRepository {

    private static final String COLLECTION = "sensors";
    private final FirebaseFirestore db;

    public SensorRepository() {
        this.db = FirebaseFirestore.getInstance();
    }

    // ─────────────────────────────────────────────────────────────
    // Créer un capteur lié à une table
    // ─────────────────────────────────────────────────────────────
    public Task<DocumentReference> addSensor(Sensor sensor) {
        return db.collection(COLLECTION).add(sensor);
    }

    // ─────────────────────────────────────────────────────────────
    // Mettre à jour la présence détectée
    // sendPresence(true/false) → Firestore → déclenche Cloud Function
    // ─────────────────────────────────────────────────────────────
    public Task<Void> sendPresence(String sensorId, boolean presence) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("statusPresence", presence);
        updates.put("lastUpdate", Timestamp.now());
        return db.collection(COLLECTION).document(sensorId).update(updates);
    }

    // ─────────────────────────────────────────────────────────────
    // Récupérer le capteur d'une table
    // ─────────────────────────────────────────────────────────────
    public Task<QuerySnapshot> getSensorByTable(String idTable) {
        return db.collection(COLLECTION)
                .whereEqualTo("idTable", idTable)
                .limit(1)
                .get();
    }

    // ─────────────────────────────────────────────────────────────
    // Écouter les changements du capteur en temps réel
    // ─────────────────────────────────────────────────────────────
    public void listenToSensor(String sensorId,
                               EventListener<com.google.firebase.firestore.DocumentSnapshot> listener) {
        db.collection(COLLECTION).document(sensorId).addSnapshotListener(listener);
    }

    // ─────────────────────────────────────────────────────────────
    // Récupérer tous les capteurs (Admin)
    // ─────────────────────────────────────────────────────────────
    public Task<QuerySnapshot> getAllSensors() {
        return db.collection(COLLECTION).get();
    }
}
