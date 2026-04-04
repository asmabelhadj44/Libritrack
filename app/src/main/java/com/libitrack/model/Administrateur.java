package com.libitrack.model;

/**
 * Modèle Firestore — Collection : "users" (role = "ADMIN")
 */
public class Administrateur extends Utilisateur {

    private String adminId;

    public Administrateur() {}

    public Administrateur(String idUser, String nom, String prenom,
                          String email, String adminId) {
        super(idUser, nom, prenom, email, "ADMIN");
        this.adminId = adminId;
    }

    public String getAdminId()           { return adminId; }
    public void setAdminId(String v)     { this.adminId = v; }
}
