package ma.projet.restclient.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import ma.projet.restclient.R;
import ma.projet.restclient.entities.Compte;

public class CompteAdapter extends RecyclerView.Adapter<CompteAdapter.Holder> {

    public interface OnActionListener {
        void onEdit(Compte compte);
        void onDelete(Compte compte);
    }

    private final List<Compte> data = new ArrayList<>();
    private final OnActionListener listener;

    public CompteAdapter(OnActionListener listener) {
        this.listener = listener;
    }

    public void setData(List<Compte> comptes) {
        data.clear();
        if (comptes != null) data.addAll(comptes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_compte, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Compte c = data.get(position);

        h.tvId.setText("ID: " + c.getId());
        h.tvSolde.setText(String.format("Solde: %.2f", c.getSolde()));
        h.tvType.setText("Type: " + c.getType());
        h.tvDate.setText("Date: " + c.getDateCreation());

        h.btnEdit.setOnClickListener(v -> listener.onEdit(c));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(c));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView tvId, tvSolde, tvType, tvDate;
        Button btnEdit, btnDelete;

        public Holder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tvId);
            tvSolde = itemView.findViewById(R.id.tvSolde);
            tvType = itemView.findViewById(R.id.tvType);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
