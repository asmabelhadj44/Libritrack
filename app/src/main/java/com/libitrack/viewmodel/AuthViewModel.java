package com.libitrack.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseUser;
import com.libitrack.model.Etudiant;
import com.libitrack.repository.UserRepository;

/**
 * AuthViewModel
 * Gère l'authentification Firebase : login, register, logout.
 */
public class AuthViewModel extends ViewModel {

    private final UserRepository userRepository;

    private final MutableLiveData<FirebaseUser> currentUser    = new MutableLiveData<>();
    private final MutableLiveData<String>       authError      = new MutableLiveData<>();
    private final MutableLiveData<Boolean>      isLoading      = new MutableLiveData<>(false);
    private final MutableLiveData<String>       authSuccess    = new MutableLiveData<>();

    public AuthViewModel() {
        this.userRepository = new UserRepository();
        // Charger l'utilisateur courant s'il est déjà connecté
        currentUser.setValue(userRepository.getCurrentUser());
    }

    // ─────────────────────────────────────────────────────────────
    // LOGIN
    // ─────────────────────────────────────────────────────────────
    public void login(String email, String password) {
        if (email.isEmpty() || password.isEmpty()) {
            authError.setValue("Veuillez remplir tous les champs.");
            return;
        }

        isLoading.setValue(true);

        userRepository.login(email, password)
                .addOnSuccessListener(authResult -> {
                    isLoading.setValue(false);
                    currentUser.setValue(authResult.getUser());
                    authSuccess.setValue("LOGIN_SUCCESS");
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    authError.setValue(getReadableError(e.getMessage()));
                });
    }

    // ─────────────────────────────────────────────────────────────
    // INSCRIPTION — crée le compte Auth + profil Firestore
    // ─────────────────────────────────────────────────────────────
    public void register(String nom, String prenom, String email,
                         String password, String niveau, String studentId) {
        if (email.isEmpty() || password.isEmpty() || nom.isEmpty()) {
            authError.setValue("Veuillez remplir tous les champs.");
            return;
        }
        if (password.length() < 6) {
            authError.setValue("Le mot de passe doit contenir au moins 6 caractères.");
            return;
        }

        isLoading.setValue(true);

        userRepository.register(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser firebaseUser = authResult.getUser();
                    if (firebaseUser == null) return;

                    // Créer le profil Etudiant dans Firestore
                    Etudiant etudiant = new Etudiant(
                            firebaseUser.getUid(), nom, prenom, email, niveau, studentId
                    );

                    userRepository.saveUserProfile(etudiant)
                            .addOnSuccessListener(unused -> {
                                isLoading.setValue(false);
                                currentUser.setValue(firebaseUser);
                                authSuccess.setValue("REGISTER_SUCCESS");
                            })
                            .addOnFailureListener(e -> {
                                isLoading.setValue(false);
                                authError.setValue("Compte créé mais profil non sauvegardé : " + e.getMessage());
                            });
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    authError.setValue(getReadableError(e.getMessage()));
                });
    }

    // ─────────────────────────────────────────────────────────────
    // LOGOUT
    // ─────────────────────────────────────────────────────────────
    public void logout() {
        userRepository.logout();
        currentUser.setValue(null);
        authSuccess.setValue("LOGOUT_SUCCESS");
    }

    // ─────────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────────
    public boolean isLoggedIn() {
        return userRepository.isLoggedIn();
    }

    private String getReadableError(String firebaseMessage) {
        if (firebaseMessage == null) return "Erreur inconnue.";
        if (firebaseMessage.contains("password"))     return "Mot de passe incorrect.";
        if (firebaseMessage.contains("no user"))      return "Aucun compte avec cet email.";
        if (firebaseMessage.contains("already"))      return "Cet email est déjà utilisé.";
        if (firebaseMessage.contains("network"))      return "Erreur réseau. Vérifiez votre connexion.";
        return firebaseMessage;
    }

    // ─────────────────────────────────────────────────────────────
    // LiveData Getters
    // ─────────────────────────────────────────────────────────────
    public LiveData<FirebaseUser> getCurrentUser()  { return currentUser; }
    public LiveData<String>       getAuthError()    { return authError; }
    public LiveData<Boolean>      getIsLoading()    { return isLoading; }
    public LiveData<String>       getAuthSuccess()  { return authSuccess; }
}
