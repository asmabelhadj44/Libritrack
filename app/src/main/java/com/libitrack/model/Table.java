package com.libitrack.model;

/**
 * Modèle Firestore — Collection : "tables"
 */
public class Table {

    private String idTable;
    private int    numero;
    private String status;      // "libre" | "réservée" | "occupée"
    private String idLibrary;

    public Table() {}

    public Table(String idTable, int numero, String status, String idLibrary) {
        this.idTable   = idTable;
        this.numero    = numero;
        this.status    = status;
        this.idLibrary = idLibrary;
    }

    public String getIdTable()   { return idTable; }
    public void setIdTable(String idTable) { this.idTable = idTable; }

    public int getNumero()       { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public String getStatus()    { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getIdLibrary() { return idLibrary; }
    public void setIdLibrary(String idLibrary) { this.idLibrary = idLibrary; }
}
