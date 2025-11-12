package com.example.proyectofirebase;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText txtNombre, txtTopico;
    Button btnGuardar;
    RecyclerView recyclerView;
    Button btnSuscribir;

    UsuarioAdapter adapter;
    UsuarioViewModel viewModel;

    MqttHelper mqtt;   // ⭐ FALTABA ESTA LÍNEA ✔

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtNombre = findViewById(R.id.txtNombre);
        txtTopico = findViewById(R.id.txtTopico);
        btnGuardar = findViewById(R.id.btnGuardar);
        recyclerView = findViewById(R.id.recyclerView);
        btnSuscribir = findViewById(R.id.btnSuscribir);

        adapter = new UsuarioAdapter(new ArrayList<>(), usuario -> {
            viewModel.eliminar(usuario);
            Toast.makeText(this, "Eliminado", Toast.LENGTH_SHORT).show();
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(UsuarioViewModel.class);

        viewModel.getUsuarios().observe(this, usuarios -> adapter.setLista(usuarios));

        btnGuardar.setOnClickListener(v -> guardar());

        // =====================
        //   ⭐   MQTT
        // =====================
        mqtt = new MqttHelper("broker.hivemq.com", "AndroidApp001");
        mqtt.connect();



        btnSuscribir.setOnClickListener(v -> {
            String topico = txtTopico.getText().toString().trim();

            if (topico.isEmpty()) {
                Toast.makeText(this, "Ingresa un tópico para suscribirte", Toast.LENGTH_SHORT).show();
                return;
            }

            mqtt.subscribe(topico, (topic, msg) -> {
                Log.d("MQTT RX", "📥 " + topic + " -> " + msg);

                runOnUiThread(() -> {
                    // Guardar mensaje recibido en Room + Firebase
                    viewModel.insertar(new Usuario("MQTT", msg));
                });
            });

            Toast.makeText(this, "Suscrito a: " + topico, Toast.LENGTH_SHORT).show();
        });



    }

    private void guardar() {
        String mensaje = txtNombre.getText().toString();
        String topico = txtTopico.getText().toString();

        if (mensaje.isEmpty() || topico.isEmpty()) {
            Toast.makeText(this, "Completa los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1️⃣ Enviar mensaje MQTT
        mqtt.publish(topico, mensaje);

        // 2️⃣ Guardar en Room y Firebase
        viewModel.insertar(new Usuario(mensaje, topico));

        Toast.makeText(this, "Mensaje enviado y guardado", Toast.LENGTH_SHORT).show();

        txtNombre.setText("");
        txtTopico.setText("");
    }

}

