package com.messenger.client.ui;

import com.messenger.client.network.MessageHandler;
import com.messenger.client.session.SessionManager;
import com.messenger.client.ui.components.MessageBubble;
import com.messenger.shared.model.Message;

import javax.swing.*;
import java.awt.*;
import java.io.PrintWriter;
import java.util.List;

public class MainWindow extends JFrame {
    private final SessionManager sessionManager;
    private final MessageHandler messageHandler;
    private final DefaultListModel<String> contactModel = new DefaultListModel<>();
    private final JList<String> contactList = new JList<>(contactModel);
    private final DefaultListModel<Component> chatModel = new DefaultListModel<>();
    private final JList<Component> chatList = new JList<>(chatModel);
    private final JTextArea inputArea = new JTextArea(3, 30);
    private final PrintWriter out;
    private String selectedContact;

    public MainWindow(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
        this.out = sessionManager.getOut();

        this.messageHandler = new MessageHandler(sessionManager.getIn(), this::onMessage);
        new Thread(messageHandler).start();

        initUI();
        setupContacts();

        // 🔑 ГАРАНТИРОВАННОЕ закрытие: устанавливаем listener ДО setVisible
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                // В фоновом потоке — чтобы не блокировать EDT
                new Thread(() -> {
                    try {
                        messageHandler.stop();
                        sessionManager.close();
                    } catch (Exception ignored) {}
                    // Возврат в EDT для безопасного закрытия
                    SwingUtilities.invokeLater(() -> {
                        setVisible(false);
                        dispose();
                    });
                }).start();
            }
        });

        setVisible(true); // ← ВЫЗЫВАЕМ ПОСЛЕ ВСЕХ НАСТРОЕК
    }

    private void initUI() {
        setTitle("Simple Messenger — " + sessionManager.getLogin());
        setSize(800, 600);
        setLayout(new BorderLayout(5, 5));

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(new JLabel("Контакты", SwingConstants.CENTER), BorderLayout.NORTH);
        leftPanel.add(new JScrollPane(contactList), BorderLayout.CENTER);
        contactList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectedContact = contactList.getSelectedValue();
            }
        });
        leftPanel.setPreferredSize(new Dimension(180, getHeight()));

        chatList.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> value);
        JScrollPane chatScroll = new JScrollPane(chatList);

        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        inputArea.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "send");
        inputArea.getActionMap().put("send", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                send();
            }
        });

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.add(new JScrollPane(inputArea), BorderLayout.CENTER);
        JButton sendButton = new JButton("➤");
        sendButton.addActionListener(e -> send());
        bottomPanel.add(sendButton, BorderLayout.EAST);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        add(leftPanel, BorderLayout.WEST);
        add(chatScroll, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void setupContacts() {
        List.of("alice", "bob", "test")
                .stream()
                .filter(name -> !name.equals(sessionManager.getLogin()))
                .forEach(contactModel::addElement);
    }

    private void send() {
        String text = inputArea.getText().trim();
        if (!text.isEmpty() && selectedContact != null) {
            Message msg = Message.text(sessionManager.getLogin(), selectedContact, text);
            out.println(com.messenger.shared.util.JsonUtil.toJson(msg));
            appendToChat("Вы", text, true);
            inputArea.setText("");
        }
    }

    private void onMessage(Message msg) {
        SwingUtilities.invokeLater(() -> {
            if (msg.to().equals(sessionManager.getLogin()) || msg.from().equals(sessionManager.getLogin())) {
                appendToChat(msg.from(), msg.content(), msg.from().equals(sessionManager.getLogin()));
            }
        });
    }

    private void appendToChat(String sender, String text, boolean isOwn) {
        MessageBubble bubble = new MessageBubble(sender + ": " + text, isOwn);
        chatModel.addElement(bubble);
        chatList.ensureIndexIsVisible(chatModel.getSize() - 1);
    }
}