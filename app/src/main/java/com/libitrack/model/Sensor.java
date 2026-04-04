package com.libitrack.model;

import com.google.firebase.Timestamp;

/**
 * Modèle Firestore — Collection : "sensors"
 *
 * Le capteur écrit dans Firestore en temps réel.
 * Le BackendSystem (Cloud Function) écoute les changements via onWrite trigger.
 */
public class Sensor {

    private String    idSensor;
    private boolean   statusPresence;
    private Timestamp lastUpdate;
    private String    idTable;

    public Sensor() {}

    public Sensor(String idSensor, String idTable) {
        this.idSensor      = idSensor;
        this.idTable       = idTable;
        this.statusPresence = false;
        this.lastUpdate    = Timestamp.now();
    }

    public String getIdSensor()         { return idSensor; }
    public void setIdSensor(String v)   { this.idSensor = v; }

    public boolean isStatusPresence()           { return statusPresence; }
    public void setStatusPresence(boolean v)    { this.statusPresence = v; }

    public Timestamp getLastUpdate()            { return lastUpdate; }
    public void setLastUpdate(Timestamp v)      { this.lastUpdate = v; }

    public String getIdTable()                  { return idTable; }
    public void setIdTable(String v)            { this.idTable = v; }
}
