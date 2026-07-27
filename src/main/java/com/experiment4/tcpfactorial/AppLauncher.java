package com.experiment4.tcpfactorial;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Main launcher window. It opens the TCP server and TCP client windows.
 */
public class AppLauncher extends JFrame {

    public AppLauncher() {
        initComponents();
    }

    private void initComponents() {
        setTitle("TCP Factorial Application");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(600, 260));
        setLocationByPlatform(true);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(UiStyle.BACKGROUND);
        UiStyle.addPadding(root, 18, 18, 18, 18);
        setContentPane(root);

        JPanel header = new JPanel(new BorderLayout(4, 4));
        header.setOpaque(false);
        header.add(UiStyle.title("TCP Factorial Application"), BorderLayout.NORTH);
        header.add(UiStyle.subtitle("Simple TCP server and client for calculating factorial values from 1 to 9."), BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);

        JPanel center = UiStyle.cardPanel();
        center.setLayout(new BorderLayout(10, 12));
        root.add(center, BorderLayout.CENTER);

        JLabel instruction = new JLabel("Start the server first, then open the client and send a number.");
        instruction.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
        instruction.setForeground(UiStyle.TEXT);
        center.add(instruction, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        buttons.setBackground(UiStyle.WHITE);

        javax.swing.JButton serverButton = UiStyle.button("Server", UiStyle.BLUE_BORDER);
        serverButton.addActionListener(e -> new FactorialServerFrame().setVisible(true));
        buttons.add(serverButton);

        javax.swing.JButton clientButton = UiStyle.button("Client", UiStyle.GREEN_BORDER);
        clientButton.addActionListener(e -> new FactorialClientFrame().setVisible(true));
        buttons.add(clientButton);

        javax.swing.JButton exitButton = UiStyle.button("Exit", UiStyle.RED_BORDER);
        exitButton.addActionListener(e -> System.exit(0));
        buttons.add(exitButton);

        center.add(buttons, BorderLayout.CENTER);

        JLabel note = new JLabel("Protocol: client sends one integer. Server returns the factorial result.");
        note.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
        note.setForeground(UiStyle.MUTED);
        center.add(note, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Use default Swing look and feel if system style is unavailable.
        }
        SwingUtilities.invokeLater(() -> new AppLauncher().setVisible(true));
    }
}
