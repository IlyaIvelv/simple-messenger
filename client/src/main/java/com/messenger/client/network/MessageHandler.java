package com.messenger.client.network;

import com.messenger.shared.model.Message;
import com.messenger.shared.util.JsonUtil;

import java.io.BufferedReader;
import java.util.function.Consumer;

/**
 * Фоновый поток для чтения входящих сообщений от сервера.
 * Преобразует JSON в объект Message и передаёт его через колбэк в UI.
 */
public class MessageHandler implements Runnable {
    private final BufferedReader reader;
    private final Consumer<Message> onMessage;
    private volatile boolean running = true;

    public MessageHandler(BufferedReader reader, Consumer<Message> onMessage) {
        this.reader = reader;
        this.onMessage = onMessage;
    }

    @Override
    public void run() {
        try {
            String line;
            while (running && (line = reader.readLine()) != null) {
                Message msg = JsonUtil.fromJson(line, Message.class);
                onMessage.accept(msg);
            }
        } catch (Exception ignored) {
            // Соединение разорвано — выходим из цикла
        }
    }

    /**
     * Останавливает чтение сообщений.
     */
    public void stop() {
        running = false;
    }
}