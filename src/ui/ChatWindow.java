package ui;

import model.Message;
import model.User;
import networking.Client;
import database.MessageDAO;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Date;

public class ChatWindow extends JFrame {
    private JTextPane chatPane;
    private JTextField inputField;
    private JButton sendButton, sendFileButton;
    private User loggedInUser;
    private Client client;
    private int chatPartnerId;
    private MessageDAO messageDAO = new MessageDAO();
    private Point initialClick;

    public ChatWindow(User user, Client client, int chatPartnerId) {
        this.loggedInUser = user;
        this.client = client;
        this.chatPartnerId = chatPartnerId;

        // Undecorated window and rounded corners
        setUndecorated(true);
        setSize(300, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        // Rounded window corners
        setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));

        // Set custom icon
        setIconImage(new ImageIcon("user_icon.png").getImage());

        // Custom dark green title bar
        JPanel titleBar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(0, 102, 34));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 32, 32);
            }
        };
        titleBar.setPreferredSize(new Dimension(getWidth(), 40));
        titleBar.setOpaque(false);

        // Icon and title
        JLabel iconLabel = new JLabel();
        iconLabel.setIcon(new ImageIcon(new ImageIcon("user_icon.png")
                .getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH)));
        iconLabel.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));

        JLabel titleLabel = new JLabel("Chat with user " + chatPartnerId);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0,10,0,0));

        // Close button
        JButton closeBtn = new JButton("✕");
        closeBtn.setFont(new Font("Arial", Font.BOLD, 16));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setBackground(new Color(0,102,34));
        closeBtn.setFocusPainted(false);
        closeBtn.setBorder(null);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> dispose());

        titleBar.add(iconLabel, BorderLayout.WEST);
        titleBar.add(titleLabel, BorderLayout.CENTER);
        titleBar.add(closeBtn, BorderLayout.EAST);

        // Allow window drag with custom bar
        titleBar.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { initialClick = e.getPoint(); }
        });
        titleBar.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                int thisX = getLocation().x, thisY = getLocation().y;
                int xMoved = e.getX() - initialClick.x, yMoved = e.getY() - initialClick.y;
                setLocation(thisX + xMoved, thisY + yMoved);
            }
        });

        add(titleBar, BorderLayout.NORTH);

        // Chat area
        chatPane = new JTextPane();
        chatPane.setEditable(false);
        chatPane.setFont(new Font("Times New Roman", Font.PLAIN, 14));
        add(new JScrollPane(chatPane), BorderLayout.CENTER);

        // Bottom bar
        JPanel bottomPanel = new JPanel(new BorderLayout());
        inputField = new JTextField();
        sendButton = new JButton("Send");
        sendFileButton = new JButton("Send File");
        bottomPanel.add(sendFileButton, BorderLayout.WEST);
        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        sendButton.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());
        sendFileButton.addActionListener(e -> sendFile());

        loadChatHistory();
        new Thread(this::listenForMessages).start();
    }

    private void appendMessage(String message, boolean isSender) {
        StyledDocument doc = chatPane.getStyledDocument();
        SimpleAttributeSet attrs = new SimpleAttributeSet();
        StyleConstants.setFontSize(attrs, 14);
        StyleConstants.setLeftIndent(attrs, 10);
        StyleConstants.setRightIndent(attrs, 10);
        StyleConstants.setForeground(attrs, Color.BLACK);
        StyleConstants.setAlignment(attrs, isSender ? StyleConstants.ALIGN_RIGHT : StyleConstants.ALIGN_LEFT);
        try {
            int length = doc.getLength();
            doc.insertString(length, message + "\n", attrs);
            doc.setParagraphAttributes(length, message.length(), attrs, false);
        } catch (BadLocationException ex) {
            ex.printStackTrace();
        }
    }

    private void loadChatHistory() {
        var messages = messageDAO.getMessagesBetweenUsers(loggedInUser.getId(), chatPartnerId);
        chatPane.setText("");
        for (Message m : messages) {
            if (m.isFile()) {
                String fileMessage = (m.getSenderId() == loggedInUser.getId() ? "Me sent file: " : "Friend sent file: ") + m.getFileName();
                appendMessage(fileMessage, m.getSenderId() == loggedInUser.getId());
            } else {
                if (m.getSenderId() == loggedInUser.getId())
                    appendMessage("" + m.getContent(), true);
                else
                    appendMessage("" + m.getContent(), false);
            }
        }
    }

    private void sendMessage() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) return;

        Message msg = new Message();
        msg.setSenderId(loggedInUser.getId());
        msg.setReceiverId(chatPartnerId);
        msg.setContent(text);
        msg.setTimestamp(new Date());
        msg.setFile(false);

        try {
            client.sendMessage(msg);
            messageDAO.saveMessage(msg);
            appendMessage("" + text, true);
            inputField.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to send message.");
            e.printStackTrace();
        }
    }

    private void sendFile() {
        JFileChooser fileChooser = new JFileChooser();
        int option = fileChooser.showOpenDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                byte[] fileBytes = Files.readAllBytes(file.toPath());
                Message fileMsg = new Message();
                fileMsg.setSenderId(loggedInUser.getId());
                fileMsg.setReceiverId(chatPartnerId);
                fileMsg.setFile(true);
                fileMsg.setFileName(file.getName());
                fileMsg.setFileData(fileBytes);
                fileMsg.setTimestamp(new Date());
                client.sendMessage(fileMsg);
                messageDAO.saveMessage(fileMsg);
                appendMessage("Me sent file: " + file.getName(), true);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "File sending failed.");
                ex.printStackTrace();
            }
        }
    }

    private void listenForMessages() {
        try {
            while (true) {
                Object obj = client.receiveMessage();
                if (obj instanceof Message) {
                    Message msg = (Message) obj;
                    if (msg.getSenderId() == chatPartnerId && msg.getReceiverId() == loggedInUser.getId()) {
                        if (msg.isFile()) {
                            SwingUtilities.invokeLater(() -> {
                                int answer = JOptionPane.showConfirmDialog(this,
                                        "Receive file '" + msg.getFileName() + "' from friend. Save?",
                                        "File Transfer",
                                        JOptionPane.YES_NO_OPTION);
                                if (answer == JOptionPane.YES_OPTION) {
                                    JFileChooser fc = new JFileChooser();
                                    fc.setSelectedFile(new File(msg.getFileName()));
                                    int fcOption = fc.showSaveDialog(this);
                                    if (fcOption == JFileChooser.APPROVE_OPTION) {
                                        try {
                                            Files.write(fc.getSelectedFile().toPath(), msg.getFileData());
                                            appendMessage("Friend sent file saved as " + fc.getSelectedFile().getName(), false);
                                        } catch (IOException ex) {
                                            JOptionPane.showMessageDialog(this, "Failed to save file.");
                                        }
                                    }
                                } else {
                                    appendMessage("Friend sent file " + msg.getFileName() + " but declined to save", false);
                                }
                            });
                        } else {
                            SwingUtilities.invokeLater(() -> appendMessage("" + msg.getContent(), false));
                        }
                        messageDAO.saveMessage(msg);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
