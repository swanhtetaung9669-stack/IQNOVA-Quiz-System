
package quiz;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.Set;
import java.util.TreeSet;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class LeaderboardManagementFrame extends JFrame {

    private JTable leaderboardTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> tableSorter;
    private JComboBox<String> categoryFilter;
    private boolean updatingCategoryFilter;

    private JButton refreshButton;
    private JLabel statusLabel;

    private static final Color BG = new Color(15, 23, 42);
    private static final Color PANEL = new Color(30, 41, 59);
    private static final Color ACCENT = new Color(59, 130, 246);
    private static final Color TEXT = new Color(226, 232, 240);
    private static final Color MUTED = new Color(148, 163, 184);
    private static final Font TABLE_FONT =
            new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font MYANMAR_TABLE_FONT =
            findMyanmarFont();

    public LeaderboardManagementFrame() {

        setTitle("Leaderboard Management");
        setSize(1050, 650);
        setMinimumSize(new Dimension(850, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(15, 15));

        add(createHeader(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);

        refreshLeaderboard();
    }

    // =====================================================
    // HEADER
    // =====================================================

    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);
        panel.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 10, 25)
        );

        JLabel title = new JLabel("LEADERBOARD");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "View player scores and quiz performance"
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(BG);

        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(subtitle);

        panel.add(textPanel, BorderLayout.WEST);

        return panel;
    }

    // =====================================================
    // TABLE
    // =====================================================

    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL);
        panel.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        String[] columns = {
                "RANK",
                "PLAYER NAME",
                "SCORE",
                "TOTAL QUESTIONS",
                "CATEGORY",
                "FINISH TIME"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        leaderboardTable = new JTable(tableModel);

        leaderboardTable.setFont(
                new Font("Segoe UI", Font.PLAIN, 14)
        );

        leaderboardTable.setForeground(TEXT);
        leaderboardTable.setBackground(PANEL);
        leaderboardTable.setRowHeight(38);
        leaderboardTable.setSelectionBackground(
                new Color(51, 65, 85)
        );
        leaderboardTable.setSelectionForeground(Color.WHITE);
        leaderboardTable.setGridColor(
                new Color(51, 65, 85)
        );

        leaderboardTable.setShowVerticalLines(false);
        leaderboardTable.setFillsViewportHeight(true);

        leaderboardTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        leaderboardTable.getTableHeader().setForeground(TEXT);
        leaderboardTable.getTableHeader().setBackground(
                new Color(51, 65, 85)
        );

        leaderboardTable.getTableHeader().setPreferredSize(
                new Dimension(0, 42)
        );

        leaderboardTable.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        centerRenderer.setFont(TABLE_FONT);

        for (int i = 0; i < leaderboardTable.getColumnCount(); i++) {
            leaderboardTable.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(centerRenderer);
        }

        leaderboardTable.getColumnModel().getColumn(1)
                .setCellRenderer(new DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean isSelected,
                            boolean hasFocus,
                            int row,
                            int column) {
                        Component component =
                                super.getTableCellRendererComponent(
                                        table, value, isSelected,
                                        hasFocus, row, column);
                        setHorizontalAlignment(SwingConstants.CENTER);
                        setFont(containsMyanmar(value)
                                ? MYANMAR_TABLE_FONT
                                : TABLE_FONT);
                        return component;
                    }
                });

        leaderboardTable.getColumnModel().getColumn(4)
                .setCellRenderer(new DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean isSelected,
                            boolean hasFocus,
                            int row,
                            int column) {
                        Component component =
                                super.getTableCellRendererComponent(
                                        table,
                                        englishCategory(value),
                                        isSelected,
                                        hasFocus,
                                        row,
                                        column);
                        setHorizontalAlignment(SwingConstants.CENTER);
                        setFont(TABLE_FONT);
                        return component;
                    }
                });

        leaderboardTable.getColumnModel()
                .getColumn(0).setPreferredWidth(60);

        leaderboardTable.getColumnModel()
                .getColumn(1).setPreferredWidth(180);

        leaderboardTable.getColumnModel()
                .getColumn(2).setPreferredWidth(80);

        leaderboardTable.getColumnModel()
                .getColumn(3).setPreferredWidth(140);

        leaderboardTable.getColumnModel()
                .getColumn(4).setPreferredWidth(150);

        leaderboardTable.getColumnModel()
                .getColumn(5).setPreferredWidth(120);

        tableSorter = new TableRowSorter<>(tableModel);
        leaderboardTable.setRowSorter(tableSorter);

        JPanel tableToolbar = new JPanel(new BorderLayout(10, 0));
        tableToolbar.setOpaque(false);
        tableToolbar.setBorder(
                BorderFactory.createEmptyBorder(0, 0, 12, 0));

        JLabel categoryLabel = new JLabel("Filter by category");
        categoryLabel.setForeground(TEXT);
        categoryLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        categoryFilter = new JComboBox<>();
        categoryFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        categoryFilter.setBackground(new Color(51, 65, 85));
        categoryFilter.setForeground(TEXT);
        categoryFilter.addItem("All categories");
        categoryFilter.addActionListener(e -> applyCategoryFilter());

        JPanel filterControl = new JPanel(new BorderLayout(8, 0));
        filterControl.setOpaque(false);
        filterControl.add(categoryLabel, BorderLayout.WEST);
        filterControl.add(categoryFilter, BorderLayout.CENTER);
        tableToolbar.add(filterControl, BorderLayout.WEST);

        JScrollPane scrollPane = new JScrollPane(leaderboardTable);

        scrollPane.setBorder(
                BorderFactory.createEmptyBorder()
        );

        scrollPane.getViewport().setBackground(PANEL);

        panel.add(tableToolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // =====================================================
    // FOOTER
    // =====================================================

    private JPanel createFooter() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);
        panel.setBorder(
                BorderFactory.createEmptyBorder(5, 25, 20, 25)
        );

        statusLabel = new JLabel("Ready");
        statusLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );
        statusLabel.setForeground(MUTED);

        refreshButton = new JButton("REFRESH");

        refreshButton.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        refreshButton.setForeground(Color.WHITE);
        refreshButton.setBackground(ACCENT);
        refreshButton.setFocusPainted(false);
        refreshButton.setBorderPainted(false);
        refreshButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        refreshButton.setPreferredSize(
                new Dimension(130, 40)
        );

        refreshButton.addActionListener(
                e -> refreshLeaderboard()
        );

        panel.add(statusLabel, BorderLayout.WEST);
        panel.add(refreshButton, BorderLayout.EAST);

        return panel;
    }

    // =====================================================
    // LOAD LEADERBOARD
    // =====================================================

    private void refreshLeaderboard() {

        refreshButton.setEnabled(false);
        statusLabel.setText("Loading leaderboard...");

        new SwingWorker<List<Player>, Void>() {

            @Override
            protected List<Player> doInBackground()
                    throws Exception {

                QuizService service = Server.getQuizService();

                return service.getLeaderboard();
            }

            @Override
            protected void done() {

                try {

                    List<Player> players = get();

                    tableModel.setRowCount(0);

                    int rank = 1;

                    for (Player player : players) {

                        String finishTime = formatTime(
                                player.getTotalTimeMs()
                        );

                        Object[] row = {
                                rank,
                                player.getName(),
                                player.getScore(),
                                player.getTotalQuestions(),
                                player.getCategory(),
                                finishTime
                        };

                        tableModel.addRow(row);

                        rank++;
                    }

                    updateCategoryFilterOptions();
                    applyCategoryFilter();

                } catch (InterruptedException ex) {

                    Thread.currentThread().interrupt();

                    statusLabel.setText(
                            "Loading was interrupted."
                    );

                } catch (ExecutionException ex) {

                    Throwable cause = ex.getCause();

                    String message = cause != null
                            ? cause.getMessage()
                            : ex.getMessage();

                    JOptionPane.showMessageDialog(
                            LeaderboardManagementFrame.this,
                            "Unable to load leaderboard.\n" + message,
                            "Loading Error",
                            JOptionPane.ERROR_MESSAGE
                    );

                    statusLabel.setText(
                            "Failed to load leaderboard."
                    );

                } finally {

                    refreshButton.setEnabled(true);
                }
            }

        }.execute();
    }

    // =====================================================
    // FORMAT FINISH TIME
    // =====================================================

    private String formatTime(long totalTimeMs) {

        if (totalTimeMs < 0) {
            return "N/A";
        }

        long totalSeconds = totalTimeMs / 1000;

        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;

        return String.format(
                "%02d:%02d",
                minutes,
                seconds
        );
    }

    private void updateCategoryFilterOptions() {

        String selectedCategory =
                (String) categoryFilter.getSelectedItem();
        Set<String> categories =
                new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

        for (int row = 0; row < tableModel.getRowCount(); row++) {
            String category = englishCategory(
                    tableModel.getValueAt(row, 4));
            if (!category.isBlank()) {
                categories.add(category);
            }
        }

        updatingCategoryFilter = true;
        try {
            categoryFilter.removeAllItems();
            categoryFilter.addItem("All categories");
            for (String category : categories) {
                categoryFilter.addItem(category);
            }

            if (selectedCategory != null
                    && categories.contains(selectedCategory)) {
                categoryFilter.setSelectedItem(selectedCategory);
            } else {
                categoryFilter.setSelectedIndex(0);
            }
        } finally {
            updatingCategoryFilter = false;
        }
    }

    private void applyCategoryFilter() {

        if (updatingCategoryFilter || tableSorter == null) {
            return;
        }

        String selectedCategory =
                (String) categoryFilter.getSelectedItem();

        if (selectedCategory == null
                || "All categories".equals(selectedCategory)) {
            tableSorter.setRowFilter(null);
        } else {
            tableSorter.setRowFilter(
                    new RowFilter<DefaultTableModel, Integer>() {
                        @Override
                        public boolean include(
                                Entry<? extends DefaultTableModel,
                                        ? extends Integer> entry) {
                            return selectedCategory.equalsIgnoreCase(
                                    englishCategory(entry.getValue(4)));
                        }
                    });
        }

        statusLabel.setText(
                "Showing " + tableSorter.getViewRowCount()
                        + " of " + tableModel.getRowCount() + " players");
    }

    private static Font findMyanmarFont() {

        String[] preferredFonts = {
                "Noto Serif Myanmar",
                "Myanmar Text",
                "Noto Sans Myanmar"
        };
        String[] availableFonts = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();

        for (String preferredFont : preferredFonts) {
            for (String availableFont : availableFonts) {
                if (preferredFont.equalsIgnoreCase(availableFont)) {
                    return new Font(availableFont, Font.PLAIN, 14);
                }
            }
        }

        return new Font(Font.DIALOG, Font.PLAIN, 14);
    }

    private static boolean containsMyanmar(Object value) {

        if (value == null) {
            return false;
        }

        return value.toString().codePoints().anyMatch(
                codePoint -> codePoint >= 0x1000 && codePoint <= 0x109F);
    }

    private static String englishCategory(Object value) {

        if (value == null) {
            return "";
        }

        String category = value.toString();
        String[] parts = category.split(" / ", -1);
        for (int i = 0; i < parts.length; i++) {
            if (containsMyanmar(parts[i])) {
                String english = String.join(
                        " / ",
                        java.util.Arrays.copyOfRange(parts, 0, i)).trim();
                return english.isEmpty() ? "(Myanmar only)" : english;
            }
        }

        return category;
    }
}
