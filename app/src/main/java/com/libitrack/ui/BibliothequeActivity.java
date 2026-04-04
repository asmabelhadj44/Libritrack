package com.libitrack.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.libitrack.R;
import com.libitrack.model.Bibliotheque;
import com.libitrack.viewmodel.BibliothequeViewModel;

import java.util.ArrayList;
import java.util.List;

/**
 * BibliothequeActivity
 * Gestion des bibliothèques par l'administrateur :
 *  - Liste en temps réel
 *  - Ajouter une bibliothèque
 *  - Supprimer une bibliothèque
 *  - Appuyer sur une bibliothèque → ouvrir AdminActivity pour ses tables
 */
public class BibliothequeActivity extends AppCompatActivity {

    private BibliothequeViewModel viewModel;

    private RecyclerView       recyclerView;
    private BiblioAdapter      adapter;
    private List<Bibliotheque> list = new ArrayList<>();
    private Button             btnAdd;
    private ProgressBar        progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bibliotheque);

        if (getSupportActionBar() != null)
            getSupportActionBar().setTitle("Gestion des Bibliothèques");

        viewModel    = new ViewModelProvider(this).get(BibliothequeViewModel.class);
        recyclerView = findViewById(R.id.recyclerView);
        btnAdd       = findViewById(R.id.btnAdd);
        progressBar  = findViewById(R.id.progressBar);

        adapter = new BiblioAdapter(list,
                this::openTableManagement,
                this::confirmDelete);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        setupObservers();
        viewModel.loadBibliotheques();

        btnAdd.setOnClickListener(v -> showAddDialog());
    }

    private void showAddDialog() {
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_add_bibliotheque, null);

        EditText etNom     = dialogView.findViewById(R.id.etNom);
        EditText etAdresse = dialogView.findViewById(R.id.etAdresse);
        Spinner  spinner   = dialogView.findViewById(R.id.spinnerType);

        String[] types = {"Tous niveaux", "L1-L3", "Master", "Doctorat", "Sciences", "Lettres"};
        spinner.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, types));

        new AlertDialog.Builder(this)
                .setTitle("Nouvelle bibliothèque")
                .setView(dialogView)
                .setPositiveButton("Ajouter", (d, w) -> {
                    String nom     = etNom.getText().toString().trim();
                    String adresse = etAdresse.getText().toString().trim();
                    String type    = spinner.getSelectedItem().toString();
                    viewModel.addBibliotheque(nom, type, adresse);
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void openTableManagement(Bibliotheque b) {
        Intent intent = new Intent(this, AdminActivity.class);
        intent.putExtra("idLibrary", b.getIdBiblio());
        intent.putExtra("nomLibrary", b.getNom());
        startActivity(intent);
    }

    private void confirmDelete(Bibliotheque b) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer ?")
                .setMessage("Supprimer \"" + b.getNom() + "\" et toutes ses tables ?")
                .setPositiveButton("Supprimer", (d, w) ->
                        viewModel.removeBibliotheque(b.getIdBiblio(), b.getNom()))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void setupObservers() {
        viewModel.getIsLoading().observe(this, loading ->
                progressBar.setVisibility(loading ? View.VISIBLE : View.GONE));

        viewModel.getBibliotheques().observe(this, items -> {
            list.clear();
            list.addAll(items);
            adapter.notifyDataSetChanged();
        });

        viewModel.getStatusMessage().observe(this, msg -> {
            if (msg == null) return;
            if (msg.startsWith("ADDED:") || msg.startsWith("REMOVED:")) {
                Toast.makeText(this, msg.split(":", 2)[1], Toast.LENGTH_SHORT).show();
            } else if (msg.startsWith("ERREUR:")) {
                Toast.makeText(this, msg.split(":", 2)[1], Toast.LENGTH_LONG).show();
            }
        });
    }

    // ─────────────────────────────────────────────────────────────
    // RecyclerView Adapter
    // ─────────────────────────────────────────────────────────────
    static class BiblioAdapter extends RecyclerView.Adapter<BiblioAdapter.VH> {

        interface OnClick       { void onClick(Bibliotheque b); }
        interface OnDeleteClick { void onDelete(Bibliotheque b); }

        private final List<Bibliotheque> list;
        private final OnClick            onClick;
        private final OnDeleteClick      onDelete;

        BiblioAdapter(List<Bibliotheque> list, OnClick onClick, OnDeleteClick onDelete) {
            this.list     = list;
            this.onClick  = onClick;
            this.onDelete = onDelete;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_bibliotheque, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Bibliotheque b = list.get(position);
            holder.tvNom.setText(b.getNom());
            holder.tvType.setText(b.getTypeNiveau());
            holder.tvAdresse.setText(b.getAdresse() != null ? b.getAdresse() : "");
            holder.itemView.setOnClickListener(v -> onClick.onClick(b));
            holder.btnDelete.setOnClickListener(v -> onDelete.onDelete(b));
        }

        @Override public int getItemCount() { return list.size(); }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvNom, tvType, tvAdresse;
            Button   btnDelete;
            VH(View v) {
                super(v);
                tvNom     = v.findViewById(R.id.tvNom);
                tvType    = v.findViewById(R.id.tvType);
                tvAdresse = v.findViewById(R.id.tvAdresse);
                btnDelete = v.findViewById(R.id.btnDelete);
            }
        }
    }
}
