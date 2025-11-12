package com.example.proyectofirebase;

import android.util.Log;

import com.hivemq.client.mqtt.MqttClient;
import com.hivemq.client.mqtt.mqtt3.Mqtt3AsyncClient;

import java.nio.charset.StandardCharsets;

public class MqttHelper {

    private final Mqtt3AsyncClient client;
    private static final String TAG = "MQTT";

    private String pendingTopic = null;
    private MqttCallback pendingCallback = null;

    public MqttHelper(String serverUri, String clientId) {

        client = MqttClient.builder()
                .useMqttVersion3()
                .serverHost("broker.hivemq.com")
                .serverPort(1883)
                .identifier(clientId)
                .buildAsync();
    }

    public void connect() {
        client.connect()
                .whenComplete((connAck, error) -> {
                    if (error != null) {
                        Log.e(TAG, "❌ Error al conectar", error);
                    } else {
                        Log.d(TAG, "✔ MQTT conectado!");

                        if (pendingTopic != null && pendingCallback != null) {
                            subscribeInternal(pendingTopic, pendingCallback);
                        }
                    }
                });
    }

    public void subscribe(String topic, MqttCallback callback) {
        pendingTopic = topic;
        pendingCallback = callback;

        if (client.getState().isConnected()) {
            subscribeInternal(topic, callback);
        }
    }

    private void subscribeInternal(String topic, MqttCallback callback) {

        client.subscribeWith()
                .topicFilter(topic)
                .callback(publish -> {
                    String msg = new String(publish.getPayloadAsBytes(), StandardCharsets.UTF_8);
                    callback.onMessage(topic, msg);
                })
                .send()
                .whenComplete((subAck, error) -> {
                    if (error != null) {
                        Log.e(TAG, "❌ Error al suscribir a " + topic, error);
                    } else {
                        Log.d(TAG, "📡 Suscrito a: " + topic);
                    }
                });
    }

    public void publish(String topic, String message) {
        client.publishWith()
                .topic(topic)
                .payload(message.getBytes(StandardCharsets.UTF_8))
                .send()
                .whenComplete((ack, error) -> {
                    if (error != null) {
                        Log.e("MQTT", "❌ Error al publicar", error);
                    } else {
                        Log.d("MQTT", "📤 Publicado en: " + topic);
                    }
                });
    }

    public interface MqttCallback {
        void onMessage(String topic, String msg);
    }
}
