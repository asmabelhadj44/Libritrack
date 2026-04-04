package com.libitrack.repository;

import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.libitrack.model.Reservation;

import java.util.HashMap;
import java.util.Map;

/**
 * ReservationRepository
 * Gère toutes les opérations Firestore sur la collection "reservations".
 */
public class ReservationRepository {

    private static final String COLLECTION = "reservations";
    private final FirebaseFirestore db;

    public ReservationRepository() {
        this.db = FirebaseFirestore.getInstance();
    }

    // ─────────────────────────────────────────────────────────────
    // CRÉER une réservation
    // Correspond à saveReservation() → confirmation dans le diagramme
    // ─────────────────────────────────────────────────────────────
    public Task<DocumentReference> saveReservation(Reservation reservation) {
        return db.collection(COLLECTION).add(reservation);
    }

    // ─────────────────────────────────────────────────────────────
    // CHECK-IN : updateReservation(status=active)
    // ─────────────────────────────────────────────────────────────
    public Task<Void> checkIn(String idReservation) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "active");
        updates.put("checkInTime", Timestamp.now());
        updates.put("lastPresenceTime", Timestamp.now());
        return db.collection(COLLECTION).document(idReservation).update(updates);
    }

    // ─────────────────────────────────────────────────────────────
    // CHECK-OUT : updateReservation(status=terminée)
    // ─────────────────────────────────────────────────────────────
    public Task<Void> checkOut(String idReservation) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "terminée");
        updates.put("checkOutTime", Timestamp.now());
        return db.collection(COLLECTION).document(idReservation).update(updates);
    }

    // ─────────────────────────────────────────────────────────────
    // ANNULER : updateReservation(status=annulée)
    // ─────────────────────────────────────────────────────────────
    public Task<Void> cancelReservation(String idReservation) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "annulée");
        return db.collection(COLLECTION).document(idReservation).update(updates);
    }

    // ─────────────────────────────────────────────────────────────
    // MISE À JOUR lastPresenceTime (appelé par le capteur)
    // ─────────────────────────────────────────────────────────────
    public Task<Void> updateLastPresence(String idReservation) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("lastPresenceTime", Timestamp.now());
        return db.collection(COLLECTION).document(idReservation).update(updates);
    }

    // ─────────────────────────────────────────────────────────────
    // LIRE les réservations actives d'un utilisateur
    // ─────────────────────────────────────────────────────────────
    public Task<QuerySnapshot> getActiveReservations(String idUser) {
        return db.collection(COLLECTION)
                .whereEqualTo("idUser", idUser)
                .whereEqualTo("status", "active")
                .get();
    }

    // ─────────────────────────────────────────────────────────────
    // LIRE toutes les réservations d'un utilisateur
    // ─────────────────────────────────────────────────────────────
    public Task<QuerySnapshot> getAllReservations(String idUser) {
        return db.collection(COLLECTION)
                .whereEqualTo("idUser", idUser)
                .orderBy("dateReservation",
                        com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get();
    }

    // ─────────────────────────────────────────────────────────────
    // ÉCOUTER en temps réel une réservation (LiveData)
    // ─────────────────────────────────────────────────────────────
    public void listenToReservation(String idReservation,
                                    com.google.firebase.firestore.EventListener<
                                            com.google.firebase.firestore.DocumentSnapshot> listener) {
        db.collection(COLLECTION).document(idReservation).addSnapshotListener(listener);
    }
}
