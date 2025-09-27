package com.example.pim_viii.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pim_viii.R; // For layout and view IDs
import com.example.pim_viii.models.Conteudo;

import java.util.List;


public class ConteudoAdapter extends RecyclerView.Adapter<ConteudoAdapter.ConteudoViewHolder> {

    private List<Conteudo> conteudos;
    private Context context;
    private OnConteudoInteractionListener listener;

    public interface OnConteudoInteractionListener {
        void onConteudoSelected(Conteudo conteudo);
        void onConteudoEditClicked(Conteudo conteudo);
        void onConteudoDeleteClicked(Conteudo conteudo);
    }

    public ConteudoAdapter(Context context, List<Conteudo> conteudos, OnConteudoInteractionListener listener) {
        this.context = context;
        this.conteudos = conteudos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ConteudoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_conteudo, parent, false);
        return new ConteudoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ConteudoViewHolder holder, int position) {
        Conteudo conteudo = conteudos.get(position);

        holder.tvTitulo.setText(conteudo.getTitulo());
        holder.tvTipo.setText("Tipo: " + (conteudo.getVarchar() != null ? conteudo.getVarchar() : "N/A"));

        // Indicador visual para arquivo anexado
        if (conteudo.getArquivoPath() != null && !conteudo.getArquivoPath().isEmpty()) {

        } else {

        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onConteudoSelected(conteudo);
            }
        });

        if (holder.btnEdit != null) {
            holder.btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onConteudoEditClicked(conteudo);
                }
            });
        }

        if (holder.btnDelete != null) {
            holder.btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onConteudoDeleteClicked(conteudo);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return conteudos == null ? 0 : conteudos.size();
    }

    public static class ConteudoViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvTipo;
        ImageView ivAttachmentIndicator;
        ImageButton btnEdit, btnDelete;

        public ConteudoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvConteudoTitulo);
            tvTipo = itemView.findViewById(R.id.tvConteudoTipo);
            ivAttachmentIndicator = itemView.findViewById(R.id.ivAttachmentIndicator);
            btnEdit = itemView.findViewById(R.id.btnEditConteudo);
            btnDelete = itemView.findViewById(R.id.btnDeleteConteudo);
        }
    }

    public void updateConteudos(List<Conteudo> newConteudos) {
        this.conteudos.clear();
        if (newConteudos != null) {
            this.conteudos.addAll(newConteudos);
        }
        notifyDataSetChanged();
    }

    public void addConteudo(Conteudo conteudo) {
        if (this.conteudos == null) {
            this.conteudos = new java.util.ArrayList<>();
        }
        this.conteudos.add(conteudo);
        notifyItemInserted(this.conteudos.size() - 1);
    }

    public void updateConteudo(Conteudo conteudo) {
        int index = -1;
        for (int i = 0; i < conteudos.size(); i++) {
            if (conteudos.get(i).getId() == conteudo.getId()) {
                index = i;
                break;
            }
        }
        if (index != -1) {
            conteudos.set(index, conteudo);
            notifyItemChanged(index);
        }
    }

    public void removeConteudo(Conteudo conteudo) {
        int index = -1;
        for (int i = 0; i < conteudos.size(); i++) {
            if (conteudos.get(i).getId() == conteudo.getId()) {
                index = i;
                break;
            }
        }
        if (index != -1) {
            conteudos.remove(index);
            notifyItemRemoved(index);
            notifyItemRangeChanged(index, conteudos.size());
        }
    }
}
