package com.libitrack.repository;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.libitrack.model.Table;

import java.util.HashMap;
import java.util.Map;

/**
 * TableRepository
 * Gère toutes les opérations Firestore sur la collection "tables".
 */
public class TableRepository {

    private static final String COLLECTION = "tables";
    private final FirebaseFirestore db;

    public TableRepository() {
        this.db = FirebaseFirestore.getInstance();
    }

    // ─────────────────────────────────────────────────────────────
    // Ajouter une table (Admin)
    // ─────────────────────────────────────────────────────────────
    public Task<DocumentReference> addTable(Table table) {
        return db.collection(COLLECTION).add(table);
    }

    // ─────────────────────────────────────────────────────────────
    // Supprimer une table (Admin)
    // ─────────────────────────────────────────────────────────────
    public Task<Void> removeTable(String idTable) {
        return db.collection(COLLECTION).document(idTable).delete();
    }

    // ─────────────────────────────────────────────────────────────
    // Mettre à jour le statut d'une table
    // updateTable(status=free) / updateTable(status=occupied)
    // ─────────────────────────────────────────────────────────────
    public Task<Void> updateStatus(String idTable, String newStatus) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", newStatus);
        return db.collection(COLLECTION).document(idTable).update(updates);
    }

    // ─────────────────────────────────────────────────────────────
    // Récupérer toutes les tables libres d'une bibliothèque
    // ─────────────────────────────────────────────────────────────
    public Task<QuerySnapshot> getFreeTables(String idLibrary) {
        return db.collection(COLLECTION)
                .whereEqualTo("idLibrary", idLibrary)
                .whereEqualTo("status", "libre")
                .get();
    }

    // ─────────────────────────────────────────────────────────────
    // Écouter en temps réel les tables d'une bibliothèque
    // ─────────────────────────────────────────────────────────────
    public void listenToTables(String idLibrary,
                               com.google.firebase.firestore.EventListener<QuerySnapshot> listener) {
        db.collection(COLLECTION)
                .whereEqualTo("idLibrary", idLibrary)
                .addSnapshotListener(listener);
    }
}
