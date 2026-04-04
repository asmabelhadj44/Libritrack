package com.libitrack.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.libitrack.model.Sensor;
import com.libitrack.repository.SensorRepository;

/**
 * SensorViewModel
 * Gère la simulation du capteur de présence depuis l'interface Android.
 * Dans un vrai déploiement, le capteur physique (IoT) écrit directement
 * dans Firestore — ce ViewModel sert à simuler ce comportement en test.
 */
public class SensorViewModel extends ViewModel {

    private final SensorRepository sensorRepository;

    private final MutableLiveData<Boolean>  presenceStatus = new MutableLiveData<>(false);
    private final MutableLiveData<String>   statusMessage  = new MutableLiveData<>();
    private final MutableLiveData<String>   currentSensorId = new MutableLiveData<>();

    public SensorViewModel() {
        this.sensorRepository = new SensorRepository();
    }

    // ─────────────────────────────────────────────────────────────
    // Créer et enregistrer un capteur pour une table
    // ─────────────────────────────────────────────────────────────
    public void registerSensor(String idTable) {
        Sensor sensor = new Sensor(null, idTable);

        sensorRepository.addSensor(sensor)
                .addOnSuccessListener(docRef -> {
                    currentSensorId.setValue(docRef.getId());
                    statusMessage.setValue("SENSOR_REGISTERED:" + docRef.getId());
                })
                .addOnFailureListener(e ->
                        statusMessage.setValue("ERREUR:" + e.getMessage()));
    }

    // ─────────────────────────────────────────────────────────────
    // Simuler sendPresence(true) — étudiant détecté
    // ─────────────────────────────────────────────────────────────
    public void simulatePresenceDetected(String sensorId) {
        sensorRepository.sendPresence(sensorId, true)
                .addOnSuccessListener(unused -> {
                    presenceStatus.setValue(true);
                    statusMessage.setValue("PRESENCE_TRUE");
                })
                .addOnFailureListener(e ->
                        statusMessage.setValue("ERREUR:" + e.getMessage()));
    }

    // ─────────────────────────────────────────────────────────────
    // Simuler sendPresence(false) — étudiant absent
    // ─────────────────────────────────────────────────────────────
    public void simulatePresenceAbsent(String sensorId) {
        sensorRepository.sendPresence(sensorId, false)
                .addOnSuccessListener(unused -> {
                    presenceStatus.setValue(false);
                    statusMessage.setValue("PRESENCE_FALSE");
                })
                .addOnFailureListener(e ->
                        statusMessage.setValue("ERREUR:" + e.getMessage()));
    }

    // ─────────────────────────────────────────────────────────────
    // Écouter le capteur en temps réel → mettre à jour presenceStatus
    // ─────────────────────────────────────────────────────────────
    public void listenToSensor(String sensorId) {
        sensorRepository.listenToSensor(sensorId, (snapshot, error) -> {
            if (snapshot != null && snapshot.exists()) {
                Boolean presence = snapshot.getBoolean("statusPresence");
                presenceStatus.setValue(presence != null && presence);
            }
        });
    }

    // ─────────────────────────────────────────────────────────────
    // Trouver l'ID du capteur à partir de l'ID de la table
    // ─────────────────────────────────────────────────────────────
    public void loadSensorByTable(String idTable) {
        sensorRepository.getSensorByTable(idTable)
                .addOnSuccessListener(snap -> {
                    if (!snap.isEmpty()) {
                        String sensorId = snap.getDocuments().get(0).getId();
                        currentSensorId.setValue(sensorId);
                        listenToSensor(sensorId);
                    }
                });
    }

    // LiveData Getters
    public LiveData<Boolean> getPresenceStatus()   { return presenceStatus; }
    public LiveData<String>  getStatusMessage()    { return statusMessage; }
    public LiveData<String>  getCurrentSensorId()  { return currentSensorId; }
}
