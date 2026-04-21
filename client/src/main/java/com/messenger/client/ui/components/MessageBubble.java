package com.messenger.client.ui.components;

import javax.swing.*;
import java.awt.*;

/**
 * Визуальный элемент сообщения в чате — "пузырёк" с текстом.
 * Цвет зависит от того, отправил ли его текущий пользователь.
 */
public class MessageBubble extends JPanel {
    private final JLabel label = new JLabel();

    /**
     * Создаёт пузырёк сообщения.
     *
     * @param text    текст сообщения
     * @param isOwn   true — если сообщение от текущего пользователя
     */
    public MessageBubble(String text, boolean isOwn) {
        setLayout(new FlowLayout(isOwn ? FlowLayout.RIGHT : FlowLayout.LEFT, 5, 5));
        label.setText("<html><body style='width: 300px'>" + text + "</body></html>");
        label.setOpaque(true);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createRaisedBevelBorder(),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        if (isOwn) {
            // Свой цвет — синий
            label.setBackground(new Color(0x007AFF));
            label.setForeground(Color.WHITE);
        } else {
            // Чужой — тёмно-серый
            label.setBackground(new Color(0x2A2F3B));
            label.setForeground(Color.WHITE);
        }

        add(label);
        setMaximumSize(new Dimension(400, Short.MAX_VALUE));
    }
}