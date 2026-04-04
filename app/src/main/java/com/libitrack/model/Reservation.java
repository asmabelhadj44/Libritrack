package com.libitrack.model;

import com.google.firebase.Timestamp;

/**
 * Modèle Firestore — Collection : "reservations"
 *
 * Structure dans Firestore :
 * reservations/{idReservation}
 *   ├── idUser              : string
 *   ├── idTable             : string
 *   ├── dateReservation     : Timestamp
 *   ├── heureDebut          : Timestamp
 *   ├── heureFin            : Timestamp
 *   ├── status              : string  ("en_attente"|"active"|"terminée"|"annulée")
 *   ├── checkInTime         : Timestamp | null
 *   ├── checkOutTime        : Timestamp | null
 *   └── lastPresenceTime    : Timestamp | null
 */
public class Reservation {

    private String    idReservation;
    private String    idUser;
    private String    idTable;
    private Timestamp dateReservation;
    private Timestamp heureDebut;
    private Timestamp heureFin;
    private String    status;
    private Timestamp checkInTime;
    private Timestamp checkOutTime;
    private Timestamp lastPresenceTime;

    public Reservation() {}

    public Reservation(String idReservation, String idUser, String idTable,
                       Timestamp heureDebut, Timestamp heureFin) {
        this.idReservation   = idReservation;
        this.idUser          = idUser;
        this.idTable         = idTable;
        this.dateReservation = Timestamp.now();
        this.heureDebut      = heureDebut;
        this.heureFin        = heureFin;
        this.status          = "en_attente";
    }

    // Getters / Setters
    public String getIdReservation() { return idReservation; }
    public void setIdReservation(String v) { this.idReservation = v; }

    public String getIdUser() { return idUser; }
    public void setIdUser(String v) { this.idUser = v; }

    public String getIdTable() { return idTable; }
    public void setIdTable(String v) { this.idTable = v; }

    public Timestamp getDateReservation() { return dateReservation; }
    public void setDateReservation(Timestamp v) { this.dateReservation = v; }

    public Timestamp getHeureDebut() { return heureDebut; }
    public void setHeureDebut(Timestamp v) { this.heureDebut = v; }

    public Timestamp getHeureFin() { return heureFin; }
    public void setHeureFin(Timestamp v) { this.heureFin = v; }

    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }

    public Timestamp getCheckInTime() { return checkInTime; }
    public void setCheckInTime(Timestamp v) { this.checkInTime = v; }

    public Timestamp getCheckOutTime() { return checkOutTime; }
    public void setCheckOutTime(Timestamp v) { this.checkOutTime = v; }

    public Timestamp getLastPresenceTime() { return lastPresenceTime; }
    public void setLastPresenceTime(Timestamp v) { this.lastPresenceTime = v; }
}
