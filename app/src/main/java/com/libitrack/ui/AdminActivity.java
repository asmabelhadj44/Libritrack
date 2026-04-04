package com.libitrack.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.libitrack.R;
import com.libitrack.model.Table;
import com.libitrack.viewmodel.AdminViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * AdminActivity
 * Panel administrateur :
 *  - Voir toutes les tables + leurs statuts
 *  - Ajouter / supprimer une table
 *  - Afficher les statistiques de réservations
 */
public class AdminActivity extends AppCompatActivity {

    private AdminViewModel viewModel;

    private RecyclerView  recyclerTables;
    private TableAdapter  adapter;
    private List<Table>   tablesList = new ArrayList<>();

    private Button      btnAddTable;
    private Button      btnViewStats;
    private ProgressBar progressBar;

    // Stats
    private TextView tvStatActives, tvStatAnnulees, tvStatTerminees, tvStatTotal;

    private static final String ID_LIBRARY = "biblio_principale";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        if (getSupportActionBar() != null)
            getSupportActionBar().setTitle("Panel Administrateur");

        viewModel = new ViewModelProvider(this).get(AdminViewModel.class);

        recyclerTables  = findViewById(R.id.recyclerTables);
        btnAddTable     = findViewById(R.id.btnAddTable);
        btnViewStats    = findViewById(R.id.btnViewStats);
        progressBar     = findViewById(R.id.progressBar);
        tvStatActives   = findViewById(R.id.tvStatActives);
        tvStatAnnulees  = findViewById(R.id.tvStatAnnulees);
        tvStatTerminees = findViewById(R.id.tvStatTerminees);
        tvStatTotal     = findViewById(R.id.tvStatTotal);

        adapter = new TableAdapter(tablesList, this::confirmRemoveTable);
        recyclerTables.setLayoutManager(new LinearLayoutManager(this));
        recyclerTables.setAdapter(adapter);

        setupObservers();

        // Charger les tables en temps réel
        viewModel.loadAllTables(ID_LIBRARY);

        // ── Ajouter une table ────────────────────────────────────
        btnAddTable.setOnClickListener(v -> showAddTableDialog());

        // ── Voir les statistiques ────────────────────────────────
        btnViewStats.setOnClickListener(v -> viewModel.loadStatistics());
    }

    private void showAddTableDialog() {
        EditText input = new EditText(this);
        input.setHint("Numéro de la table");
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);

        new AlertDialog.Builder(this)
                .setTitle("Ajouter une table")
                .setView(input)
                .setPositiveButton("Ajouter", (dialog, which) -> {
                    String val = input.getText().toString().trim();
                    if (val.isEmpty()) {
                        Toast.makeText(this, "Entrez un numéro.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    viewModel.addTable(Integer.parseInt(val), ID_LIBRARY);
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void confirmRemoveTable(Table table) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer la table ?")
                .setMessage("Table n°" + table.getNumero() + " — statut : " + table.getStatus())
                .setPositiveButton("Supprimer", (d, w) ->
                        viewModel.removeTable(table.getIdTable(), ID_LIBRARY))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void setupObservers() {
        viewModel.getIsLoading().observe(this, loading ->
                progressBar.setVisibility(loading ? View.VISIBLE : View.GONE));

        viewModel.getAllTables().observe(this, tables -> {
            tablesList.clear();
            tablesList.addAll(tables);
            adapter.notifyDataSetChanged();
        });

        viewModel.getStatusMessage().observe(this, msg -> {
            if (msg == null) return;
            if (msg.startsWith("TABLE_ADDED:") || msg.startsWith("TABLE_REMOVED:")) {
                Toast.makeText(this, msg.split(":")[1], Toast.LENGTH_SHORT).show();
            } else if (msg.startsWith("ERREUR:")) {
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getStatistics().observe(this, stats -> {
            if (stats == null) return;
            tvStatActives.setText("Actives   : " + stats.get("actives"));
            tvStatAnnulees.setText("Annulées  : " + stats.get("annulees"));
            tvStatTerminees.setText("Terminées : " + stats.get("terminees"));
            tvStatTotal.setText("Total     : " + stats.get("total"));
        });
    }

    // ─────────────────────────────────────────────────────────────
    // RecyclerView Adapter pour les tables
    // ─────────────────────────────────────────────────────────────
    static class TableAdapter extends RecyclerView.Adapter<TableAdapter.VH> {

        interface OnDeleteClick { void onDelete(Table table); }

        private final List<Table>   list;
        private final OnDeleteClick deleteCallback;

        TableAdapter(List<Table> list, OnDeleteClick cb) {
            this.list           = list;
            this.deleteCallback = cb;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_table, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Table t = list.get(position);
            holder.tvNumero.setText("Table n°" + t.getNumero());

            String statusLabel;
            int    statusColor;
            switch (t.getStatus()) {
                case "occupée":
                    statusLabel = "🔴 Occupée";
                    statusColor = 0xFFB71C1C;
                    break;
                case "réservée":
                    statusLabel = "🟡 Réservée";
                    statusColor = 0xFFF57F17;
                    break;
                default:
                    statusLabel = "🟢 Libre";
                    statusColor = 0xFF2E7D32;
            }
            holder.tvStatus.setText(statusLabel);
            holder.tvStatus.setTextColor(statusColor);
            holder.btnDelete.setOnClickListener(v -> deleteCallback.onDelete(t));
        }

        @Override
        public int getItemCount() { return list.size(); }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvNumero, tvStatus;
            Button   btnDelete;
            VH(View v) {
                super(v);
                tvNumero  = v.findViewById(R.id.tvNumero);
                tvStatus  = v.findViewById(R.id.tvStatus);
                btnDelete = v.findViewById(R.id.btnDelete);
            }
        }
    }
}
