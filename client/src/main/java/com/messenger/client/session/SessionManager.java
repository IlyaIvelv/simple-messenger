package com.messenger.client.session;

import com.messenger.client.config.AppConfig;import com.messenger.shared.model.AuthRequest;
import com.messenger.shared.model.AuthResponse;
import com.messenger.shared.util.JsonUtil;

import javax.swing.*;
import java.io.*;
import java.net.Socket;

/**
 * Управляет сессией клиента: подключение к серверу, авторизация, закрытие соединения.
 * Использует одно соединение на весь сеанс работы приложения.
 */
public class SessionManager {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String login;
    private boolean authenticated = false;

    /**
     * Пытается авторизоваться на сервере.
     *
     * @param login    логин пользователя
     * @param password пароль (не хешированный)
     * @return true, если авторизация успешна
     */
    public boolean authenticate(String login, String password) {
        try {
            int port = AppConfig.SERVER_PORT;
            this.socket = new Socket("localhost", port);
            this.out = new PrintWriter(socket.getOutputStream(), true);
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.login = login;

            // Отправляем запрос на авторизацию
            out.println(JsonUtil.toJson(new AuthRequest(login, password)));

            // Ждём ответ от сервера
            AuthResponse response = JsonUtil.fromJson(in.readLine(), AuthResponse.class);
            authenticated = response.success();
            if (!authenticated) {
                close();
            }
            return authenticated;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Ошибка подключения: " + e.getMessage());
            return false;
        }
    }

    public Socket getSocket() { return socket; }
    public PrintWriter getOut() { return out; }
    public BufferedReader getIn() { return in; }
    public String getLogin() { return login; }
    public boolean isAuthenticated() { return authenticated; }

    /**
     * Закрывает соединение с сервера.
     */
    public void close() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException ignored) {}
        authenticated = false;
    }
}