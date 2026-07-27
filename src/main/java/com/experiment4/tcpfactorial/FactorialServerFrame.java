package com.experiment4.tcpfactorial;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * TCP server window. It accepts client requests, calculates factorials,
 * and sends the result back to the client through a socket connection.
 */
public class FactorialServerFrame extends JFrame {

    private JTextField portField;
    private JLabel statusLabel;
    private JTextArea logArea;

    private volatile boolean running;
    private ServerSocket serverSocket;
    private Thread serverThread;
    private ExecutorService clientPool;

    public FactorialServerFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle("TCP Factorial Server");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(700, 480));
        setLocationByPlatform(true);

        JPanel root = new JPanel(new BorderLayout(18, 18));
        root.setBackground(UiStyle.BACKGROUND);
        UiStyle.addPadding(root, 22, 22, 22, 22);
        setContentPane(root);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UiStyle.title("TCP Factorial Server"), BorderLayout.NORTH);
        header.add(UiStyle.subtitle("Receives an integer from the client, calculates n!, and returns the result."), BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);

        JPanel card = UiStyle.cardPanel();
        card.setLayout(new BorderLayout(12, 12));
        root.add(card, BorderLayout.CENTER);

        JPanel controls = new JPanel(new GridBagLayout());
        controls.setBackground(UiStyle.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel portLabel = new JLabel("Server Port:");
        portLabel.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        controls.add(portLabel, gbc);

        portField = new JTextField("5000");
        UiStyle.styleTextField(portField);
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1;
        controls.add(portField, gbc);

        javax.swing.JButton startButton = UiStyle.button("Start Server", UiStyle.BLUE_BORDER);
        startButton.addActionListener(e -> startServer());
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.weightx = 0;
        controls.add(startButton, gbc);

        javax.swing.JButton stopButton = UiStyle.button("Stop Server", UiStyle.RED_BORDER);
        stopButton.addActionListener(e -> stopServer());
        gbc.gridx = 3;
        gbc.gridy = 0;
        controls.add(stopButton, gbc);

        statusLabel = new JLabel("Status: Stopped");
        statusLabel.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        statusLabel.setForeground(java.awt.Color.GRAY);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 4;
        controls.add(statusLabel, gbc);

        card.add(controls, BorderLayout.NORTH);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new java.awt.Font("Consolas", java.awt.Font.PLAIN, 14));
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBorder(javax.swing.BorderFactory.createTitledBorder("Server Log"));
        card.add(scrollPane, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(UiStyle.WHITE);
        javax.swing.JButton clearButton = UiStyle.button("Clear Log", UiStyle.GREEN_BORDER);
        clearButton.addActionListener(e -> logArea.setText(""));
        javax.swing.JButton closeButton = UiStyle.button("Close", UiStyle.RED_BORDER);
        closeButton.addActionListener(e -> {
            stopServer();
            dispose();
        });
        bottom.add(clearButton);
        bottom.add(closeButton);
        card.add(bottom, BorderLayout.SOUTH);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                stopServer();
            }
        });

        pack();
        setLocationRelativeTo(null);
    }

    private void startServer() {
        if (running) {
            JOptionPane.showMessageDialog(this, "Server is already running.");
            return;
        }

        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
            if (port < 1024 || port > 65535) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid port number from 1024 to 65535.",
                    "Invalid Port", JOptionPane.ERROR_MESSAGE);
            return;
        }

        running = true;
        clientPool = Executors.newCachedThreadPool();
        serverThread = new Thread(() -> runServer(port), "Factorial-Server-Thread");
        serverThread.start();
    }

    private void runServer(int port) {
        try {
            serverSocket = new ServerSocket(port);
            setStatus(true, "Status: Running on port " + port);
            appendLog("Server started on port " + port + ". Waiting for clients...");

            while (running) {
                Socket clientSocket = serverSocket.accept();
                appendLog("Client connected: " + clientSocket.getInetAddress().getHostAddress());
                clientPool.submit(() -> handleClient(clientSocket));
            }
        } catch (SocketException ex) {
            if (running) {
                appendLog("Socket error: " + ex.getMessage());
            }
        } catch (IOException ex) {
            appendLog("Server error: " + ex.getMessage());
        } finally {
            running = false;
            closeServerSocket();
            setStatus(false, "Status: Stopped");
            appendLog("Server stopped.");
        }
    }

    private void handleClient(Socket clientSocket) {
        try (Socket socket = clientSocket;
             BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter output = new PrintWriter(socket.getOutputStream(), true)) {

            String request = input.readLine();
            appendLog("Received from client: " + request);

            String response;
            try {
                int number = Integer.parseInt(request.trim());
                int result = FactorialService.factorial(number);
                response = "RESULT:" + result;
                appendLog("Calculated " + number + "! = " + result);
            } catch (Exception ex) {
                response = "ERROR:Please send an integer from 1 to 9.";
                appendLog("Invalid request. Error message returned to client.");
            }

            output.println(response);
            appendLog("Response sent: " + response);
        } catch (IOException ex) {
            appendLog("Client handling error: " + ex.getMessage());
        }
    }

    private void stopServer() {
        if (!running && serverSocket == null) {
            setStatus(false, "Status: Stopped");
            return;
        }

        running = false;
        closeServerSocket();
        if (clientPool != null) {
            clientPool.shutdownNow();
        }
        setStatus(false, "Status: Stopped");
    }

    private void closeServerSocket() {
        if (serverSocket != null) {
            try {
                serverSocket.close();
            } catch (IOException ignored) {
                // Nothing to do here.
            }
            serverSocket = null;
        }
    }

    private void setStatus(boolean isRunning, String text) {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText(text);
            statusLabel.setForeground(isRunning ? UiStyle.STATUS : java.awt.Color.GRAY);
        });
    }

    private void appendLog(String message) {
        SwingUtilities.invokeLater(() -> {
            String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
            logArea.append("[" + time + "] " + message + System.lineSeparator());
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FactorialServerFrame().setVisible(true));
    }
}
