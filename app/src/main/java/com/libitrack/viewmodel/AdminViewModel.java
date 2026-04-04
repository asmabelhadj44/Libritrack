package com.libitrack.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.libitrack.model.Reservation;
import com.libitrack.model.Table;
import com.libitrack.repository.TableRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AdminViewModel
 * Gère les opérations admin : ajout/suppression de tables, statistiques.
 */
public class AdminViewModel extends ViewModel {

    private final TableRepository           tableRepo;
    private final FirebaseFirestore         db;

    private final MutableLiveData<String>           statusMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean>          isLoading     = new MutableLiveData<>(false);
    private final MutableLiveData<List<Table>>      allTables     = new MutableLiveData<>();
    private final MutableLiveData<Map<String, Long>> statistics   = new MutableLiveData<>();

    public AdminViewModel() {
        this.tableRepo = new TableRepository();
        this.db        = FirebaseFirestore.getInstance();
    }

    // ─────────────────────────────────────────────────────────────
    // AJOUTER UNE TABLE
    // ─────────────────────────────────────────────────────────────
    public void addTable(int numero, String idLibrary) {
        isLoading.setValue(true);
        Table table = new Table(null, numero, "libre", idLibrary);

        tableRepo.addTable(table)
                .addOnSuccessListener(docRef -> {
                    isLoading.setValue(false);
                    statusMessage.setValue("TABLE_ADDED:Table n°" + numero + " ajoutée.");
                    loadAllTables(idLibrary);
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    statusMessage.setValue("ERREUR:" + e.getMessage());
                });
    }

    // ─────────────────────────────────────────────────────────────
    // SUPPRIMER UNE TABLE
    // ─────────────────────────────────────────────────────────────
    public void removeTable(String idTable, String idLibrary) {
        isLoading.setValue(true);

        tableRepo.removeTable(idTable)
                .addOnSuccessListener(unused -> {
                    isLoading.setValue(false);
                    statusMessage.setValue("TABLE_REMOVED:Table supprimée.");
                    loadAllTables(idLibrary);
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    statusMessage.setValue("ERREUR:" + e.getMessage());
                });
    }

    // ─────────────────────────────────────────────────────────────
    // CHARGER TOUTES LES TABLES D'UNE BIBLIOTHÈQUE
    // ─────────────────────────────────────────────────────────────
    public void loadAllTables(String idLibrary) {
        db.collection("tables")
                .whereEqualTo("idLibrary", idLibrary)
                .addSnapshotListener((snap, e) -> {
                    if (snap == null) return;
                    List<Table> tables = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snap) {
                        Table t = doc.toObject(Table.class);
                        t.setIdTable(doc.getId());
                        tables.add(t);
                    }
                    allTables.setValue(tables);
                });
    }

    // ─────────────────────────────────────────────────────────────
    // STATISTIQUES : compte les réservations par status
    // ─────────────────────────────────────────────────────────────
    public void loadStatistics() {
        isLoading.setValue(true);

        db.collection("reservations").get()
                .addOnSuccessListener(snap -> {
                    long actives  = 0, annulees = 0, terminees = 0, attente = 0;
                    for (QueryDocumentSnapshot doc : snap) {
                        String status = doc.getString("status");
                        if (status == null) continue;
                        switch (status) {
                            case "active":     actives++;   break;
                            case "annulée":    annulees++;  break;
                            case "terminée":   terminees++; break;
                            case "en_attente": attente++;   break;
                        }
                    }
                    Map<String, Long> stats = new HashMap<>();
                    stats.put("actives",   actives);
                    stats.put("annulees",  annulees);
                    stats.put("terminees", terminees);
                    stats.put("attente",   attente);
                    stats.put("total",     (long) snap.size());
                    statistics.setValue(stats);
                    isLoading.setValue(false);
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    statusMessage.setValue("ERREUR:" + e.getMessage());
                });
    }

    // ─────────────────────────────────────────────────────────────
    // LiveData Getters
    // ─────────────────────────────────────────────────────────────
    public LiveData<String>            getStatusMessage() { return statusMessage; }
    public LiveData<Boolean>           getIsLoading()     { return isLoading; }
    public LiveData<List<Table>>       getAllTables()      { return allTables; }
    public LiveData<Map<String, Long>> getStatistics()    { return statistics; }
}
