package com.libitrack.model;

/**
 * Modèle Firestore — Collection : "users" (role = "ETUDIANT")
 */
public class Etudiant extends Utilisateur {

    private String niveau;    // "L1","L2","L3","M1","M2","DOCTORAT"
    private String studentId;

    public Etudiant() {}

    public Etudiant(String idUser, String nom, String prenom,
                    String email, String niveau, String studentId) {
        super(idUser, nom, prenom, email, "ETUDIANT");
        this.niveau    = niveau;
        this.studentId = studentId;
    }

    public String getNiveau()    { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
}
