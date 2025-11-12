package com.example.proyectofirebase;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "usuarios")
public class Usuario {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String nombre;
    public String topico;

    public Usuario() {
        // Constructor vacío requerido por Firebase
    }

    public Usuario(String nombre, String topico) {
        this.nombre = nombre;
        this.topico = topico;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public String getTopico() { return topico; }
}
