package com.example.proyectofirebase;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UsuarioViewModel extends AndroidViewModel {

    private UsuarioDao usuarioDao;
    private LiveData<List<Usuario>> listaUsuarios;
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    DatabaseReference firebaseDB;

    public UsuarioViewModel(@NonNull Application application) {
        super(application);

        AppDatabase db = AppDatabase.getInstancia(application);
        usuarioDao = db.usuarioDao();
        listaUsuarios = usuarioDao.listar();

        firebaseDB = FirebaseDatabase.getInstance().getReference("usuarios");

        // 🔥 SINCRONIZAR FIREBASE → ROOM
        firebaseDB.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                executor.execute(() -> {
                    usuarioDao.borrarTodo();

                    for (DataSnapshot child : snapshot.getChildren()) {
                        Usuario u = child.getValue(Usuario.class);
                        if (u != null) usuarioDao.insertar(u);
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    public LiveData<List<Usuario>> getUsuarios() {
        return listaUsuarios;
    }

    public void insertar(Usuario usuario) {
        executor.execute(() -> {
            usuarioDao.insertar(usuario);
            firebaseDB.push().setValue(usuario);
        });
    }

    public void eliminar(Usuario usuario) {
        executor.execute(() -> {
            usuarioDao.eliminar(usuario);

            firebaseDB.orderByChild("nombre")
                    .equalTo(usuario.getNombre())
                    .get()
                    .addOnSuccessListener(snapshot -> {
                        for (DataSnapshot child : snapshot.getChildren()) {
                            child.getRef().removeValue();
                        }
                    });
        });
    }
}
