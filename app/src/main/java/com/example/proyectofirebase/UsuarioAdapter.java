package com.example.proyectofirebase;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class UsuarioAdapter extends RecyclerView.Adapter<UsuarioAdapter.ViewHolder> {

    private List<Usuario> lista;
    private OnEliminarClickListener listener;

    public UsuarioAdapter(List<Usuario> lista, OnEliminarClickListener listener) {
        this.lista = lista;
        this.listener = listener;
    }

    public void setLista(List<Usuario> nuevaLista) {
        this.lista = nuevaLista;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_usuario, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Usuario u = lista.get(position);

        holder.tvNombre.setText(u.getNombre());
        holder.tvTopico.setText(u.getTopico());

        holder.btnEliminar.setOnClickListener(v -> listener.onEliminarClick(u));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvNombre, tvTopico;
        Button btnEliminar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvTopico = itemView.findViewById(R.id.tvTopico);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
        }
    }

    public interface OnEliminarClickListener {
        void onEliminarClick(Usuario usuario);
    }
}
