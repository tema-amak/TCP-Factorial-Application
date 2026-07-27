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
import java.net.Socket;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

/**
 * TCP client window. It sends an integer to the server and displays the
 * factorial result returned by the server.
 */
public class FactorialClientFrame extends JFrame {

    private JTextField hostField;
    private JTextField portField;
    private JTextField numberField;
    private JTextArea resultArea;
    private JLabel statusLabel;

    public FactorialClientFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle("TCP Factorial Client");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(700, 480));
        setLocationByPlatform(true);

        JPanel root = new JPanel(new BorderLayout(18, 18));
        root.setBackground(UiStyle.BACKGROUND);
        UiStyle.addPadding(root, 22, 22, 22, 22);
        setContentPane(root);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UiStyle.title("TCP Factorial Client"), BorderLayout.NORTH);
        header.add(UiStyle.subtitle("Sends an integer from 1 to 9 to the server and displays the calculated factorial."), BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);

        JPanel card = UiStyle.cardPanel();
        card.setLayout(new BorderLayout(12, 12));
        root.add(card, BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UiStyle.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel hostLabel = label("Server Host:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        form.add(hostLabel, gbc);

        hostField = new JTextField("localhost");
        UiStyle.styleTextField(hostField);
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1;
        form.add(hostField, gbc);

        JLabel portLabel = label("Server Port:");
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.weightx = 0;
        form.add(portLabel, gbc);

        portField = new JTextField("5000");
        UiStyle.styleTextField(portField);
        gbc.gridx = 3;
        gbc.gridy = 0;
        gbc.weightx = 0.4;
        form.add(portField, gbc);

        JLabel numberLabel = label("Integer 1 - 9:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        form.add(numberLabel, gbc);

        numberField = new JTextField();
        UiStyle.styleTextField(numberField);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 3;
        gbc.weightx = 1;
        form.add(numberField, gbc);
        gbc.gridwidth = 1;

        javax.swing.JButton calculateButton = UiStyle.button("Calculate Factorial", UiStyle.BLUE_BORDER);
        calculateButton.addActionListener(e -> calculateFactorial());
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        form.add(calculateButton, gbc);

        javax.swing.JButton clearButton = UiStyle.button("Clear", UiStyle.GREEN_BORDER);
        clearButton.addActionListener(e -> clearFields());
        gbc.gridx = 2;
        gbc.gridy = 2;
        form.add(clearButton, gbc);

        statusLabel = new JLabel("Status: Ready");
        statusLabel.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        statusLabel.setForeground(UiStyle.STATUS);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 4;
        gbc.weightx = 1;
        form.add(statusLabel, gbc);

        card.add(form, BorderLayout.NORTH);

        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new java.awt.Font("Consolas", java.awt.Font.PLAIN, 15));
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        resultArea.setText("Result will appear here after the server returns the answer.\n\nExample: input 5 → server returns 120.");
        javax.swing.JScrollPane scrollPane = new javax.swing.JScrollPane(resultArea);
        scrollPane.setBorder(javax.swing.BorderFactory.createTitledBorder("Client Result"));
        card.add(scrollPane, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(UiStyle.WHITE);
        javax.swing.JButton closeButton = UiStyle.button("Close", UiStyle.RED_BORDER);
        closeButton.addActionListener(e -> dispose());
        bottom.add(closeButton);
        card.add(bottom, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        return label;
    }

    private void calculateFactorial() {
        String host = hostField.getText().trim();
        int port;
        int number;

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

        try {
            number = Integer.parseInt(numberField.getText().trim());
            if (!FactorialService.isValidNumber(number)) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter one integer from 1 to 9.",
                    "Invalid Number", JOptionPane.ERROR_MESSAGE);
            return;
        }

        statusLabel.setText("Status: Connecting to server...");
        resultArea.setText("Sending request to server...\n");

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return sendRequest(host, port, number);
            }

            @Override
            protected void done() {
                try {
                    String response = get();
                    displayResponse(number, response);
                    statusLabel.setText("Status: Response received");
                } catch (Exception ex) {
                    resultArea.setText("Connection failed.\n\nMake sure the server is running first.\nError: " + ex.getMessage());
                    statusLabel.setText("Status: Connection failed");
                }
            }
        }.execute();
    }

    private String sendRequest(String host, int port, int number) throws IOException {
        try (Socket socket = new Socket(host, port);
             BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter output = new PrintWriter(socket.getOutputStream(), true)) {

            socket.setSoTimeout(5000);
            output.println(number);
            String response = input.readLine();
            if (response == null) {
                throw new IOException("No response received from server.");
            }
            return response;
        }
    }

    private void displayResponse(int number, String response) {
        if (response.startsWith("RESULT:")) {
            String result = response.substring("RESULT:".length());
            resultArea.setText("TCP factorial calculation completed.\n\n"
                    + "Number sent to server: " + number + "\n"
                    + "Server response: " + number + "! = " + result + "\n\n"
                    + "The result was calculated on the server side and returned to the client through TCP.");
        } else if (response.startsWith("ERROR:")) {
            resultArea.setText("Server returned an error:\n" + response.substring("ERROR:".length()));
        } else {
            resultArea.setText("Unexpected response from server:\n" + response);
        }
    }

    private void clearFields() {
        numberField.setText("");
        resultArea.setText("Result will appear here after the server returns the answer.");
        statusLabel.setText("Status: Ready");
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> new FactorialClientFrame().setVisible(true));
    }
}
