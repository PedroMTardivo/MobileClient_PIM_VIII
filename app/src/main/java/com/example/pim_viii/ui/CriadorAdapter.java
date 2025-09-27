package com.example.pim_viii.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton; // Changed to ImageButton
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pim_viii.R;
import com.example.pim_viii.models.Criador;

import java.util.List;

public class CriadorAdapter extends RecyclerView.Adapter<CriadorAdapter.CriadorViewHolder> {

    private List<Criador> criadores;
    private Context context;
    private OnCriadorInteractionListener listener;

    public interface OnCriadorInteractionListener {
        void onCriadorSelected(Criador criador);
        void onCriadorDeleteClicked(Criador criador);
    }

    public CriadorAdapter(Context context, List<Criador> criadores, OnCriadorInteractionListener listener) {
        this.context = context;
        this.criadores = criadores;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CriadorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_criador, parent, false);
        return new CriadorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CriadorViewHolder holder, int position) {
        Criador criador = criadores.get(position);
        holder.tvNome.setText(criador.getNome());
        holder.tvContagem.setText(String.valueOf(criador.getContagemConteudos()) + " conteúdos");

        // if (holder.ivIcon != null) { // ivIcon is not in item_criador.xml
        //     holder.ivIcon.setImageResource(R.drawable.ic_person_placeholder);
        // }

        if (holder.btnDelete != null) {
            holder.btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCriadorDeleteClicked(criador);
                }
            });
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCriadorSelected(criador);
            }
        });
    }

    @Override
    public int getItemCount() {
        return criadores == null ? 0 : criadores.size();
    }

    public static class CriadorViewHolder extends RecyclerView.ViewHolder {
        TextView tvNome, tvContagem;
        ImageButton btnDelete; // Matched to ImageButton in item_criador.xml
        ImageView ivIcon;   // This view is not in item_criador.xml

        public CriadorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNome = itemView.findViewById(R.id.tvCriadorNome);
            tvContagem = itemView.findViewById(R.id.tvConteudoCount);
            btnDelete = itemView.findViewById(R.id.btnDeleteCriador);
            // ivIcon = itemView.findViewById(R.id.ivCriadorIcon); // This ID does not exist in item_criador.xml
        }
    }

    public void updateCriadores(List<Criador> newCriadores) {
        this.criadores.clear();
        if (newCriadores != null) {
            this.criadores.addAll(newCriadores);
        }
        notifyDataSetChanged();
    }

    public void addCriador(Criador criador) {
        this.criadores.add(criador);
        notifyItemInserted(this.criadores.size() - 1);
    }

    public void removeCriador(Criador criador) {
        int position = this.criadores.indexOf(criador);
        if (position != -1) {
            this.criadores.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, this.criadores.size());
        }
    }
}
