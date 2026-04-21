package com.messenger.client;

import com.formdev.flatlaf.FlatDarkLaf;
import com.messenger.client.ui.LoginDialog;
import com.messenger.client.session.SessionManager;
import com.messenger.client.ui.MainWindow;

import javax.swing.*;

/**
 * Точка входа клиента.
 * Устанавливает тёмную тему FlatLaf и запускает диалог входа.
 */
public class ClientApp {
    public static void main(String[] args) {
        FlatDarkLaf.setup();
        SwingUtilities.invokeLater(() -> {
            LoginDialog login = new LoginDialog();
            login.setVisible(true);
            if (login.isAuthenticated()) {
                SessionManager session = login.getSessionManager();
                new MainWindow(session).setVisible(true);
            }
        });
    }
}