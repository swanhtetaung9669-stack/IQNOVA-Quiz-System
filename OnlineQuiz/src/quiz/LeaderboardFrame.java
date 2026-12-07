
package quiz;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class LeaderboardFrame extends JFrame {

    private QuizService service;

    private List<Player> allPlayers = new ArrayList<>();

    private DefaultTableModel model;
    private JComboBox<String> categoryFilter;
    private JLabel emptyLabel;

    // COLORS
    private final Color BACKGROUND = new Color(15, 23, 42);
    private final Color CARD = new Color(30, 41, 59);
    private final Color PURPLE = new Color(99, 102, 241);
    private final Color PURPLE_LIGHT = new Color(129, 140, 248);
    private final Color TEXT = new Color(248, 250, 252);
    private final Color SECONDARY_TEXT = new Color(148, 163, 184);
    private final Color BORDER = new Color(55, 65, 81);

    public LeaderboardFrame() {

        setTitle("IQNOVA | Leaderboard");
        IQNOVABranding.applyWindowIcon(this);
        setSize(1000, 750);
        setResizable(true);
        setMinimumSize(new Dimension(900, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // =====================================================
        // MAIN PANEL
        // =====================================================

        JPanel mainPanel = new JPanel(new BorderLayout());

        mainPanel.setBackground(BACKGROUND);

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 35, 25, 35)
        );

        // =====================================================
        // HEADER
        // =====================================================

        JPanel headerPanel = new JPanel();

        headerPanel.setLayout(
                new BoxLayout(headerPanel, BoxLayout.Y_AXIS)
        );

        headerPanel.setOpaque(false);

        JLabel smallTitle = new JLabel("IQNOVA");

        smallTitle.setFont(new Font("Inter", Font.BOLD, 13));
        smallTitle.setForeground(SECONDARY_TEXT);
        smallTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("LEADERBOARD");

        title.setFont(new Font("Inter", Font.BOLD, 30));
        title.setForeground(TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "See how you performed against other players"
        );

        subtitle.setFont(new Font("Inter", Font.PLAIN, 14));
        subtitle.setForeground(SECONDARY_TEXT);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(smallTitle);
        headerPanel.add(Box.createVerticalStrut(6));
        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(6));
        headerPanel.add(subtitle);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // =====================================================
        // TABLE MODEL
        // =====================================================

        model = new DefaultTableModel(
                new String[]{
                        "RANK",
                        "PLAYER NAME",
                        "CATEGORY",
                        "SCORE",
                        "FINISH TIME"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // =====================================================
        // TABLE
        // =====================================================

        JTable table = new JTable(model);

        table.setFont(new Font("Inter", Font.PLAIN, 14));
        table.setForeground(TEXT);
        table.setBackground(CARD);
        table.setRowHeight(45);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(67, 56, 120));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);

        // =====================================================
        // TABLE HEADER
        // =====================================================

        table.getTableHeader().setFont(
                new Font("Inter", Font.BOLD, 13)
        );

        table.getTableHeader().setForeground(TEXT);
        table.getTableHeader().setBackground(PURPLE);

        table.getTableHeader().setPreferredSize(
                new Dimension(0, 42)
        );

        table.getTableHeader().setReorderingAllowed(false);

        // =====================================================
        // COLUMN WIDTHS
        // =====================================================

        table.getColumnModel().getColumn(0).setPreferredWidth(65);
        table.getColumnModel().getColumn(1).setPreferredWidth(210);
        table.getColumnModel().getColumn(2).setPreferredWidth(210);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(170);

        // =====================================================
        // CENTER RENDERER
        // =====================================================

        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        centerRenderer.setForeground(TEXT);
        centerRenderer.setBackground(CARD);

        for (int i = 0; i < 5; i++) {

            table.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(centerRenderer);
        }

        // =====================================================
        // PLAYER NAME RENDERER
        // =====================================================

        DefaultTableCellRenderer nameRenderer =
                new DefaultTableCellRenderer();

        nameRenderer.setHorizontalAlignment(
                SwingConstants.LEFT
        );

        nameRenderer.setForeground(TEXT);
        nameRenderer.setBackground(CARD);

        table.getColumnModel()
                .getColumn(1)
                .setCellRenderer(nameRenderer);

     // =====================================================
     // SCROLL PANE
     // =====================================================

     JScrollPane scrollPane = new JScrollPane(table);

     scrollPane.setBackground(CARD);
     scrollPane.getViewport().setBackground(CARD);

     scrollPane.setBorder(
             BorderFactory.createLineBorder(BORDER, 1)
     );


        // =====================================================
        // CATEGORY FILTER
        // =====================================================

        JPanel filterPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 12, 12)
        );

        filterPanel.setBackground(CARD);

        JLabel filterLabel = new JLabel("FILTER CATEGORY:");

        filterLabel.setFont(
                new Font("Inter", Font.BOLD, 13)
        );

        filterLabel.setForeground(TEXT);

        categoryFilter = new JComboBox<>();

        categoryFilter.setPreferredSize(
                new Dimension(220, 35)
        );

        categoryFilter.setFont(
                new Font("Inter", Font.PLAIN, 13)
        );

        categoryFilter.setBackground(new Color(51, 65, 85));
        categoryFilter.setForeground(TEXT);

        filterPanel.add(filterLabel);
        filterPanel.add(categoryFilter);

        // =====================================================
        // TABLE CARD
        // =====================================================

        JPanel tableCard = new JPanel(new BorderLayout());

        tableCard.setBackground(CARD);

        tableCard.setBorder(
                BorderFactory.createLineBorder(BORDER, 1)
        );

        tableCard.add(filterPanel, BorderLayout.NORTH);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        // EMPTY MESSAGE
        emptyLabel = new JLabel(
                "No players found in this category.",
                SwingConstants.CENTER
        );

        emptyLabel.setFont(
                new Font("Inter", Font.PLAIN, 14)
        );

        emptyLabel.setForeground(SECONDARY_TEXT);
        emptyLabel.setBorder(
                BorderFactory.createEmptyBorder(10, 5, 10, 5)
        );

        emptyLabel.setVisible(false);

        tableCard.add(emptyLabel, BorderLayout.SOUTH);

        // =====================================================
        // LOAD LEADERBOARD
        // =====================================================

        service = OnlineQuiz.service;

        try {

            if (service == null) {
                throw new Exception("Quiz service is not connected.");
            }

            // Get all leaderboard results
            allPlayers = service.getLeaderboard();

            // Load category options
            categoryFilter.addItem("All Categories");

            List<String> categories = service.getCategories();

            for (String category : categories) {

                if (category != null &&
                        !category.trim().isEmpty()) {

                    categoryFilter.addItem(category);
                }
            }

            // Add Random Challenge if it exists in saved results
            boolean hasRandomChallenge = false;

            for (Player p : allPlayers) {

                if ("ALL".equalsIgnoreCase(p.getCategory())) {
                    hasRandomChallenge = true;
                    break;
                }
            }

            if (hasRandomChallenge) {
                categoryFilter.addItem("Random Challenge");
            }

            // Display all categories initially
            displayLeaderboard("All Categories");

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Cannot load leaderboard.\nPlease check the server connection.",
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }

        // =====================================================
        // FILTER ACTION
        // =====================================================

        categoryFilter.addActionListener(e -> {

            String selectedCategory =
                    (String) categoryFilter.getSelectedItem();

            if (selectedCategory != null) {
                displayLeaderboard(selectedCategory);
            }
        });

        // =====================================================
        // CENTER AREA
        // =====================================================

        JPanel centerPanel = new JPanel(new BorderLayout());

        centerPanel.setOpaque(false);

        centerPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 0, 10, 0)
        );

        centerPanel.add(tableCard, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // =====================================================
        // BOTTOM PANEL
        // =====================================================

        JPanel bottomPanel = new JPanel();

        bottomPanel.setOpaque(false);

        JButton closeButton = new JButton("Back to Home");

        closeButton.setPreferredSize(
                new Dimension(170, 45)
        );

        closeButton.setFont(
                new Font("Inter", Font.BOLD, 15)
        );

        closeButton.setForeground(TEXT);
        closeButton.setBackground(PURPLE);
        closeButton.setFocusPainted(false);
        closeButton.setBorderPainted(false);

        closeButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        // HOVER EFFECT
        closeButton.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseEntered(
                            java.awt.event.MouseEvent e) {

                        closeButton.setBackground(PURPLE_LIGHT);
                    }

                    @Override
                    public void mouseExited(
                            java.awt.event.MouseEvent e) {

                        closeButton.setBackground(PURPLE);
                    }
                }
        );

        bottomPanel.add(closeButton);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        // =====================================================
        // BUTTON ACTION
        // =====================================================

        closeButton.addActionListener(e -> {

            dispose();

            new OnlineQuiz();
        });

        // =====================================================
        // DISPLAY FRAME
        // =====================================================

        add(mainPanel);

        setVisible(true);
    }

    // =====================================================
    // DISPLAY FILTERED LEADERBOARD
    // =====================================================


private void displayLeaderboard(String selectedCategory) {

    model.setRowCount(0);

    int rank = 1;
    int limit = 30;

    for (Player p : allPlayers) {

        String playerCategory = p.getCategory();

        // Convert ALL to Random Challenge
        String displayCategory = playerCategory;

        if ("ALL".equalsIgnoreCase(playerCategory)) {
            displayCategory = "Random Challenge";
        }

        // CATEGORY FILTER
        if (!"All Categories".equals(selectedCategory)) {

            if (displayCategory == null ||
                    !displayCategory.equalsIgnoreCase(selectedCategory)) {
                continue;
            }
        }

        // STOP AFTER TOP 30
        if (rank > limit) {
            break;
        }

        // FINISH TIME
        String finishTime;

        if (p.getTotalTimeMs() < 0) {
            finishTime = "N/A";
        } else {
            finishTime = String.format(
                    "%.2f seconds",
                    p.getTotalTimeMs() / 1000.0
            );
        }

        // ADD ROW
        model.addRow(new Object[]{
                rank,
                p.getName(),
                displayCategory,
                p.getScore() + " / " + p.getTotalQuestions(),
                finishTime
        });

        rank++;
    }

    // EMPTY MESSAGE
    emptyLabel.setVisible(model.getRowCount() == 0);
}


//=========================================================
//WEB LEADERBOARD PAGE
//=========================================================


public static String getHtml() {

    return """

<!DOCTYPE html>
<html lang="en">

<head>

<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>IQNOVA | Leaderboard</title>

<style>

* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

body {
    min-height: 100vh;
    padding: 30px 16px;
    font-family: Inter, Arial, sans-serif;
    color: #f8fafc;
    background:
        radial-gradient(circle at 15% 10%, #312e81 0%, transparent 35%),
        radial-gradient(circle at 90% 80%, #1e3a8a 0%, transparent 35%),
        #0b1120;
    overflow-x: hidden;
}

/* BACKGROUND GLOW */

.background-glow {
    position: fixed;
    width: 280px;
    height: 280px;
    border-radius: 50%;
    filter: blur(100px);
    opacity: 0.25;
    pointer-events: none;
    z-index: -1;
}

.glow-one {
    background: #8b5cf6;
    top: -100px;
    left: -100px;
    animation: floatGlow 8s ease-in-out infinite alternate;
}

.glow-two {
    background: #2563eb;
    bottom: -100px;
    right: -100px;
    animation: floatGlow 9s ease-in-out infinite alternate-reverse;
}

@keyframes floatGlow {
    from {
        transform: translate(0, 0);
    }
    to {
        transform: translate(70px, 50px);
    }
}

/* MAIN CONTAINER */

.container {
    max-width: 1050px;
    margin: auto;
}

/* HEADER */

.header {
    text-align: center;
    margin-bottom: 30px;
    animation: fadeDown 0.7s ease both;
}

.small-title {
    color: #a5b4fc;
    font-size: 12px;
    font-weight: bold;
    letter-spacing: 4px;
}

h1 {
    margin: 12px 0;
    font-size: clamp(28px, 5vw, 40px);
    font-weight: 900;
    letter-spacing: 2px;
    background: linear-gradient(
        90deg,
        #a78bfa,
        #60a5fa,
        #c084fc
    );
    -webkit-background-clip: text;
    background-clip: text;
    color: transparent;
}

.subtitle {
    color: #94a3b8;
    font-size: 14px;
    line-height: 1.6;
}

/* LEADERBOARD CARD */

.card {
    background: rgba(30, 41, 59, 0.88);
    border: 1px solid rgba(148, 163, 184, 0.18);
    border-radius: 20px;
    overflow: hidden;
    box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
    position: relative;
    animation: cardEnter 0.8s ease 0.15s both;
}

.card::before {
    content: "";
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 3px;
    background: linear-gradient(
        90deg,
        #8b5cf6,
        #3b82f6,
        #c084fc
    );
}

/* FILTER */

.filter {
    padding: 22px;
    display: flex;
    align-items: center;
    gap: 15px;
    flex-wrap: wrap;
    border-bottom: 1px solid rgba(148, 163, 184, 0.15);
}

.filter label {
    color: #cbd5e1;
    font-size: 12px;
    font-weight: bold;
    letter-spacing: 1px;
}

.select-wrapper {
    position: relative;
    flex: 1;
    max-width: 280px;
}

select {
    width: 100%;
    padding: 12px 38px 12px 14px;
    appearance: none;
    background: #0f172a;
    color: white;
    border: 1px solid #475569;
    border-radius: 10px;
    font-size: 14px;
    outline: none;
    cursor: pointer;
    transition: border 0.25s, box-shadow 0.25s;
}

select:focus {
    border-color: #818cf8;
    box-shadow: 0 0 0 3px rgba(129, 140, 248, 0.15);
}

.select-wrapper::after {
    content: "▼";
    position: absolute;
    right: 14px;
    top: 50%;
    transform: translateY(-50%);
    font-size: 10px;
    color: #a5b4fc;
    pointer-events: none;
}

/* DESKTOP TABLE */

.table-wrapper {
    width: 100%;
    overflow-x: auto;
}

table {
    width: 100%;
    border-collapse: collapse;
}

th {
    padding: 17px 12px;
    background: rgba(99, 102, 241, 0.2);
    color: #c7d2fe;
    font-size: 11px;
    letter-spacing: 1px;
    text-align: center;
    white-space: nowrap;
}

td {
    padding: 17px 12px;
    text-align: center;
    border-bottom: 1px solid rgba(148, 163, 184, 0.12);
    color: #e2e8f0;
    font-size: 14px;
}

tbody tr {
    animation: rowEnter 0.45s ease both;
    transition: background 0.25s;
}

tbody tr:hover {
    background: rgba(99, 102, 241, 0.12);
}

tbody tr:last-child td {
    border-bottom: none;
}

/* RANK */

.rank-number {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 32px;
    height: 32px;
    border-radius: 10px;
    background: #334155;
    color: #cbd5e1;
    font-weight: bold;
}

.rank-first {
    background: linear-gradient(135deg, #fbbf24, #d97706);
    color: #451a03;
}

.rank-second {
    background: linear-gradient(135deg, #cbd5e1, #64748b);
    color: #0f172a;
}

.rank-third {
    background: linear-gradient(135deg, #d97706, #92400e);
    color: white;
}

.player-name {
    font-weight: bold;
    color: #f8fafc;
}

.score {
    color: #a5b4fc;
    font-weight: bold;
}

.finish-time {
    color: #94a3b8;
    white-space: nowrap;
}

.category-tag {
    display: inline-block;
    padding: 6px 10px;
    border-radius: 7px;
    background: rgba(139, 92, 246, 0.15);
    color: #c4b5fd;
    font-size: 12px;
}

/* MOBILE PLAYER CARDS */

.mobile-list {
    display: none;
    padding: 12px;
}

.player-card {
    padding: 16px;
    margin-bottom: 12px;
    border-radius: 14px;
    background: rgba(15, 23, 42, 0.75);
    border: 1px solid rgba(148, 163, 184, 0.15);
    animation: rowEnter 0.45s ease both;
    transition: transform 0.25s, border-color 0.25s;
}

.player-card:active {
    transform: scale(0.985);
}

.player-card:last-child {
    margin-bottom: 0;
}

.mobile-player-top {
    display: flex;
    align-items: center;
    gap: 12px;
}

.mobile-rank {
    flex-shrink: 0;
    width: 38px;
    height: 38px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #334155;
    color: white;
    font-weight: bold;
    font-size: 14px;
}

.mobile-rank.rank-first {
    background: linear-gradient(135deg, #fbbf24, #d97706);
    color: #451a03;
}

.mobile-rank.rank-second {
    background: linear-gradient(135deg, #cbd5e1, #64748b);
    color: #0f172a;
}

.mobile-rank.rank-third {
    background: linear-gradient(135deg, #d97706, #92400e);
    color: white;
}

.mobile-player-info {
    flex: 1;
    min-width: 0;
}

.mobile-player-name {
    color: #f8fafc;
    font-size: 15px;
    font-weight: bold;
    overflow-wrap: anywhere;
}

.mobile-category {
    margin-top: 5px;
    color: #a5b4fc;
    font-size: 12px;
}

.mobile-score {
    text-align: right;
    flex-shrink: 0;
}

.mobile-score strong {
    display: block;
    color: #a5b4fc;
    font-size: 17px;
}

.mobile-score span {
    color: #64748b;
    font-size: 11px;
}

.mobile-player-bottom {
    display: flex;
    justify-content: space-between;
    gap: 10px;
    margin-top: 14px;
    padding-top: 12px;
    border-top: 1px solid rgba(148, 163, 184, 0.12);
    color: #94a3b8;
    font-size: 12px;
}

/* EMPTY AND STATUS */

.empty {
    display: none;
    padding: 35px 15px;
    text-align: center;
    color: #94a3b8;
    line-height: 1.6;
}

.empty-icon {
    display: block;
    margin-bottom: 12px;
    font-size: 35px;
}

.status {
    padding: 30px 15px;
    text-align: center;
    color: #94a3b8;
}

.error {
    color: #f87171;
}

/* LOADING SPINNER */

.spinner {
    display: inline-block;
    width: 22px;
    height: 22px;
    margin-right: 8px;
    vertical-align: middle;
    border: 3px solid rgba(148, 163, 184, 0.2);
    border-top-color: #818cf8;
    border-radius: 50%;
    animation: spin 0.8s linear infinite;
}

@keyframes spin {
    to {
        transform: rotate(360deg);
    }
}

/* BOTTOM BUTTON */

.bottom {
    text-align: center;
    margin-top: 28px;
    animation: fadeIn 0.8s ease 0.4s both;
}

button {
    padding: 14px 28px;
    border: none;
    border-radius: 11px;
    background: linear-gradient(135deg, #6366f1, #8b5cf6);
    color: white;
    font-size: 14px;
    font-weight: bold;
    cursor: pointer;
    box-shadow: 0 8px 22px rgba(99, 102, 241, 0.25);
    transition: transform 0.25s, box-shadow 0.25s;
}

button:hover {
    transform: translateY(-3px);
    box-shadow: 0 12px 28px rgba(99, 102, 241, 0.4);
}

button:active {
    transform: scale(0.97);
}

/* =====================================
   CONNECTION NOTIFICATION
===================================== */

.connection-toast {
    position: fixed;
    top: 20px;
    left: 50%;
    transform: translateX(-50%) translateY(-120px);

    width: min(450px, calc(100% - 30px));
    padding: 16px 20px;

    display: flex;
    align-items: center;
    gap: 14px;

    background: #1e1b2e;
    border: 1px solid #ef4444;
    border-left: 5px solid #ef4444;
    border-radius: 12px;

    box-shadow: 0 10px 35px rgba(0, 0, 0, 0.35);

    opacity: 0;
    visibility: hidden;
    z-index: 99999;

    transition:
        transform 0.35s ease,
        opacity 0.35s ease,
        visibility 0.35s ease;
}

.connection-toast.show {
    transform: translateX(-50%) translateY(0);
    opacity: 1;
    visibility: visible;
}

.connection-toast.hide {
    transform: translateX(-50%) translateY(-120px);
    opacity: 0;
    visibility: hidden;
}

.connection-toast-icon {
    width: 35px;
    height: 35px;
    min-width: 35px;

    display: flex;
    align-items: center;
    justify-content: center;

    border-radius: 50%;
    background: rgba(248, 113, 113, 0.15);

    color: #f87171;
    font-size: 20px;
    font-weight: bold;
}

.connection-toast-title {
    color: #f87171;
    font-size: 15px;
    font-weight: bold;
    margin-bottom: 4px;
}

.connection-toast-message {
    color: #d1d5db;
    font-size: 13px;
    line-height: 1.5;
}

/* CONNECTION LOST - RED */

.connection-toast.connection-lost {
    border-color: #ef4444;
    border-left-color: #ef4444;
}

.connection-toast.connection-lost .connection-toast-icon {
    background: rgba(248, 113, 113, 0.15);
    color: #f87171;
}

.connection-toast.connection-lost .connection-toast-title {
    color: #f87171;
}

/* CONNECTION RESTORED - GREEN */

.connection-toast.connection-restored {
    border-color: #22c55e;
    border-left-color: #22c55e;
}

.connection-toast.connection-restored .connection-toast-icon {
    background: rgba(34, 197, 94, 0.15);
    color: #4ade80;
}

.connection-toast.connection-restored .connection-toast-title {
    color: #4ade80;
}

/* ANIMATIONS */

@keyframes fadeDown {
    from {
        opacity: 0;
        transform: translateY(-22px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

@keyframes fadeIn {
    from {
        opacity: 0;
    }
    to {
        opacity: 1;
    }
}

@keyframes cardEnter {
    from {
        opacity: 0;
        transform: translateY(35px) scale(0.98);
    }
    to {
        opacity: 1;
        transform: translateY(0) scale(1);
    }
}

@keyframes rowEnter {
    from {
        opacity: 0;
        transform: translateY(12px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

/* RESPONSIVE */

@media (max-width: 650px) {

    body {
        padding: 22px 12px;
    }

    .header {
        margin-bottom: 22px;
    }

    .card {
        border-radius: 16px;
    }

    .filter {
        padding: 17px;
        align-items: stretch;
        flex-direction: column;
        gap: 10px;
    }

    .select-wrapper {
        max-width: none;
        width: 100%;
    }

    .table-wrapper {
        display: none;
    }

    .mobile-list {
        display: block;
    }

    .bottom {
        margin-top: 22px;
    }

    button {
        width: 100%;
        max-width: 320px;
    }
}

@media (prefers-reduced-motion: reduce) {

    *,
    *::before,
    *::after {
        animation-duration: 0.01ms !important;
        animation-iteration-count: 1 !important;
        transition-duration: 0.01ms !important;
    }

}

<!-- DISCONNECT_TOAST_STYLES -->
</style>

</head>

<body>

<div class="disconnect-toast connection-lost" id="connectionToast">
    <div class="disconnect-toast-icon">!</div>

    <div>
        <div class="disconnect-toast-title" id="connectionToastTitle">
            Connection Lost
        </div>

        <div class="disconnect-toast-message" id="connectionToastMessage"></div>
    </div>
</div>

<div class="background-glow glow-one"></div>
<div class="background-glow glow-two"></div>

<div class="container">

    <div class="header">

        <div class="small-title">IQNOVA</div>

        <h1>LEADERBOARD</h1>

        <div class="subtitle">
            See how you performed against other players
        </div>

    </div>

    <div class="card">

        <div class="filter">

            <label for="categoryFilter">
                FILTER CATEGORY
            </label>

            <div class="select-wrapper">

                <select id="categoryFilter">

                    <option value="All Categories">
                        All Categories
                    </option>

                </select>

            </div>

        </div>

        <!-- DESKTOP TABLE -->

        <div class="table-wrapper">

            <table>

                <thead>

                    <tr>
                        <th>RANK</th>
                        <th>PLAYER NAME</th>
                        <th>CATEGORY</th>
                        <th>SCORE</th>
                        <th>FINISH TIME</th>
                    </tr>

                </thead>

                <tbody id="leaderboardBody"></tbody>

            </table>

        </div>

        <!-- MOBILE PLAYER CARDS -->

        <div class="mobile-list" id="mobileList"></div>

        <div class="status" id="status">
            <span class="spinner"></span>
            Loading leaderboard...
        </div>

        <div class="empty" id="empty">

            <span class="empty-icon">🏆</span>

            No players found in this category.

        </div>

    </div>

    <div class="bottom">

        <button onclick="goHome()">
            Back to Home
        </button>

    </div>

</div>

<script>


let connectionFailureCount = 0;
let connectionMonitorInterval = null;
let serverConnectionLost = false;
let connectionCheckInProgress = false;
let connectionToastTimeout = null;
let allPlayers = [];

const filter =
    document.getElementById("categoryFilter");

const tbody =
    document.getElementById("leaderboardBody");

const mobileList =
    document.getElementById("mobileList");

const status =
    document.getElementById("status");

const empty =
    document.getElementById("empty");

const connectionToast =
    document.getElementById("connectionToast");


function showConnectionNotification(title, message, persistent = false) {

    clearTimeout(connectionToastTimeout);

    connectionToast.classList.remove("hide");
    connectionToast.classList.remove("show");

    document.getElementById("connectionToastTitle").textContent = title;

    document.getElementById("connectionToastMessage").textContent = message;
    connectionToast.querySelector(".disconnect-toast-icon").textContent =
        title === "Connection Restored" ? "✓" : "!";

    connectionToast.classList.remove(
        "connection-lost",
        "connection-restored"
    );

    if (title === "Connection Lost") {
        connectionToast.classList.add("connection-lost");
    } else if (title === "Connection Restored") {
        connectionToast.classList.add("connection-restored");
    }

    void connectionToast.offsetWidth;

    connectionToast.classList.add("show");

    // Keep the notification visible until reconnection.
    if (persistent) {
        return;
    }

    // Automatically hide after 5 seconds.
    connectionToastTimeout = setTimeout(function() {

        connectionToast.classList.remove("show");
        connectionToast.classList.add("hide");

        setTimeout(function() {
            connectionToast.classList.remove("hide");
        }, 350);

    }, 5000);
}

async function checkServerConnection() {

    if (connectionCheckInProgress) {
        return;
    }

    connectionCheckInProgress = true;

    try {

        const controller = new AbortController();

        const timeoutId = setTimeout(function() {
            controller.abort();
        }, 2500);

        try {

            const response = await fetch("/api/health", {
                method: "GET",
                cache: "no-store",
                signal: controller.signal
            });

            if (!response.ok) {
                throw new Error("Server unavailable");
            }

        } finally {
            clearTimeout(timeoutId);
        }

        connectionFailureCount = 0;

        // Server has reconnected.
        if (serverConnectionLost) {

            serverConnectionLost = false;

            showConnectionNotification(
                "Connection Restored",
                "You are connected to the quiz server again."
            );
        }

    } catch (error) {

        connectionFailureCount++;

        // Wait for 2 failed checks before showing the notification.
        if (connectionFailureCount >= 2 && !serverConnectionLost) {

            serverConnectionLost = true;

            showConnectionNotification(
                "Connection Lost",
                "Unable to connect to the quiz server. Please check your connection.",
                true
            );
        }

    } finally {
        connectionCheckInProgress = false;
    }
}


function startConnectionMonitor() {

    if (connectionMonitorInterval !== null) {
        return;
    }

    checkServerConnection();

    connectionMonitorInterval = setInterval(
        checkServerConnection,
        3000
    );
}

async function loadLeaderboard() {

    try {

        const response =
            await fetch("/api/leaderboard");

        if (!response.ok) {
            throw new Error("Unable to load leaderboard.");
        }

        allPlayers = await response.json();

        loadCategories();

        displayLeaderboard("All Categories");

        status.style.display = "none";

    } catch (error) {

        status.textContent =
            "Cannot load leaderboard. Please check the server connection.";

        status.classList.add("error");

    }

}


function loadCategories() {

    const categories = new Set();

    allPlayers.forEach(player => {

        let category = player.category;

        if (category === "ALL") {
            category = "Random Challenge";
        }

        if (category) {
            categories.add(category);
        }

    });

    [...categories].sort().forEach(category => {

        const option =
            document.createElement("option");

        option.value = category;

        option.textContent = category;

        filter.appendChild(option);

    });

}


function getRankClass(rank) {

    if (rank === 1) return "rank-first";

    if (rank === 2) return "rank-second";

    if (rank === 3) return "rank-third";

    return "";

}


function displayLeaderboard(selectedCategory) {

    tbody.innerHTML = "";

    mobileList.innerHTML = "";

    let rank = 1;

    const filteredPlayers = allPlayers.filter(player => {

        const category =
            player.category === "ALL"
                ? "Random Challenge"
                : player.category;

        return selectedCategory === "All Categories" ||
            category === selectedCategory;

    });

    filteredPlayers.slice(0, 30).forEach((player, index) => {

        const category =
            player.category === "ALL"
                ? "Random Challenge"
                : player.category;

        const finishTime =
            player.totalTimeMs < 0
                ? "N/A"
                : (player.totalTimeMs / 1000)
                    .toFixed(2) + " seconds";

        const score =
            player.score + " / " + player.totalQuestions;

        const rankClass = getRankClass(rank);


        // DESKTOP TABLE ROW

        const row = tbody.insertRow();

        row.style.animationDelay = (index * 0.045) + "s";

        const rankCell = row.insertCell();

        const rankBadge =
            document.createElement("span");

        rankBadge.className =
            "rank-number " + rankClass;

        rankBadge.textContent = rank;

        rankCell.appendChild(rankBadge);


        const nameCell = row.insertCell();

        nameCell.className = "player-name";

        nameCell.textContent = player.name;


        const categoryCell = row.insertCell();

        const categoryBadge =
            document.createElement("span");

        categoryBadge.className = "category-tag";

        categoryBadge.textContent = category;

        categoryCell.appendChild(categoryBadge);


        const scoreCell = row.insertCell();

        scoreCell.className = "score";

        scoreCell.textContent = score;


        const timeCell = row.insertCell();

        timeCell.className = "finish-time";

        timeCell.textContent = finishTime;


        // MOBILE PLAYER CARD

        const playerCard =
            document.createElement("div");

        playerCard.className = "player-card";

        playerCard.style.animationDelay =
            (index * 0.045) + "s";


        const top =
            document.createElement("div");

        top.className = "mobile-player-top";


        const mobileRank =
            document.createElement("div");

        mobileRank.className =
            "mobile-rank " + rankClass;

        mobileRank.textContent = rank;


        const playerInfo =
            document.createElement("div");

        playerInfo.className = "mobile-player-info";


        const playerName =
            document.createElement("div");

        playerName.className = "mobile-player-name";

        playerName.textContent = player.name;


        const mobileCategory =
            document.createElement("div");

        mobileCategory.className = "mobile-category";

        mobileCategory.textContent = category;


        playerInfo.appendChild(playerName);

        playerInfo.appendChild(mobileCategory);


        const mobileScore =
            document.createElement("div");

        mobileScore.className = "mobile-score";


        const scoreStrong =
            document.createElement("strong");

        scoreStrong.textContent = score;


        const scoreLabel =
            document.createElement("span");

        scoreLabel.textContent = "SCORE";


        mobileScore.appendChild(scoreStrong);

        mobileScore.appendChild(scoreLabel);


        top.appendChild(mobileRank);

        top.appendChild(playerInfo);

        top.appendChild(mobileScore);


        const bottom =
            document.createElement("div");

        bottom.className = "mobile-player-bottom";


        const timeLabel =
            document.createElement("span");

        timeLabel.textContent = "⏱ " + finishTime;


        const rankLabel =
            document.createElement("span");

        rankLabel.textContent =
            rank === 1 ? "🏆 1st Place" :
            rank === 2 ? "🥈 2nd Place" :
            rank === 3 ? "🥉 3rd Place" :
            "Rank #" + rank;


        bottom.appendChild(timeLabel);

        bottom.appendChild(rankLabel);


        playerCard.appendChild(top);

        playerCard.appendChild(bottom);

        mobileList.appendChild(playerCard);


        rank++;

    });


    const noPlayers = filteredPlayers.length === 0;

    empty.style.display = noPlayers ? "block" : "none";

    // Hide both result layouts when no players are found.
    document.querySelector(".table-wrapper").style.display =
        noPlayers ? "none" :
        window.innerWidth <= 650 ? "none" : "block";

    mobileList.style.display =
        noPlayers ? "none" :
        window.innerWidth <= 650 ? "block" : "none";

}


filter.addEventListener("change", () => {

    displayLeaderboard(filter.value);

});


function goHome() {

    window.location.href = "/";

}


// Keep the correct layout if screen size changes.
window.addEventListener("resize", () => {

    displayLeaderboard(filter.value);

});


loadLeaderboard();
startConnectionMonitor();
</script>

</body>
</html>

""".replace("<!-- DISCONNECT_TOAST_STYLES -->",
            DisconnectToastStyle.getCss());

}



}
