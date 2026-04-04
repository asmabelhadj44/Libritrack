package com.libitrack.repository;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.libitrack.model.Bibliotheque;

import java.util.HashMap;
import java.util.Map;

/**
 * BibliothequeRepository
 * Gère les opérations Firestore sur la collection "bibliotheques".
 */
public class BibliothequeRepository {

    private static final String COLLECTION = "bibliotheques";
    private final FirebaseFirestore db;

    public BibliothequeRepository() {
        this.db = FirebaseFirestore.getInstance();
    }

    // ─────────────────────────────────────────────────────────────
    // Créer une bibliothèque
    // ─────────────────────────────────────────────────────────────
    public Task<DocumentReference> addBibliotheque(Bibliotheque b) {
        return db.collection(COLLECTION).add(b);
    }

    // ─────────────────────────────────────────────────────────────
    // Supprimer une bibliothèque
    // ─────────────────────────────────────────────────────────────
    public Task<Void> removeBibliotheque(String idBiblio) {
        return db.collection(COLLECTION).document(idBiblio).delete();
    }

    // ─────────────────────────────────────────────────────────────
    // Mettre à jour le nom ou le type
    // ─────────────────────────────────────────────────────────────
    public Task<Void> updateBibliotheque(String idBiblio, String nom, String typeNiveau) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("nom", nom);
        updates.put("typeNiveau", typeNiveau);
        return db.collection(COLLECTION).document(idBiblio).update(updates);
    }

    // ─────────────────────────────────────────────────────────────
    // Récupérer toutes les bibliothèques (one-shot)
    // ─────────────────────────────────────────────────────────────
    public Task<QuerySnapshot> getAllBibliotheques() {
        return db.collection(COLLECTION).get();
    }

    // ─────────────────────────────────────────────────────────────
    // Écouter toutes les bibliothèques en temps réel
    // ─────────────────────────────────────────────────────────────
    public void listenToBibliotheques(EventListener<QuerySnapshot> listener) {
        db.collection(COLLECTION).addSnapshotListener(listener);
    }
}
