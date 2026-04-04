package com.libitrack.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.Timestamp;
import com.libitrack.model.Reservation;
import com.libitrack.model.Table;
import com.libitrack.repository.ReservationRepository;
import com.libitrack.repository.TableRepository;

import java.util.List;

/**
 * ReservationViewModel
 * Coordonne les actions entre l'UI et Firestore.
 * Implémente la logique du diagramme de séquence côté Android.
 */
public class ReservationViewModel extends ViewModel {

    private final ReservationRepository reservationRepo;
    private final TableRepository       tableRepo;

    // États observables par l'UI
    private final MutableLiveData<String>           statusMessage  = new MutableLiveData<>();
    private final MutableLiveData<Boolean>          isLoading      = new MutableLiveData<>(false);
    private final MutableLiveData<List<Table>>      freeTables     = new MutableLiveData<>();
    private final MutableLiveData<Reservation>      activeReservation = new MutableLiveData<>();

    public ReservationViewModel() {
        this.reservationRepo = new ReservationRepository();
        this.tableRepo       = new TableRepository();
    }

    // ─────────────────────────────────────────────────────────────
    // CRÉER UNE RÉSERVATION
    // Sequence: Student → MobileApp → createReservation()
    //        → BackendSystem → saveReservation() → Database
    //        → confirmation → reservationConfirmed()
    // ─────────────────────────────────────────────────────────────
    public void createReservation(String idUser, String idTable,
                                  Timestamp heureDebut, Timestamp heureFin) {
        isLoading.setValue(true);

        Reservation reservation = new Reservation(
                null, idUser, idTable, heureDebut, heureFin
        );

        // saveReservation() → Database
        reservationRepo.saveReservation(reservation)
                .addOnSuccessListener(docRef -> {
                    // Mettre la table en "réservée"
                    tableRepo.updateStatus(idTable, "réservée")
                            .addOnSuccessListener(unused -> {
                                isLoading.setValue(false);
                                // reservationConfirmed() → UI
                                statusMessage.setValue("RESERVATION_CONFIRMED:" + docRef.getId());
                            });
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    statusMessage.setValue("ERREUR:" + e.getMessage());
                });
    }

    // ─────────────────────────────────────────────────────────────
    // CHECK-IN
    // Sequence: Student → checkIn() → updateReservation(status=active)
    //        → updated → checkInConfirmed()
    // ─────────────────────────────────────────────────────────────
    public void checkIn(String idReservation, String idTable) {
        isLoading.setValue(true);

        // updateReservation(status=active) → Database
        reservationRepo.checkIn(idReservation)
                .addOnSuccessListener(unused -> {
                    // updateTable(status=occupée)
                    tableRepo.updateStatus(idTable, "occupée")
                            .addOnSuccessListener(v -> {
                                isLoading.setValue(false);
                                // checkInConfirmed() → UI
                                statusMessage.setValue("CHECKIN_CONFIRMED");
                            });
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    statusMessage.setValue("ERREUR:" + e.getMessage());
                });
    }

    // ─────────────────────────────────────────────────────────────
    // CHECK-OUT (volontaire)
    // ─────────────────────────────────────────────────────────────
    public void checkOut(String idReservation, String idTable) {
        isLoading.setValue(true);

        reservationRepo.checkOut(idReservation)
                .addOnSuccessListener(unused ->
                        tableRepo.updateStatus(idTable, "libre")
                                .addOnSuccessListener(v -> {
                                    isLoading.setValue(false);
                                    statusMessage.setValue("CHECKOUT_CONFIRMED");
                                }))
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    statusMessage.setValue("ERREUR:" + e.getMessage());
                });
    }

    // ─────────────────────────────────────────────────────────────
    // CHARGER LES TABLES LIBRES
    // ─────────────────────────────────────────────────────────────
    public void loadFreeTables(String idLibrary) {
        tableRepo.getFreeTables(idLibrary)
                .addOnSuccessListener(querySnapshot -> {
                    List<Table> tables = querySnapshot.toObjects(Table.class);
                    freeTables.setValue(tables);
                });
    }

    // ─────────────────────────────────────────────────────────────
    // ÉCOUTER la réservation active en temps réel
    // ─────────────────────────────────────────────────────────────
    public void listenToActiveReservation(String idReservation) {
        reservationRepo.listenToReservation(idReservation, (snapshot, error) -> {
            if (snapshot != null && snapshot.exists()) {
                Reservation r = snapshot.toObject(Reservation.class);
                activeReservation.setValue(r);
            }
        });
    }

    // ─────────────────────────────────────────────────────────────
    // Getters LiveData
    // ─────────────────────────────────────────────────────────────
    public LiveData<String>        getStatusMessage()    { return statusMessage; }
    public LiveData<Boolean>       getIsLoading()        { return isLoading; }
    public LiveData<List<Table>>   getFreeTables()       { return freeTables; }
    public LiveData<Reservation>   getActiveReservation(){ return activeReservation; }
}
