package com.libitrack.model;

/**
 * Modèle Firestore — Collection : "bibliotheques"
 */
public class Bibliotheque {

    private String idBiblio;
    private String nom;
    private String typeNiveau;   // "Tous niveaux" | "L1-L3" | "Master" etc.
    private String adresse;

    public Bibliotheque() {}

    public Bibliotheque(String idBiblio, String nom, String typeNiveau, String adresse) {
        this.idBiblio   = idBiblio;
        this.nom        = nom;
        this.typeNiveau = typeNiveau;
        this.adresse    = adresse;
    }

    public String getIdBiblio()   { return idBiblio; }
    public void setIdBiblio(String v) { this.idBiblio = v; }

    public String getNom()        { return nom; }
    public void setNom(String v)  { this.nom = v; }

    public String getTypeNiveau() { return typeNiveau; }
    public void setTypeNiveau(String v) { this.typeNiveau = v; }

    public String getAdresse()    { return adresse; }
    public void setAdresse(String v) { this.adresse = v; }
}
