package com.example.proyectofirebase;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;

import java.util.List;

@Dao
public interface UsuarioDao {

    @Insert
    void insertar(Usuario usuario);

    @Delete
    void eliminar(Usuario usuario);

    @Query("DELETE FROM usuarios")
    void borrarTodo();

    @Query("SELECT * FROM usuarios ORDER BY id DESC")
    LiveData<List<Usuario>> listar();
}

