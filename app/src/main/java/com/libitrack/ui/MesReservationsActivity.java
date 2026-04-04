package com.libitrack.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.libitrack.R;
import com.libitrack.model.Reservation;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * MesReservationsActivity
 * Affiche la liste des réservations de l'étudiant connecté.
 */
public class MesReservationsActivity extends AppCompatActivity {

    private RecyclerView         recyclerView;
    private ReservationAdapter   adapter;
    private List<Reservation>    reservations = new ArrayList<>();
    private TextView             tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mes_reservations);

        if (getSupportActionBar() != null)
            getSupportActionBar().setTitle("Mes Réservations");

        recyclerView = findViewById(R.id.recyclerView);
        tvEmpty      = findViewById(R.id.tvEmpty);

        adapter = new ReservationAdapter(reservations);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadReservations();
    }

    private void loadReservations() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseFirestore.getInstance()
                .collection("reservations")
                .whereEqualTo("idUser", uid)
                .orderBy("dateReservation",
                        com.google.firebase.firestore.Query.Direction.DESCENDING)
                .addSnapshotListener((snap, e) -> {
                    if (snap == null) return;
                    reservations.clear();
                    for (QueryDocumentSnapshot doc : snap) {
                        Reservation r = doc.toObject(Reservation.class);
                        r.setIdReservation(doc.getId());
                        reservations.add(r);
                    }
                    adapter.notifyDataSetChanged();
                    tvEmpty.setVisibility(reservations.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }

    // ─────────────────────────────────────────────────────────────
    // RecyclerView Adapter
    // ─────────────────────────────────────────────────────────────
    static class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.VH> {

        private final List<Reservation> list;
        private final SimpleDateFormat  sdf =
                new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE);

        ReservationAdapter(List<Reservation> list) { this.list = list; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_reservation, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Reservation r = list.get(position);

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(v.getContext(), ReservationDetailActivity.class);
                intent.putExtra(ReservationDetailActivity.EXTRA_RESERVATION_ID, r.getIdReservation());
                v.getContext().startActivity(intent);
            });

            // Status avec couleur
            String statusLabel;
            int    statusColor;
            switch (r.getStatus()) {
                case "active":
                    statusLabel = "🟢 Active";
                    statusColor = 0xFF2E7D32;
                    break;
                case "annulée":
                    statusLabel = "🔴 Annulée";
                    statusColor = 0xFFB71C1C;
                    break;
                case "terminée":
                    statusLabel = "⚫ Terminée";
                    statusColor = 0xFF424242;
                    break;
                default:
                    statusLabel = "🟡 En attente";
                    statusColor = 0xFFF57F17;
            }

            holder.tvStatus.setText(statusLabel);
            holder.tvStatus.setTextColor(statusColor);
            holder.tvTableId.setText("Table : " + r.getIdTable());

            if (r.getHeureDebut() != null) {
                Date d = r.getHeureDebut().toDate();
                holder.tvDate.setText("Début : " + sdf.format(d));
            }
            if (r.getHeureFin() != null) {
                Date d = r.getHeureFin().toDate();
                holder.tvHeureFin.setText("Fin : " + sdf.format(d));
            }
        }

        @Override
        public int getItemCount() { return list.size(); }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvStatus, tvTableId, tvDate, tvHeureFin;
            VH(View v) {
                super(v);
                tvStatus   = v.findViewById(R.id.tvStatus);
                tvTableId  = v.findViewById(R.id.tvTableId);
                tvDate     = v.findViewById(R.id.tvDate);
                tvHeureFin = v.findViewById(R.id.tvHeureFin);
            }
        }
    }
}
