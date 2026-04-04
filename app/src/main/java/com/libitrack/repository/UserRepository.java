package com.libitrack.repository;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.libitrack.model.Utilisateur;

import java.util.HashMap;
import java.util.Map;

/**
 * UserRepository
 * Gère Firebase Auth (login/logout) + profil Firestore.
 */
public class UserRepository {

    private static final String COLLECTION = "users";
    private final FirebaseAuth      auth;
    private final FirebaseFirestore db;

    public UserRepository() {
        this.auth = FirebaseAuth.getInstance();
        this.db   = FirebaseFirestore.getInstance();
    }

    // ─────────────────────────────────────────────────────────────
    // LOGIN — Firebase Auth
    // ─────────────────────────────────────────────────────────────
    public Task<AuthResult> login(String email, String password) {
        return auth.signInWithEmailAndPassword(email, password);
    }

    // ─────────────────────────────────────────────────────────────
    // LOGOUT
    // ─────────────────────────────────────────────────────────────
    public void logout() {
        auth.signOut();
    }

    // ─────────────────────────────────────────────────────────────
    // INSCRIPTION — crée le compte Auth + document Firestore
    // ─────────────────────────────────────────────────────────────
    public Task<AuthResult> register(String email, String password) {
        return auth.createUserWithEmailAndPassword(email, password);
    }

    // ─────────────────────────────────────────────────────────────
    // SAUVEGARDER le profil dans Firestore après inscription
    // ─────────────────────────────────────────────────────────────
    public Task<Void> saveUserProfile(Utilisateur user) {
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) return null;
        return db.collection(COLLECTION).document(firebaseUser.getUid()).set(user);
    }

    // ─────────────────────────────────────────────────────────────
    // LIRE le profil utilisateur
    // ─────────────────────────────────────────────────────────────
    public Task<DocumentSnapshot> getUserProfile(String uid) {
        return db.collection(COLLECTION).document(uid).get();
    }

    // ─────────────────────────────────────────────────────────────
    // METTRE À JOUR le token FCM (pour les notifications push)
    // ─────────────────────────────────────────────────────────────
    public Task<Void> updateFcmToken(String uid, String fcmToken) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("fcmToken", fcmToken);
        return db.collection(COLLECTION).document(uid).update(updates);
    }

    // ─────────────────────────────────────────────────────────────
    // Utilisateur courant
    // ─────────────────────────────────────────────────────────────
    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }
}
