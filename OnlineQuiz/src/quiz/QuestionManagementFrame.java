
package quiz;

import java.awt.*;
import java.awt.event.*;
import java.rmi.RemoteException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class QuestionManagementFrame extends JFrame {

    private static final String ALL_CATEGORIES = "All categories";

    private final Color BG = new Color(18, 22, 35);
    private final Color PANEL = new Color(29, 35, 52);
    private final Color FIELD = new Color(40, 47, 67);
    private final Color TEXT = new Color(235, 239, 248);
    private final Color ACCENT = new Color(8, 145, 178);

    private JTable questionTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> tableSorter;
    private JTextField searchField;
    private JComboBox<String> categoryFilterCombo;
    private JLabel questionCountLabel;
    private JLabel formModeLabel;

    private JTextArea questionField;
    private JTextArea questionMyanmarField;
    private JTextField[] optionFields;
    private JTextField[] optionMyanmarFields;

    private JComboBox<String> answerCombo;
    private JComboBox<String> categoryCombo;
    private JTextField categoryMyanmarField;
    private JComboBox<String> difficultyCombo;
    private final Map<String, String> categoryTranslations = new HashMap<>();

    private JButton saveButton;
    private JButton deleteButton;
    private JButton clearButton;
    private JButton refreshButton;

    private int selectedQid = -1;
    private boolean busy;

    public QuestionManagementFrame() {

        setTitle("IQNOVA | Question Management");
        IQNOVABranding.applyWindowIcon(this);
        setSize(1240, 800);
        setMinimumSize(new Dimension(1000, 680));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(BG);

        createHeader();
        createMainContent();
        createFooter();

        refreshQuestions();
    }

    private void createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG);
        header.setBorder(BorderFactory.createEmptyBorder(20, 25, 5, 25));

        JLabel title = new JLabel("Question Management");
        title.setFont(new Font("Inter", Font.BOLD, 25));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Create, translate, organize, and update your quiz questions.");
        subtitle.setFont(new Font("Inter", Font.PLAIN, 13));
        subtitle.setForeground(new Color(155, 165, 185));

        JPanel labels = new JPanel(new GridLayout(2, 1, 0, 5));
        labels.setOpaque(false);
        labels.add(title);
        labels.add(subtitle);

        header.add(labels, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);
    }

    private void createMainContent() {

        JPanel main = new JPanel(new GridLayout(1, 2, 18, 0));
        main.setBackground(BG);
        main.setBorder(BorderFactory.createEmptyBorder(8, 25, 5, 25));

        main.add(createTablePanel());
        main.add(createFormPanel());

        add(main, BorderLayout.CENTER);
    }

    private JPanel createTablePanel() {

        JPanel panel = createPanel("Question library (English)");
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setOpaque(false);

        String[] columns = {
                "ID", "Question", "Category", "Difficulty"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        questionTable = new JTable(tableModel);
        questionTable.setBackground(FIELD);
        questionTable.setForeground(TEXT);
        questionTable.setSelectionBackground(ACCENT);
        questionTable.setSelectionForeground(Color.WHITE);
        questionTable.setFont(new Font("Inter", Font.PLAIN, 12));
        questionTable.setRowHeight(32);
        questionTable.setGridColor(new Color(65, 73, 95));
        questionTable.setShowVerticalLines(false);
        questionTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);
        questionTable.setFillsViewportHeight(true);

        questionTable.getTableHeader().setBackground(
                new Color(48, 58, 82));
        questionTable.getTableHeader().setForeground(TEXT);
        questionTable.getTableHeader().setFont(
                new Font("Inter", Font.BOLD, 12));
        questionTable.getTableHeader().setReorderingAllowed(false);

        questionTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        questionTable.getColumnModel().getColumn(1).setPreferredWidth(240);
        questionTable.getColumnModel().getColumn(2).setPreferredWidth(110);
        questionTable.getColumnModel().getColumn(3).setPreferredWidth(85);

        tableSorter = new TableRowSorter<>(tableModel);
        questionTable.setRowSorter(tableSorter);

        questionTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                if (questionTable.getSelectedRow() >= 0) {
                    loadSelectedQuestion();
                }
            }
        });

        JPanel searchToolbar = new JPanel(new BorderLayout(8, 0));
        searchToolbar.setOpaque(false);

        JPanel toolbar = new JPanel();
        toolbar.setOpaque(false);
        toolbar.setLayout(new BoxLayout(toolbar, BoxLayout.Y_AXIS));

        searchField = createTextField();
        searchField.getAccessibleContext().setAccessibleName(
                "Search questions");
        searchField.setToolTipText(
                "Search question, category, difficulty, or ID");
        searchField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {
                    @Override
                    public void insertUpdate(
                            javax.swing.event.DocumentEvent e) {
                        filterQuestions();
                    }

                    @Override
                    public void removeUpdate(
                            javax.swing.event.DocumentEvent e) {
                        filterQuestions();
                    }

                    @Override
                    public void changedUpdate(
                            javax.swing.event.DocumentEvent e) {
                        filterQuestions();
                    }
                });

        refreshButton = createButton("Refresh", new Color(82, 96, 130));
        refreshButton.setPreferredSize(new Dimension(100, 38));
        refreshButton.addActionListener(e -> refreshQuestions());

        JLabel searchLabel = new JLabel("Search");
        searchLabel.setForeground(new Color(190, 198, 215));
        searchLabel.setFont(new Font("Inter", Font.BOLD, 12));
        searchToolbar.add(searchLabel, BorderLayout.WEST);
        searchToolbar.add(searchField, BorderLayout.CENTER);
        searchToolbar.add(refreshButton, BorderLayout.EAST);

        JPanel categoryToolbar = new JPanel(new BorderLayout(8, 0));
        categoryToolbar.setOpaque(false);
        JLabel categoryLabel = new JLabel("Category");
        categoryLabel.setForeground(new Color(190, 198, 215));
        categoryLabel.setFont(new Font("Inter", Font.BOLD, 12));
        categoryFilterCombo = new JComboBox<>();
        styleCombo(categoryFilterCombo);
        categoryFilterCombo.addItem(ALL_CATEGORIES);
        categoryFilterCombo.addActionListener(e -> filterQuestions());
        categoryToolbar.add(categoryLabel, BorderLayout.WEST);
        categoryToolbar.add(categoryFilterCombo, BorderLayout.CENTER);

        toolbar.add(searchToolbar);
        toolbar.add(Box.createVerticalStrut(8));
        toolbar.add(categoryToolbar);

        questionCountLabel = new JLabel("Loading questions...");
        questionCountLabel.setForeground(new Color(155, 165, 185));
        questionCountLabel.setFont(new Font("Inter", Font.PLAIN, 12));

        JPanel countPanel = new JPanel(new BorderLayout());
        countPanel.setOpaque(false);
        countPanel.add(questionCountLabel, BorderLayout.WEST);

        JScrollPane scrollPane = new JScrollPane(questionTable);
        scrollPane.getViewport().setBackground(FIELD);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        content.add(toolbar, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);
        content.add(countPanel, BorderLayout.SOUTH);
        panel.add(content, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFormPanel() {

        JPanel panel = createPanel("Question editor");

        JTabbedPane languageTabs = new JTabbedPane();
        languageTabs.setFont(new Font("Inter", Font.BOLD, 12));
        languageTabs.addTab("English", createLanguageFields(false));
        languageTabs.addTab("Myanmar", createLanguageFields(true));

        answerCombo = new JComboBox<>(
                new String[]{"A", "B", "C", "D"});

        styleCombo(answerCombo);
        difficultyCombo = new JComboBox<>(
                new String[]{"Easy", "Medium", "Hard"});
        styleCombo(difficultyCombo);

        JPanel answerField = new JPanel();
        answerField.setOpaque(false);
        answerField.setLayout(new BoxLayout(answerField, BoxLayout.Y_AXIS));
        addField(answerField, "Correct answer", answerCombo);

        JPanel difficultyField = new JPanel();
        difficultyField.setOpaque(false);
        difficultyField.setLayout(new BoxLayout(
                difficultyField, BoxLayout.Y_AXIS));
        addField(difficultyField, "Difficulty", difficultyCombo);

        JPanel metadata = new JPanel(new GridLayout(1, 2, 12, 0));
        metadata.setOpaque(false);
        metadata.add(answerField);
        metadata.add(difficultyField);

        formModeLabel = new JLabel("New question");
        formModeLabel.setForeground(new Color(155, 165, 185));
        formModeLabel.setFont(new Font("Inter", Font.PLAIN, 12));

        JPanel formFooter = new JPanel(new BorderLayout(0, 10));
        formFooter.setOpaque(false);
        formFooter.add(metadata, BorderLayout.CENTER);
        formFooter.add(formModeLabel, BorderLayout.SOUTH);

        panel.add(languageTabs, BorderLayout.CENTER);
        panel.add(formFooter, BorderLayout.SOUTH);

        return panel;
    }

    private JScrollPane createLanguageFields(boolean myanmar) {

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8));

        JLabel hint = new JLabel(myanmar
                ? "Enter the Myanmar question, choices, and category."
                : "Enter the question and answers shown in English.");
        hint.setForeground(new Color(155, 165, 185));
        hint.setFont(new Font("Inter", Font.PLAIN, 12));
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        fields.add(hint);
        fields.add(Box.createVerticalStrut(14));

        JTextArea question = new JTextArea(4, 20);
        question.setLineWrap(true);
        question.setWrapStyleWord(true);
        question.setFont(myanmar
                ? IQNOVABranding.getMyanmarFont(Font.PLAIN, 13)
                : new Font("Inter", Font.PLAIN, 13));
        question.setBackground(FIELD);
        question.setForeground(TEXT);
        question.setCaretColor(Color.WHITE);
        question.setBorder(
                BorderFactory.createEmptyBorder(8, 8, 8, 8));

        if (myanmar) {
            questionMyanmarField = question;
            addField(fields, "Question", new JScrollPane(question));
        } else {
            questionField = question;
            addField(fields, "Question", new JScrollPane(question));
        }

        JTextField[] options = new JTextField[4];

        for (int i = 0; i < 4; i++) {

            options[i] = createTextField(myanmar);

            addField(fields,
                    "Option " + (char) ('A' + i),
                    options[i]);
        }

        if (myanmar) {
            optionMyanmarFields = options;
            categoryMyanmarField = createTextField(true);
            addField(fields, "Category", categoryMyanmarField);
        } else {
            optionFields = options;
            categoryCombo = new JComboBox<>();
            categoryCombo.setEditable(true);
            styleCombo(categoryCombo);
            addField(fields, "Category", categoryCombo);
            categoryCombo.addActionListener(e -> {
                Object selected = categoryCombo.getSelectedItem();
                if (selected != null) {
                    categoryMyanmarField.setText(
                            categoryTranslations.getOrDefault(
                                    selected.toString(), ""));
                }
            });
        }

        JScrollPane scroll = new JScrollPane(fields);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(PANEL);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private void createFooter() {

        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setBackground(BG);
        footer.setBorder(BorderFactory.createEmptyBorder(10, 25, 18, 25));

        JLabel help = new JLabel(
                "Tip: Use both tabs for bilingual questions; Myanmar-only entries are supported.");
        help.setForeground(new Color(155, 165, 185));
        help.setFont(new Font("Inter", Font.PLAIN, 12));

        saveButton = createButton("Add question", ACCENT);
        saveButton.setPreferredSize(new Dimension(155, 42));
        saveButton.addActionListener(e -> saveQuestion());

        deleteButton = createButton("Delete", new Color(170, 61, 71));
        deleteButton.setPreferredSize(new Dimension(110, 42));
        deleteButton.addActionListener(e -> deleteQuestion());

        clearButton = createButton("New question", new Color(82, 96, 130));
        clearButton.setPreferredSize(new Dimension(135, 42));
        clearButton.addActionListener(e -> clearForm());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(clearButton);
        actions.add(deleteButton);
        actions.add(saveButton);

        footer.add(help, BorderLayout.WEST);
        footer.add(actions, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel createPanel(String title) {

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(55, 65, 88)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        JLabel heading = new JLabel(title);
        heading.setForeground(TEXT);
        heading.setFont(new Font("Inter", Font.BOLD, 16));
        panel.add(heading, BorderLayout.NORTH);

        return panel;
    }

    private void addField(JPanel parent, String label, JComponent field) {

        JLabel title = new JLabel(label);
        title.setForeground(TEXT);
        title.setFont(new Font("Inter", Font.BOLD, 12));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setMaximumSize(
                new Dimension(Integer.MAX_VALUE,
                        field instanceof JScrollPane ? 95 : 38));

        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        parent.add(title);
        parent.add(Box.createVerticalStrut(5));
        parent.add(field);
        parent.add(Box.createVerticalStrut(12));
    }

    private JTextField createTextField() {

        return createTextField(false);
    }

    private JTextField createTextField(boolean myanmar) {

        JTextField field = new JTextField();

        field.setBackground(FIELD);
        field.setForeground(TEXT);
        field.setCaretColor(Color.WHITE);
        field.setFont(myanmar
                ? IQNOVABranding.getMyanmarFont(Font.PLAIN, 13)
                : new Font("Inter", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(65, 75, 100)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));

        return field;
    }

    private void styleCombo(JComboBox<String> combo) {

        combo.setBackground(FIELD);
        combo.setForeground(TEXT);
        combo.setFont(new Font("Inter", Font.PLAIN, 13));
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Inter", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(145, 40));

        return button;
    }

    // =========================================
    // REFRESH QUESTIONS
    // =========================================

    private void refreshQuestions() {

        setButtonsEnabled(false);

        SwingWorker<List<QuestionRecord>, Void> worker =
                new SwingWorker<>() {

            @Override
            protected List<QuestionRecord> doInBackground()
                    throws Exception {

                return Server.getQuizService().getAllQuestions();
            }

            @Override
            protected void done() {

                try {

                    List<QuestionRecord> questions = get();

                    tableModel.setRowCount(0);

                    for (QuestionRecord q : questions) {

                        tableModel.addRow(new Object[]{
                                q.getQid(),
                                englishTableValue(q.getQuestion()),
                                englishTableValue(q.getCategory()),
                                q.getDifficulty()
                        });
                    }

                    updateCategoryFilterOptions();
                    filterQuestions();
                    loadCategories();

                } catch (Exception ex) {

                    showError(ex);

                } finally {

                    setButtonsEnabled(true);
                }
            }
        };

        worker.execute();
    }

    // =========================================
    // LOAD CATEGORIES
    // =========================================

    private void loadCategories() {

        try {

            Object current = categoryCombo.getEditor().getItem();
            String[] currentParts = splitBilingual(
                    current == null ? "" : current.toString());
            String currentMyanmar = categoryMyanmarField.getText();

            List<String> categories =
                    Server.getQuizService().getCategories();

            categoryCombo.removeAllItems();
            categoryTranslations.clear();

            for (String category : categories) {
                String[] parts = splitBilingual(category);
                if (!parts[1].isEmpty()) {
                    categoryTranslations.put(parts[0], parts[1]);
                }
                categoryCombo.addItem(parts[0]);
            }

            categoryCombo.setSelectedItem(currentParts[0]);
            String selectedCategory = currentParts[0];
            categoryMyanmarField.setText(
                    categoryTranslations.containsKey(selectedCategory)
                            ? categoryTranslations.get(selectedCategory)
                            : currentMyanmar);

        } catch (Exception ex) {

            showError(ex);
        }
    }

    // =========================================
    // LOAD SELECTED QUESTION
    // =========================================

    private void loadSelectedQuestion() {

        int selectedRow = questionTable.getSelectedRow();

        if (selectedRow < 0) {
            return;
        }

        int row = questionTable.convertRowIndexToModel(selectedRow);
        int qid = (int) tableModel.getValueAt(row, 0);

        setButtonsEnabled(false);

        SwingWorker<QuestionRecord, Void> worker =
                new SwingWorker<>() {

            @Override
            protected QuestionRecord doInBackground()
                    throws Exception {

                List<QuestionRecord> questions =
                        Server.getQuizService().getAllQuestions();

                for (QuestionRecord q : questions) {

                    if (q.getQid() == qid) {
                        return q;
                    }
                }

                return null;
            }

            @Override
            protected void done() {

                try {

                    QuestionRecord q = get();

                    if (q == null) {
                        return;
                    }

                    selectedQid = q.getQid();
                    updateFormActions();

                    String[] questionParts = splitBilingual(q.getQuestion());
                    questionField.setText(questionParts[0]);
                    questionMyanmarField.setText(questionParts[1]);

                    String[] options = q.getOptions();

                    for (int i = 0; i < 4; i++) {
                        String[] optionParts = splitBilingual(options[i]);
                        optionFields[i].setText(optionParts[0]);
                        optionMyanmarFields[i].setText(optionParts[1]);
                    }

                    answerCombo.setSelectedIndex(q.getAnswer());
                    String[] categoryParts = splitBilingual(q.getCategory());
                    categoryCombo.setSelectedItem(categoryParts[0]);
                    categoryMyanmarField.setText(categoryParts[1]);
                    difficultyCombo.setSelectedItem(q.getDifficulty());

                } catch (Exception ex) {

                    showError(ex);

                } finally {

                    setButtonsEnabled(true);
                }
            }
        };

        worker.execute();
    }

    // =========================================
    // GET FORM DATA
    // =========================================

    private String[] getFormData() {

        String question = combineBilingual(
                questionField.getText().trim(),
                questionMyanmarField.getText().trim());

        String[] options = new String[4];

        for (int i = 0; i < 4; i++) {
            options[i] = combineBilingual(
                    optionFields[i].getText().trim(),
                    optionMyanmarFields[i].getText().trim());
        }

        String category = combineBilingual(
                String.valueOf(categoryCombo.getEditor().getItem()).trim(),
                categoryMyanmarField.getText().trim());

        if (question.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please enter the question in English or Myanmar.");
        }

        for (int i = 0; i < 4; i++) {

            if (options[i].isEmpty()) {
                throw new IllegalArgumentException(
                        "Please enter Option " + (char) ('A' + i)
                                + " in English or Myanmar.");
            }

            if (options[i].length() > 255) {
                throw new IllegalArgumentException(
                        "Each option must be 255 characters or fewer.");
            }
        }

        if (category.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please enter a category.");
        }

        if (category.length() > 100) {
            throw new IllegalArgumentException(
                    "Category must be 100 characters or fewer.");
        }

        return new String[]{
                question,
                options[0],
                options[1],
                options[2],
                options[3],
                category
        };
    }

    // =========================================
    // ADD QUESTION
    // =========================================

    private void saveQuestion() {

        if (selectedQid > 0) {
            updateQuestion();
        } else {
            addQuestion();
        }
    }

    private void addQuestion() {

        try {

            String[] data = getFormData();

            int answer = answerCombo.getSelectedIndex();

            String difficulty =
                    (String) difficultyCombo.getSelectedItem();

            setButtonsEnabled(false);

            new SwingWorker<Boolean, Void>() {

                @Override
                protected Boolean doInBackground()
                        throws Exception {

                    return Server.getQuizService().addQuestion(
                            data[0], data[1], data[2],
                            data[3], data[4], answer,
                            data[5], difficulty);
                }

                @Override
                protected void done() {

                    try {

                        if (get()) {

                            JOptionPane.showMessageDialog(
                                    QuestionManagementFrame.this,
                                    "Question added successfully.");

                            clearForm();
                            refreshQuestions();

                        } else {

                            JOptionPane.showMessageDialog(
                                    QuestionManagementFrame.this,
                                    "Question could not be added.");
                        }

                    } catch (Exception ex) {

                        showError(ex);

                    } finally {

                        setButtonsEnabled(true);
                    }
                }

            }.execute();

        } catch (Exception ex) {

            showError(ex);
        }
    }

    // =========================================
    // UPDATE QUESTION
    // =========================================

    private void updateQuestion() {

        if (selectedQid <= 0) {

            JOptionPane.showMessageDialog(
                    this, "Please select a question first.");

            return;
        }

        try {

            String[] data = getFormData();

            int answer = answerCombo.getSelectedIndex();

            String difficulty =
                    (String) difficultyCombo.getSelectedItem();

            int qid = selectedQid;

            setButtonsEnabled(false);

            new SwingWorker<Boolean, Void>() {

                @Override
                protected Boolean doInBackground()
                        throws Exception {

                    return Server.getQuizService().updateQuestion(
                            qid,
                            data[0], data[1], data[2],
                            data[3], data[4], answer,
                            data[5], difficulty);
                }

                @Override
                protected void done() {

                    try {

                        if (get()) {

                            JOptionPane.showMessageDialog(
                                    QuestionManagementFrame.this,
                                    "Question updated successfully.");

                            clearForm();
                            refreshQuestions();

                        } else {

                            JOptionPane.showMessageDialog(
                                    QuestionManagementFrame.this,
                                    "Question could not be updated.");
                        }

                    } catch (Exception ex) {

                        showError(ex);

                    } finally {

                        setButtonsEnabled(true);
                    }
                }

            }.execute();

        } catch (Exception ex) {

            showError(ex);
        }
    }

    // =========================================
    // DELETE QUESTION
    // =========================================

    private void deleteQuestion() {

        if (selectedQid <= 0) {

            JOptionPane.showMessageDialog(
                    this, "Please select a question first.");

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this question?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        int qid = selectedQid;

        setButtonsEnabled(false);

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground()
                    throws Exception {

                return Server.getQuizService().deleteQuestion(qid);
            }

            @Override
            protected void done() {

                try {

                    if (get()) {

                        JOptionPane.showMessageDialog(
                                QuestionManagementFrame.this,
                                "Question deleted successfully.");

                        clearForm();
                        refreshQuestions();

                    } else {

                        JOptionPane.showMessageDialog(
                                QuestionManagementFrame.this,
                                "Question could not be deleted.");
                    }

                } catch (Exception ex) {

                    showError(ex);

                } finally {

                    setButtonsEnabled(true);
                }
            }

        }.execute();
    }

    // =========================================
    // CLEAR FORM
    // =========================================

    private void clearForm() {

        selectedQid = -1;

        questionTable.clearSelection();

        questionField.setText("");

        for (JTextField field : optionFields) {
            field.setText("");
        }

        questionMyanmarField.setText("");
        for (JTextField field : optionMyanmarFields) {
            field.setText("");
        }

        answerCombo.setSelectedIndex(0);
        difficultyCombo.setSelectedIndex(0);

        categoryCombo.setSelectedItem(
                categoryCombo.getItemCount() > 0
                        ? categoryCombo.getItemAt(0)
                        : "");
        updateFormActions();
    }

    // =========================================
    // HELPERS
    // =========================================

    private void setButtonsEnabled(boolean enabled) {

        busy = !enabled;
        questionTable.setEnabled(enabled);
        clearButton.setEnabled(enabled);
        refreshButton.setEnabled(enabled);
        updateFormActions();
    }

    private void updateFormActions() {

        if (saveButton == null) {
            return;
        }

        boolean editing = selectedQid > 0;
        saveButton.setEnabled(!busy);
        saveButton.setText(editing ? "Save changes" : "Add question");
        deleteButton.setEnabled(editing && !busy);
        formModeLabel.setText(editing
                ? "Editing question #" + selectedQid
                : "New question — fill in the English tab; Myanmar is optional.");
    }

    private void filterQuestions() {

        String query = searchField.getText().trim();
        String normalizedQuery =
                query.toLowerCase(java.util.Locale.ROOT);
        String selectedCategory =
                (String) categoryFilterCombo.getSelectedItem();
        boolean filterByCategory =
                categoryFilterCombo.getSelectedIndex() > 0;

        if (normalizedQuery.isEmpty() && !filterByCategory) {
            tableSorter.setRowFilter(null);
        } else {
            tableSorter.setRowFilter(
                    new RowFilter<DefaultTableModel, Integer>() {
                        @Override
                        public boolean include(
                                Entry<? extends DefaultTableModel,
                                        ? extends Integer> entry) {

                            if (filterByCategory
                                    && !selectedCategory.equalsIgnoreCase(
                                            entry.getStringValue(2))) {
                                return false;
                            }

                            if (normalizedQuery.isEmpty()) {
                                return true;
                            }

                            for (int column = 0;
                                    column < entry.getValueCount();
                                    column++) {
                                String value = entry.getStringValue(column);
                                if (value != null
                                        && value
                                        .toLowerCase(java.util.Locale.ROOT)
                                        .contains(normalizedQuery)) {
                                    return true;
                                }
                            }
                            return false;
                        }
                    });
        }
        updateQuestionCount();
    }

    private void updateCategoryFilterOptions() {

        String selectedCategory =
                (String) categoryFilterCombo.getSelectedItem();
        Set<String> categories =
                new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

        for (int row = 0; row < tableModel.getRowCount(); row++) {
            String category = String.valueOf(
                    tableModel.getValueAt(row, 2)).trim();
            if (!category.isEmpty()) {
                categories.add(category);
            }
        }

        categoryFilterCombo.removeAllItems();
        categoryFilterCombo.addItem(ALL_CATEGORIES);
        for (String category : categories) {
            categoryFilterCombo.addItem(category);
        }

        if (selectedCategory != null && categories.contains(selectedCategory)) {
            categoryFilterCombo.setSelectedItem(selectedCategory);
        } else {
            categoryFilterCombo.setSelectedIndex(0);
        }
    }

    private void updateQuestionCount() {

        int total = tableModel.getRowCount();
        int shown = tableSorter.getViewRowCount();
        questionCountLabel.setText(shown == total
                ? total + (total == 1 ? " question" : " questions")
                : "Showing " + shown + " of " + total + " questions");
    }

    private static String combineBilingual(String english, String myanmar) {

        if (english.isEmpty()) {
            return myanmar;
        }
        if (myanmar.isEmpty()) {
            return english;
        }
        return english + " / " + myanmar;
    }

    private String englishTableValue(String value) {

        String english = splitBilingual(value)[0].trim();
        return english.isEmpty() ? "(Myanmar only)" : english;
    }

    private static String[] splitBilingual(String value) {

        String[] parts = value.split(" / ", -1);

        for (int i = 0; i < parts.length; i++) {
            if (containsMyanmar(parts[i])) {
                String english = String.join(
                        " / ", java.util.Arrays.copyOfRange(parts, 0, i));
                String myanmar = String.join(
                        " / ", java.util.Arrays.copyOfRange(parts, i, parts.length));
                return new String[]{english, myanmar};
            }
        }

        return new String[]{value, ""};
    }

    private static boolean containsMyanmar(String value) {

        return value.codePoints().anyMatch(
                codePoint -> codePoint >= 0x1000 && codePoint <= 0x109F);
    }

    private void showError(Exception ex) {

        Throwable cause = ex;

        while (cause.getCause() != null) {
            cause = cause.getCause();
        }

        JOptionPane.showMessageDialog(
                this,
                cause.getMessage() == null
                        ? "An unexpected error occurred."
                        : cause.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
