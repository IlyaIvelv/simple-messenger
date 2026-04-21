package com.messenger.client.ui;

import com.messenger.client.session.SessionManager;

import javax.swing.*;
import java.awt.*;

/**
 * Диалог входа: запрашивает логин и пароль, выполняет авторизацию через SessionManager.
 * При успехе сохраняет экземпляр SessionManager для последующего использования в MainWindow.
 */
public class LoginDialog extends JDialog {
    private final JTextField loginField = new JTextField(20);
    private final JPasswordField passField = new JPasswordField(20);
    private SessionManager sessionManager;
    private boolean authenticated = false;

    public LoginDialog() {
        setModal(true);
        setTitle("Вход");
        JPanel p = new JPanel(new GridLayout(3, 2, 5, 5));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(new JLabel("Логин:")); p.add(loginField);
        p.add(new JLabel("Пароль:")); p.add(passField);
        JButton btn = new JButton("Войти");
        btn.addActionListener(e -> authenticate());
        p.add(btn);
        add(p);
        pack();
        setLocationRelativeTo(null);

        // Обработка закрытия окна через крестик
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                // Закрываем сессию, если она была создана
                if (sessionManager != null) {
                    sessionManager.close();
                }
                // Закрываем диалог
                dispose();
            }
        });
    }

    /**
     * Выполняет авторизацию при нажатии кнопки "Войти".
     */
    private void authenticate() {
        String login = loginField.getText().trim();
        String password = new String(passField.getPassword());
        if (login.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Заполните оба поля");
            return;
        }

        sessionManager = new SessionManager();
        if (sessionManager.authenticate(login, password)) {
            authenticated = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Неверный логин или пароль");
        }
    }

    public SessionManager getSessionManager() { return sessionManager; }
    public boolean isAuthenticated() { return authenticated; }
}