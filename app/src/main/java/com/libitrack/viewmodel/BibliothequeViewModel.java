package com.libitrack.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.libitrack.model.Bibliotheque;
import com.libitrack.repository.BibliothequeRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * BibliothequeViewModel
 * Gère la liste des bibliothèques pour l'admin.
 */
public class BibliothequeViewModel extends ViewModel {

    private final BibliothequeRepository repo;

    private final MutableLiveData<List<Bibliotheque>> bibliotheques = new MutableLiveData<>();
    private final MutableLiveData<String>             statusMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean>            isLoading     = new MutableLiveData<>(false);

    public BibliothequeViewModel() {
        this.repo = new BibliothequeRepository();
    }

    // ─────────────────────────────────────────────────────────────
    // Charger toutes les bibliothèques en temps réel
    // ─────────────────────────────────────────────────────────────
    public void loadBibliotheques() {
        repo.listenToBibliotheques((snap, e) -> {
            if (snap == null) return;
            List<Bibliotheque> list = new ArrayList<>();
            for (QueryDocumentSnapshot doc : snap) {
                Bibliotheque b = doc.toObject(Bibliotheque.class);
                b.setIdBiblio(doc.getId());
                list.add(b);
            }
            bibliotheques.setValue(list);
        });
    }

    // ─────────────────────────────────────────────────────────────
    // Ajouter une bibliothèque
    // ─────────────────────────────────────────────────────────────
    public void addBibliotheque(String nom, String typeNiveau, String adresse) {
        if (nom.isEmpty()) {
            statusMessage.setValue("ERREUR:Le nom est obligatoire.");
            return;
        }
        isLoading.setValue(true);
        Bibliotheque b = new Bibliotheque(null, nom, typeNiveau, adresse);
        repo.addBibliotheque(b)
                .addOnSuccessListener(ref -> {
                    isLoading.setValue(false);
                    statusMessage.setValue("ADDED:Bibliothèque \"" + nom + "\" ajoutée.");
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    statusMessage.setValue("ERREUR:" + e.getMessage());
                });
    }

    // ─────────────────────────────────────────────────────────────
    // Supprimer une bibliothèque
    // ─────────────────────────────────────────────────────────────
    public void removeBibliotheque(String idBiblio, String nom) {
        isLoading.setValue(true);
        repo.removeBibliotheque(idBiblio)
                .addOnSuccessListener(unused -> {
                    isLoading.setValue(false);
                    statusMessage.setValue("REMOVED:\"" + nom + "\" supprimée.");
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    statusMessage.setValue("ERREUR:" + e.getMessage());
                });
    }

    // LiveData Getters
    public LiveData<List<Bibliotheque>> getBibliotheques() { return bibliotheques; }
    public LiveData<String>             getStatusMessage() { return statusMessage; }
    public LiveData<Boolean>            getIsLoading()     { return isLoading; }
}
