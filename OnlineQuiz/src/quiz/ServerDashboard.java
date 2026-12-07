
package quiz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ServerDashboard extends JFrame {

    private static volatile ServerDashboard instance;

    private JLabel databaseStatus;
    private JLabel serverStatus;
    private JLabel portStatus;
    private JLabel uptimeStatus;
    private JLabel headerServerStatus;
    private JLabel indicator;

    private JButton startButton;
    private JButton stopButton;
    private JButton testButton;
    private JButton manageQuestionsButton;
    private JButton leaderboardButton;

    private JTextArea activityLog;

    private javax.swing.Timer refreshTimer;

    // =====================================================
    // COLORS
    // =====================================================

    private final Color BACKGROUND =
            new Color(15, 23, 42);

    private final Color PANEL =
            new Color(30, 41, 59);

    private final Color PANEL_LIGHT =
            new Color(37, 50, 73);

    private final Color GREEN =
            new Color(34, 197, 94);

    private final Color RED =
            new Color(239, 68, 68);

    private final Color BLUE =
            new Color(8, 145, 178);

    private final Color PURPLE =
            new Color(139, 92, 246);

    private final Color ORANGE =
            new Color(249, 115, 22);

    private final Color TEXT =
            new Color(226, 232, 240);

    private final Color MUTED =
            new Color(148, 163, 184);


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public ServerDashboard() {

        instance = this;

        setTitle("IQNOVA | Server Dashboard");
        IQNOVABranding.applyWindowIcon(this);

        setSize(1150, 760);

        setMinimumSize(new Dimension(900, 650));

        setDefaultCloseOperation(
                JFrame.DO_NOTHING_ON_CLOSE);

        setLocationRelativeTo(null);

        getContentPane().setBackground(BACKGROUND);

        createDashboard();

        addWindowListener(
                new java.awt.event.WindowAdapter() {

            @Override
            public void windowClosing(
                    java.awt.event.WindowEvent e) {

                closeDashboard();
            }
        });

        refreshTimer = new javax.swing.Timer(
                1000, e -> updateDashboard());

        refreshTimer.start();

        log("Dashboard initialized.");

        updateDashboard();
    }


    // =====================================================
    // CREATE DASHBOARD
    // =====================================================

    private void createDashboard() {

        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(
                new BorderLayout(20, 20));

        mainPanel.setBackground(BACKGROUND);

        mainPanel.setBorder(
                new EmptyBorder(25, 30, 25, 30));


        // HEADER

        mainPanel.add(
                createHeader(),
                BorderLayout.NORTH);


        // CENTER CONTENT

        JPanel center = new JPanel(
                new BorderLayout(0, 20));

        center.setBackground(BACKGROUND);


        // STATUS CARDS

        center.add(
                createStatusCards(),
                BorderLayout.NORTH);


        // TWO-COLUMN LOWER SECTION

        JPanel lower = new JPanel(
                new GridLayout(1, 2, 20, 0));

        lower.setBackground(BACKGROUND);

        lower.add(createServerControls());

        lower.add(createActivityLog());

        center.add(
                lower,
                BorderLayout.CENTER);


        mainPanel.add(
                center,
                BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);
    }


    // =====================================================
    // HEADER
    // =====================================================

    private JPanel createHeader() {

        JPanel header = new JPanel(
                new BorderLayout());

        header.setBackground(BACKGROUND);

        header.setBorder(
                new EmptyBorder(0, 0, 5, 0));


        // TITLE

        JPanel titlePanel = new JPanel();

        titlePanel.setLayout(
                new BoxLayout(
                        titlePanel,
                        BoxLayout.Y_AXIS));

        titlePanel.setBackground(BACKGROUND);


        JLabel title = new JLabel(
                "IQNOVA SERVER");

        title.setFont(
                new Font("Inter", Font.BOLD, 28));

        title.setForeground(TEXT);


        JLabel subtitle = new JLabel(
                "Server Management Dashboard");

        subtitle.setFont(
                new Font("Inter", Font.PLAIN, 13));

        subtitle.setForeground(MUTED);


        titlePanel.add(title);

        titlePanel.add(Box.createVerticalStrut(7));

        titlePanel.add(subtitle);


        // SERVER INDICATOR

        JPanel statusPanel = new JPanel(
                new FlowLayout(
                        FlowLayout.RIGHT, 10, 8));

        statusPanel.setBackground(PANEL);

        statusPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(51, 65, 85)),
                        new EmptyBorder(5, 12, 5, 12)));


        indicator = new JLabel("●");

        indicator.setFont(
                new Font("Inter", Font.BOLD, 14));

        indicator.setForeground(MUTED);


        headerServerStatus = new JLabel(
                "SERVER OFFLINE");

        headerServerStatus.setFont(
                new Font("Inter", Font.BOLD, 11));

        headerServerStatus.setForeground(MUTED);


        statusPanel.add(indicator);

        statusPanel.add(headerServerStatus);


        header.add(
                titlePanel,
                BorderLayout.WEST);

        header.add(
                statusPanel,
                BorderLayout.EAST);


        return header;
    }


    // =====================================================
    // STATUS CARDS
    // =====================================================

    private JPanel createStatusCards() {

        JPanel cards = new JPanel(
                new GridLayout(2, 2, 15, 15));

        cards.setBackground(BACKGROUND);


        databaseStatus = createStatusLabel(
                "CHECKING...");

        serverStatus = createStatusLabel(
                "STOPPED");

        portStatus = createStatusLabel(
                "RMI: 1099 | WEB: 8080",
                18);

        uptimeStatus = createStatusLabel(
                "00:00:00");


        cards.add(createStatusCard(
                "DATABASE STATUS",
                databaseStatus,
                "MySQL database connection"));

        cards.add(createStatusCard(
                "RMI SERVER STATUS",
                serverStatus,
                "Quiz service availability"));

        cards.add(createStatusCard(
                "SERVER PORTS",
                portStatus,
                "RMI: 1099     HTTP: 8080"));

        cards.add(createStatusCard(
                "SERVER UPTIME",
                uptimeStatus,
                "Current running duration"));


        return cards;
    }


    // =====================================================
    // STATUS LABEL
    // =====================================================

    private JLabel createStatusLabel(String value) {

        return createStatusLabel(value, 25);
    }

    private JLabel createStatusLabel(
            String value, int fontSize) {

        JLabel label = new JLabel(value);

        label.setFont(
                new Font("Inter", Font.BOLD, fontSize));

        label.setForeground(Color.WHITE);

        return label;
    }


    // =====================================================
    // STATUS CARD
    // =====================================================

    private JPanel createStatusCard(
            String title,
            JLabel value,
            String description) {

        JPanel card = new JPanel(
                new BorderLayout(0, 10));

        card.setBackground(PANEL);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(51, 65, 85)),
                        new EmptyBorder(18, 20, 18, 20)));


        JLabel heading = new JLabel(title);

        heading.setFont(
                new Font("Inter", Font.BOLD, 11));

        heading.setForeground(MUTED);


        JLabel desc = new JLabel(description);

        desc.setFont(
                new Font("Inter", Font.PLAIN, 11));

        desc.setForeground(MUTED);


        card.add(
                heading,
                BorderLayout.NORTH);

        card.add(
                value,
                BorderLayout.CENTER);

        card.add(
                desc,
                BorderLayout.SOUTH);


        return card;
    }


    // =====================================================
    // SERVER CONTROLS
    // =====================================================

    private JPanel createServerControls() {

        JPanel panel = createContentPanel(
                "SERVER CONTROLS",
                "Manage your quiz server and database");


        JPanel buttonPanel = new JPanel(
                new GridLayout(5, 1, 0, 12));

        buttonPanel.setBackground(PANEL);


        startButton = createButton(
                "START SERVER",
                GREEN);

        stopButton = createButton(
                "STOP SERVER",
                RED);

        testButton = createButton(
                "TEST DATABASE",
                BLUE);

        manageQuestionsButton = createButton(
                "MANAGE QUESTIONS",
                PURPLE);

        leaderboardButton = createButton(
                "VIEW LEADERBOARD",
                ORANGE);


        // BUTTON ACTIONS

        startButton.addActionListener(
                e -> startServer());

        stopButton.addActionListener(
                e -> stopServer());

        testButton.addActionListener(
                e -> testDatabase());

        manageQuestionsButton.addActionListener(
                e -> openQuestionManagement());

        leaderboardButton.addActionListener(
                e -> openLeaderboard());


        buttonPanel.add(startButton);

        buttonPanel.add(stopButton);

        buttonPanel.add(testButton);

        buttonPanel.add(manageQuestionsButton);

        buttonPanel.add(leaderboardButton);


        panel.add(
                buttonPanel,
                BorderLayout.CENTER);


        return panel;
    }


    // =====================================================
    // ACTIVITY LOG
    // =====================================================

    private JPanel createActivityLog() {

        JPanel panel = createContentPanel(
                "SERVER ACTIVITY LOG",
                "Monitor recent server activities");


        activityLog = new JTextArea();

        activityLog.setEditable(false);

        activityLog.setBackground(
                new Color(15, 23, 42));

        activityLog.setForeground(
                new Color(187, 247, 208));

        activityLog.setFont(
                new Font("Monospaced", Font.PLAIN, 12));

        activityLog.setLineWrap(true);

        activityLog.setWrapStyleWord(true);

        activityLog.setBorder(
                new EmptyBorder(12, 12, 12, 12));


        JScrollPane scroll = new JScrollPane(
                activityLog);

        scroll.setBorder(
                BorderFactory.createLineBorder(
                        new Color(51, 65, 85)));

        scroll.getViewport().setBackground(
                new Color(15, 23, 42));


        panel.add(
                scroll,
                BorderLayout.CENTER);


        return panel;
    }


    // =====================================================
    // CONTENT PANEL
    // =====================================================

    private JPanel createContentPanel(
            String title,
            String subtitle) {

        JPanel panel = new JPanel(
                new BorderLayout(0, 18));

        panel.setBackground(PANEL);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(51, 65, 85)),
                        new EmptyBorder(20, 20, 20, 20)));


        JPanel heading = new JPanel();

        heading.setLayout(
                new BoxLayout(
                        heading,
                        BoxLayout.Y_AXIS));

        heading.setBackground(PANEL);


        JLabel titleLabel = new JLabel(title);

        titleLabel.setForeground(TEXT);

        titleLabel.setFont(
                new Font("Inter", Font.BOLD, 15));


        JLabel subtitleLabel = new JLabel(subtitle);

        subtitleLabel.setForeground(MUTED);

        subtitleLabel.setFont(
                new Font("Inter", Font.PLAIN, 11));


        heading.add(titleLabel);

        heading.add(Box.createVerticalStrut(5));

        heading.add(subtitleLabel);


        panel.add(
                heading,
                BorderLayout.NORTH);


        return panel;
    }


    // =====================================================
    // CREATE BUTTON
    // =====================================================

    private JButton createButton(
            String text, Color color) {

        JButton button = new JButton(text);

        button.setBackground(color);

        button.setForeground(Color.WHITE);

        button.setFont(
                new Font("Inter", Font.BOLD, 12));

        button.setFocusPainted(false);

        button.setBorderPainted(false);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));

        button.setPreferredSize(
                new Dimension(180, 48));


        button.addMouseListener(
                new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(
                    java.awt.event.MouseEvent e) {

                button.setBackground(
                        color.brighter());
            }

            @Override
            public void mouseExited(
                    java.awt.event.MouseEvent e) {

                button.setBackground(color);
            }
        });


        return button;
    }


    // =====================================================
    // OPEN QUESTION MANAGEMENT
    // =====================================================

    private void openQuestionManagement() {

        if (!Server.isRunning()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please start the server first.",
                    "Server Not Running",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        try {

            Server.getQuizService();

            QuestionManagementFrame frame =
                    new QuestionManagementFrame();

            frame.setLocationRelativeTo(this);

            frame.setVisible(true);

            log("Question Management opened.");

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to open Question Management.\n"
                            + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }


    // =====================================================
    // OPEN LEADERBOARD
    // =====================================================

    private void openLeaderboard() {

        if (!Server.isRunning()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please start the server first.",
                    "Server Not Running",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        try {

            Server.getQuizService();

            LeaderboardManagementFrame frame =
                    new LeaderboardManagementFrame();

            frame.setLocationRelativeTo(this);

            frame.setVisible(true);

            log("Leaderboard opened.");

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to open Leaderboard.\n"
                            + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }


    // =====================================================
    // START SERVER
    // =====================================================

    private void startServer() {

        startButton.setEnabled(false);

        log("Starting server...");

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground()
                    throws Exception {

                Server.startServer();

                return Server.isRunning();
            }

            @Override
            protected void done() {

                try {

                    if (get()) {

                        log("Database connection successful.");

                        log("RMI Registry started.");

                        log("QuizService registered.");

                        log("HTTP Web Server started.");

                        log("Server started successfully.");

                        databaseStatus.setText("CONNECTED");

                        databaseStatus.setForeground(GREEN);

                        JOptionPane.showMessageDialog(
                                ServerDashboard.this,
                                "Server started successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE);

                    } else {

                        log("ERROR: Server failed to start.");

                        databaseStatus.setText("DISCONNECTED");

                        databaseStatus.setForeground(RED);

                        JOptionPane.showMessageDialog(
                                ServerDashboard.this,
                                "Server failed to start. Check the server logs.",
                                "Server Error",
                                JOptionPane.ERROR_MESSAGE);
                    }

                } catch (Exception ex) {

                    log("ERROR: " + ex.getMessage());

                    databaseStatus.setText("DISCONNECTED");

                    databaseStatus.setForeground(RED);

                    JOptionPane.showMessageDialog(
                            ServerDashboard.this,
                            ex.getCause() == null
                                    ? ex.getMessage()
                                    : ex.getCause().getMessage(),
                            "Server Error",
                            JOptionPane.ERROR_MESSAGE);

                } finally {

                    startButton.setEnabled(true);

                    updateDashboard();
                }
            }

        }.execute();
    }


    // =====================================================
    // STOP SERVER
    // =====================================================

    private void stopServer() {

        if (!Server.isRunning()) {

            log("Server is already stopped.");

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to stop the server?",
                "Stop Server",
                JOptionPane.YES_NO_OPTION);

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        Server.stopServer();

        log("RMI service stopped.");

        log("Server stopped.");

        updateDashboard();
    }


    // =====================================================
    // TEST DATABASE
    // =====================================================

    private void testDatabase() {

        testButton.setEnabled(false);

        log("Testing database connection...");

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground()
                    throws Exception {

                java.sql.Connection connection =
                        DatabaseConnection.getConnection();

                if (connection == null) {
                    return false;
                }

                connection.close();

                return true;
            }

            @Override
            protected void done() {

                try {

                    if (get()) {

                        log("Database connection successful.");

                        databaseStatus.setText("CONNECTED");

                        databaseStatus.setForeground(GREEN);

                        JOptionPane.showMessageDialog(
                                ServerDashboard.this,
                                "MySQL Connected Successfully!");

                    } else {

                        log("Database connection failed.");

                        databaseStatus.setText("DISCONNECTED");

                        databaseStatus.setForeground(RED);

                        JOptionPane.showMessageDialog(
                                ServerDashboard.this,
                                "Cannot connect to MySQL.",
                                "Database Error",
                                JOptionPane.ERROR_MESSAGE);
                    }

                } catch (Exception ex) {

                    log("Database error: " + ex.getMessage());

                } finally {

                    testButton.setEnabled(true);

                    updateDashboard();
                }
            }

        }.execute();
    }


    // =====================================================
    // UPDATE STATUS
    // =====================================================

    private void updateDashboard() {

        boolean running = Server.isRunning();

        if (running) {

            serverStatus.setText("RUNNING");

            serverStatus.setForeground(GREEN);
            
            indicator.setForeground(GREEN);

            headerServerStatus.setText("SERVER ONLINE");

            headerServerStatus.setForeground(GREEN);

            uptimeStatus.setText(
                    formatTime(Server.getUptime()));

        } else {

            serverStatus.setText("STOPPED");

            serverStatus.setForeground(RED);

            indicator.setForeground(MUTED);
            
            headerServerStatus.setText("SERVER OFFLINE");

            headerServerStatus.setForeground(MUTED);

            uptimeStatus.setText("00:00:00");
        }

        startButton.setEnabled(!running);

        stopButton.setEnabled(running);

        manageQuestionsButton.setEnabled(running);

        leaderboardButton.setEnabled(running);

        portStatus.setText(
                "RMI: 1099 | WEB: 8080");
    }


    // =====================================================
    // FORMAT TIME
    // =====================================================

    private String formatTime(long milliseconds) {

        long seconds = milliseconds / 1000;

        long hours = seconds / 3600;

        long minutes = (seconds % 3600) / 60;

        long remainingSeconds = seconds % 60;

        return String.format(
                "%02d:%02d:%02d",
                hours,
                minutes,
                remainingSeconds);
    }


    // =====================================================
    // PUBLIC ACTIVITY LOG
    // =====================================================

    public static void logActivity(String message) {

        ServerDashboard dashboard = instance;

        if (dashboard == null) {
            return;
        }

        SwingUtilities.invokeLater(() -> {

            dashboard.log(message);

        });
    }


    // =====================================================
    // ADD ACTIVITY LOG
    // =====================================================

    private void log(String message) {

        String time = new SimpleDateFormat(
                "HH:mm:ss").format(new Date());

        activityLog.append(
                "[" + time + "] " + message + "\n");

        activityLog.setCaretPosition(
                activityLog.getDocument().getLength());
    }


    // =====================================================
    // CLOSE DASHBOARD
    // =====================================================

    private void closeDashboard() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Close dashboard and stop the server?",
                "Exit",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {

            if (refreshTimer != null) {

                refreshTimer.stop();
            }

            Server.stopServer();

            dispose();

            System.exit(0);
        }
    }

}
