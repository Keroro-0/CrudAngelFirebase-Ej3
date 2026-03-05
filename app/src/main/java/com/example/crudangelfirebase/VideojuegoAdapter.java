package com.example.crudangelfirebase;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.firebase.database.FirebaseDatabase;
import java.util.List;

public class VideojuegoAdapter extends RecyclerView.Adapter<VideojuegoAdapter.ViewHolder> {

    private List<Videojuego> lista;

    public VideojuegoAdapter(List<Videojuego> lista) {
        this.lista = lista;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_videojuego, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Videojuego juego = lista.get(position);
        holder.tvTitulo.setText(juego.getTitulo());
        holder.tvPrecio.setText(String.format("%.2f €", juego.getPrecio()));

        Glide.with(holder.itemView.getContext())
                .load(juego.getUrlFoto())
                .placeholder(android.R.drawable.ic_menu_report_image)
                .error(android.R.drawable.ic_menu_close_clear_cancel)
                .into(holder.imgFoto);

        holder.btnEditar.setOnClickListener(v -> {
            Intent intent = new Intent(holder.itemView.getContext(), InsertEditActivity.class);
            intent.putExtra("videojuego", juego);
            holder.itemView.getContext().startActivity(intent);
        });

        // --- LÓGICA DE BORRADO SINCRONIZADO ---
        holder.btnEliminar.setOnClickListener(v -> {
            // 1. Borramos en Firebase
            FirebaseDatabase.getInstance().getReference("videojuegos")
                    .child(juego.getId())
                    .removeValue()
                    .addOnSuccessListener(aVoid -> {
                        // 2. Si Firebase confirma el borrado, borramos en Room
                        eliminarDeRoom(holder.itemView.getContext(), juego.getId());
                        Toast.makeText(holder.itemView.getContext(), "Eliminado de Nube y Local", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(holder.itemView.getContext(), "Error al eliminar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }

    // Método de apoyo para borrar en el hilo secundario de Room
    private void eliminarDeRoom(android.content.Context context, String id) {
        new Thread(() -> {
            AppDatabase.getInstance(context).videojuegoDao().eliminarPorId(id);
        }).start();
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvPrecio;
        ImageView imgFoto;
        ImageButton btnEliminar, btnEditar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvTitulo);
            tvPrecio = itemView.findViewById(R.id.tvPrecio);
            imgFoto = itemView.findViewById(R.id.imgJuego);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
            btnEditar = itemView.findViewById(R.id.btnEditar);
        }
    }
}