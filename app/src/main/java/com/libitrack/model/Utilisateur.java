package com.libitrack.model;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.Exclude;

/**
 * Modèle Firestore — Collection : "users"
 */
public class Utilisateur {

    @DocumentId
    private String documentId;

    private String idUser;
    private String nom;
    private String prenom;
    private String email;
    private String role;          // "ETUDIANT" | "ADMIN"
    private String fcmToken;      // Token FCM pour les notifications push

    // Constructeur vide obligatoire pour Firestore
    public Utilisateur() {}

    public Utilisateur(String idUser, String nom, String prenom,
                       String email, String role) {
        this.idUser  = idUser;
        this.nom     = nom;
        this.prenom  = prenom;
        this.email   = email;
        this.role    = role;
    }

    // Getters / Setters
    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public String getIdUser()  { return idUser; }
    public void setIdUser(String idUser) { this.idUser = idUser; }

    public String getNom()     { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom()  { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail()   { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole()    { return role; }
    public void setRole(String role) { this.role = role; }

    public String getFcmToken() { return fcmToken; }
    public void setFcmToken(String fcmToken) { this.fcmToken = fcmToken; }
}
