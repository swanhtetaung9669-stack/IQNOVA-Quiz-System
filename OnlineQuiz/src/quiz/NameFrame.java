
package quiz;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class NameFrame extends JFrame {

    private final Color BACKGROUND = new Color(15, 23, 42);
    private final Color BUTTON = new Color(8, 145, 178);
    private final Color BUTTON_HOVER = new Color(14, 116, 144);
    private final Color BACK_BUTTON = new Color(71, 85, 105);
    private final Color BACK_BUTTON_HOVER = new Color(51, 65, 85);
    private final Color TEXT = new Color(248, 250, 252);
    private final Color SECONDARY_TEXT = new Color(148, 163, 184);
    private final Color INPUT_BACKGROUND = new Color(51, 65, 85);

    private JTextField txtName;
    private JComboBox<String> cmbCategory;
    private JButton btnStart;

    private static final String RANDOM_CATEGORY =
            "Random Challenge";

    public NameFrame() {

        setTitle("IQNOVA | Player Setup");
        IQNOVABranding.applyWindowIcon(this);
        setSize(600, 570);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND);

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        25, 50, 25, 50
                )
        );

        // =================================================
        // HEADER
        // =================================================

        JPanel headerPanel = new JPanel();

        headerPanel.setLayout(
                new BoxLayout(
                        headerPanel,
                        BoxLayout.Y_AXIS
                )
        );

        headerPanel.setBackground(BACKGROUND);

        JLabel smallTitle = new JLabel("IQNOVA");

        smallTitle.setFont(
                new Font("Inter", Font.BOLD, 14)
        );

        smallTitle.setForeground(SECONDARY_TEXT);
        smallTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Choose Your Challenge!");

        title.setFont(
                new Font("Inter", Font.BOLD, 28)
        );

        title.setForeground(TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Enter your name and prepare to beat the clock!"
        );

        subtitle.setFont(
                new Font("Inter", Font.PLAIN, 13)
        );

        subtitle.setForeground(SECONDARY_TEXT);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(smallTitle);
        headerPanel.add(Box.createVerticalStrut(8));
        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(8));
        headerPanel.add(subtitle);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // =================================================
        // CENTER PANEL
        // =================================================

        JPanel cardPanel = new JPanel();

        cardPanel.setLayout(
                new BoxLayout(
                        cardPanel,
                        BoxLayout.Y_AXIS
                )
        );

        cardPanel.setBackground(BACKGROUND);

        cardPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        35, 40, 10, 40
                )
        );

        // =================================================
        // PLAYER NAME
        // =================================================

        addLabel(cardPanel, "PLAYER NAME");

        txtName = new JTextField();

        styleInput(txtName);

        cardPanel.add(txtName);

        cardPanel.add(
                Box.createVerticalStrut(25)
        );

        // =================================================
        // CATEGORY
        // =================================================

        addLabel(cardPanel, "SELECT CATEGORY");

        cmbCategory = new JComboBox<>();

        cmbCategory.addItem("Loading categories...");

        styleComboBox(cmbCategory);

        cmbCategory.setEnabled(false);

        cardPanel.add(cmbCategory);

        cardPanel.add(
                Box.createVerticalStrut(35)
        );

        

        // =================================================
        // START BUTTON
        // =================================================

        btnStart = createButton("Start Quiz");

        btnStart.setEnabled(false);

        cardPanel.add(btnStart);

        cardPanel.add(
                Box.createVerticalStrut(12)
        );

        // =================================================
        // BACK BUTTON
        // =================================================

        JButton btnBack = createBackButton("Back");

        cardPanel.add(btnBack);

        mainPanel.add(cardPanel, BorderLayout.CENTER);

        // =================================================
        // FOOTER
        // =================================================

        JLabel footer = new JLabel(
                "Good luck and have fun!"
        );

        footer.setFont(
                new Font("Inter", Font.PLAIN, 12)
        );

        footer.setForeground(SECONDARY_TEXT);

        footer.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        mainPanel.add(footer, BorderLayout.SOUTH);

        add(mainPanel);

        // =================================================
        // LOAD CATEGORIES
        // =================================================

        loadCategories();

        // =================================================
        // START BUTTON ACTION
        // =================================================

        btnStart.addActionListener(
                e -> startQuiz()
        );

        // =================================================
        // BACK BUTTON ACTION
        // =================================================

        btnBack.addActionListener(e -> {

            dispose();

            new OnlineQuiz();
        });

        // =================================================
        // ENTER KEY
        // =================================================

        txtName.addActionListener(
                e -> btnStart.doClick()
        );

        setVisible(true);

        SwingUtilities.invokeLater(
                () -> txtName.requestFocusInWindow()
        );
    }

    // =====================================================
    // LOAD CATEGORY NAMES FROM SERVER
    // =====================================================

    private void loadCategories() {

        new SwingWorker<List<String>, Void>() {

            @Override
            protected List<String> doInBackground()
                    throws Exception {

                if (OnlineQuiz.service == null) {

                    throw new Exception(
                            "Server is not connected."
                    );
                }

                return OnlineQuiz.service.getCategories();
            }

            @Override
            protected void done() {

                try {

                    List<String> categories = get();

                    cmbCategory.removeAllItems();

                    cmbCategory.addItem(
                            RANDOM_CATEGORY
                    );

                    for (String category : categories) {

                        cmbCategory.addItem(category);
                    }

                    cmbCategory.setSelectedIndex(0);

                    cmbCategory.setEnabled(true);

                    btnStart.setEnabled(true);

                } catch (Exception e) {

                    JOptionPane.showMessageDialog(
                            NameFrame.this,
                            "Could not load categories from server.\n"
                                    + "Please check your server connection.",
                            "Category Loading Error",
                            JOptionPane.ERROR_MESSAGE
                    );

                    cmbCategory.removeAllItems();

                    cmbCategory.addItem(
                            "Unable to load categories"
                    );

                    cmbCategory.setEnabled(false);

                    btnStart.setEnabled(false);
                }
            }

        }.execute();
    }

    // =====================================================
    // START QUIZ
    // =====================================================

    private void startQuiz() {

        String name = txtName.getText().trim();

        if (name.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter your name.",
                    "Name Required",
                    JOptionPane.WARNING_MESSAGE
            );

            txtName.requestFocus();

            return;
        }

        if (cmbCategory.getSelectedItem() == null ||
                !cmbCategory.isEnabled()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a category.",
                    "Category Required",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String category =
                cmbCategory.getSelectedItem().toString();

        // Convert Random Challenge to ALL

        if (category.equals(RANDOM_CATEGORY)) {

            category = "ALL";
        }

        dispose();

        // Start quiz with fixed 10-second timer

        new QuizFrame(name, category);
    }

    // =====================================================
    // LABEL
    // =====================================================

    private void addLabel(
            JPanel panel,
            String text) {

        JLabel label = new JLabel(text);

        label.setFont(
                new Font("Inter", Font.BOLD, 13)
        );

        label.setForeground(SECONDARY_TEXT);

        label.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        panel.add(label);

        panel.add(
                Box.createVerticalStrut(9)
        );
    }

    // =====================================================
    // TEXT FIELD STYLE
    // =====================================================

    private void styleInput(JTextField field) {

        field.setFont(
                new Font("Inter", Font.PLAIN, 16)
        );

        field.setForeground(TEXT);
        field.setBackground(INPUT_BACKGROUND);
        field.setCaretColor(TEXT);

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(71, 85, 105), 1
                        ),
                        BorderFactory.createEmptyBorder(
                                8, 12, 8, 12
                        )
                )
        );

        field.setPreferredSize(
                new Dimension(350, 45)
        );

        field.setMaximumSize(
                new Dimension(350, 45)
        );

        field.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );
    }

    // =====================================================
    // COMBO BOX STYLE
    // =====================================================

    private void styleComboBox(
            JComboBox<String> combo) {

        combo.setFont(
                new Font("Inter", Font.PLAIN, 15)
        );

        combo.setForeground(TEXT);
        combo.setBackground(INPUT_BACKGROUND);

        combo.setPreferredSize(
                new Dimension(350, 45)
        );

        combo.setMaximumSize(
                new Dimension(350, 45)
        );

        combo.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        combo.setFocusable(false);
    }

    // =====================================================
    // START BUTTON
    // =====================================================

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setPreferredSize(
                new Dimension(300, 50)
        );

        button.setMaximumSize(
                new Dimension(300, 50)
        );

        button.setMinimumSize(
                new Dimension(300, 50)
        );

        button.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        button.setFont(
                new Font("Inter", Font.BOLD, 16)
        );

        button.setForeground(TEXT);
        button.setBackground(BUTTON);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseEntered(
                            java.awt.event.MouseEvent e) {

                        if (button.isEnabled()) {
                            button.setBackground(BUTTON_HOVER);
                        }
                    }

                    @Override
                    public void mouseExited(
                            java.awt.event.MouseEvent e) {

                        button.setBackground(BUTTON);
                    }
                }
        );

        return button;
    }

    // =====================================================
    // BACK BUTTON
    // =====================================================

    private JButton createBackButton(String text) {

        JButton button = new JButton(text);

        button.setPreferredSize(
                new Dimension(300, 45)
        );

        button.setMaximumSize(
                new Dimension(300, 45)
        );

        button.setMinimumSize(
                new Dimension(300, 45)
        );

        button.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        button.setFont(
                new Font("Inter", Font.BOLD, 14)
        );

        button.setForeground(TEXT);
        button.setBackground(BACK_BUTTON);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseEntered(
                            java.awt.event.MouseEvent e) {

                        button.setBackground(
                                BACK_BUTTON_HOVER
                        );
                    }

                    @Override
                    public void mouseExited(
                            java.awt.event.MouseEvent e) {

                        button.setBackground(
                                BACK_BUTTON
                        );
                    }
                }
        );

        return button;
    }
    

    // =====================================================
    // WEB NAME PAGE
    // =====================================================


public static String getHtml() {

    return """

<!DOCTYPE html>
<html lang="en">

<head>

<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>IQNOVA | Player Setup</title>

<style>

* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

:root {
    --background: #080d1c;
    --card: rgba(30, 41, 59, 0.88);
    --border: rgba(148, 163, 184, 0.16);
    --purple: #8b5cf6;
    --purple-light: #c4b5fd;
    --text: #f8fafc;
    --muted: #94a3b8;
}

body {
    min-height: 100vh;
    background:
        radial-gradient(circle at 15% 20%, rgba(124, 58, 237, 0.17), transparent 35%),
        radial-gradient(circle at 85% 75%, rgba(59, 130, 246, 0.13), transparent 35%),
        var(--background);
    color: var(--text);
    font-family: Inter, Arial, sans-serif;
    display: flex;
    flex-direction: column;
    overflow-x: hidden;
    position: relative;
}

/* =====================================
   BACKGROUND GLOW
===================================== */

.background-glow {
    position: fixed;
    width: 280px;
    height: 280px;
    border-radius: 50%;
    filter: blur(100px);
    opacity: 0.2;
    pointer-events: none;
    z-index: 0;
    animation: glowFloat 8s ease-in-out infinite alternate;
}

.glow-one {
    background: #7c3aed;
    top: 5%;
    left: -100px;
}

.glow-two {
    background: #2563eb;
    right: -100px;
    bottom: 5%;
    animation-delay: 2s;
}

@keyframes glowFloat {
    from {
        transform: translate(0, 0);
    }
    to {
        transform: translate(35px, -25px);
    }
}

/* =====================================
   HEADER
===================================== */

header {
    position: relative;
    z-index: 1;
    text-align: center;
    padding: 55px 20px 20px;
    animation: headerEnter 0.75s ease both;
}

@keyframes headerEnter {
    from {
        opacity: 0;
        transform: translateY(-25px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

.small-title {
    display: inline-block;
    color: var(--purple-light);
    font-size: 12px;
    font-weight: bold;
    letter-spacing: 4px;
    margin-bottom: 18px;
    padding: 8px 16px;
    border: 1px solid rgba(167, 139, 250, 0.25);
    border-radius: 30px;
    background: rgba(139, 92, 246, 0.10);
}

h1 {
    font-size: clamp(28px, 6vw, 40px);
    margin-bottom: 12px;
    font-weight: 800;
    letter-spacing: -1px;
}

.heading-highlight {
    background: linear-gradient(100deg, #c4b5fd, #818cf8, #60a5fa);
    -webkit-background-clip: text;
    background-clip: text;
    color: transparent;
}

.subtitle {
    color: var(--muted);
    font-size: 14px;
    line-height: 1.7;
    animation: fadeIn 1s ease 0.2s both;
}

@keyframes fadeIn {
    from {
        opacity: 0;
    }
    to {
        opacity: 1;
    }
}

/* =====================================
   MAIN CARD
===================================== */

main {
    width: 100%;
    max-width: 480px;
    margin: auto;
    padding: 25px 20px;
    position: relative;
    z-index: 1;
}

.card {
    position: relative;
    overflow: hidden;
    background: var(--card);
    border: 1px solid var(--border);
    border-radius: 24px;
    padding: 35px;
    box-shadow: 0 25px 70px rgba(0, 0, 0, 0.35);
    backdrop-filter: blur(18px);
    -webkit-backdrop-filter: blur(18px);
    animation: cardEnter 0.8s cubic-bezier(.2,.8,.2,1) 0.15s both;
    transition: border-color 0.3s ease, box-shadow 0.3s ease;
}

.card::before {
    content: "";
    position: absolute;
    top: 0;
    left: 12%;
    width: 76%;
    height: 2px;
    background: linear-gradient(
        90deg,
        transparent,
        #8b5cf6,
        #60a5fa,
        transparent
    );
}

.card:hover {
    border-color: rgba(167, 139, 250, 0.35);
    box-shadow: 0 28px 80px rgba(0, 0, 0, 0.42);
}

@keyframes cardEnter {
    from {
        opacity: 0;
        transform: translateY(40px) scale(0.96);
    }
    to {
        opacity: 1;
        transform: translateY(0) scale(1);
    }
}

/* =====================================
   CARD HEADING
===================================== */

.card-heading {
    text-align: center;
    margin-bottom: 30px;
    animation: fadeIn 0.7s ease 0.45s both;
}

.card-icon {
    width: 65px;
    height: 65px;
    margin: 0 auto 15px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 20px;
    font-size: 60px;
    
    animation: iconFloat 3s ease-in-out infinite;
}

@keyframes iconFloat {
    0%, 100% {
        transform: translateY(0);
    }
    50% {
        transform: translateY(-6px);
    }
}

.card-heading h2 {
    font-size: 21px;
    margin-bottom: 8px;
}

.card-heading p {
    color: var(--muted);
    font-size: 13px;
    line-height: 1.5;
}

/* =====================================
   FORM
===================================== */

.form-group {
    margin-bottom: 24px;
    animation: formEnter 0.6s ease both;
}

.form-group:nth-of-type(1) {
    animation-delay: 0.35s;
}

.form-group:nth-of-type(2) {
    animation-delay: 0.48s;
}

@keyframes formEnter {
    from {
        opacity: 0;
        transform: translateX(-15px);
    }
    to {
        opacity: 1;
        transform: translateX(0);
    }
}

label {
    display: block;
    color: #cbd5e1;
    font-size: 12px;
    font-weight: bold;
    letter-spacing: 1.5px;
    margin-bottom: 11px;
}

.input-wrapper {
    position: relative;
}

.input-icon {
    position: absolute;
    left: 15px;
    top: 50%;
    transform: translateY(-50%);
    font-size: 17px;
    pointer-events: none;
    opacity: 0.8;
}

input,
select {
    width: 100%;
    height: 54px;
    padding: 0 15px 0 45px;
    border-radius: 12px;
    border: 1px solid #475569;
    outline: none;
    background: rgba(15, 23, 42, 0.85);
    color: var(--text);
    font-size: 15px;
    transition:
        border-color 0.25s ease,
        box-shadow 0.25s ease,
        background 0.25s ease;
}

input:focus,
select:focus {
    border-color: #a78bfa;
    background: #111b32;
    box-shadow: 0 0 0 4px rgba(139, 92, 246, 0.15);
}

input::placeholder {
    color: #64748b;
}

select {
    cursor: pointer;
}

select:disabled {
    opacity: 0.55;
    cursor: not-allowed;
}

select option {
    background: #1e293b;
    color: white;
}

/* =====================================
   BUTTONS
===================================== */

button {
    width: 100%;
    min-height: 54px;
    padding: 14px;
    border: none;
    border-radius: 12px;
    color: white;
    font-size: 15px;
    font-weight: bold;
    cursor: pointer;
    transition:
        transform 0.25s ease,
        box-shadow 0.25s ease,
        background 0.25s ease;
}

#startButton {
    margin-top: 5px;
    background: linear-gradient(110deg, #7c3aed, #6366f1);
    box-shadow: 0 8px 25px rgba(124, 58, 237, 0.25);
    animation: buttonEnter 0.6s ease 0.6s both;
}

@keyframes buttonEnter {
    from {
        opacity: 0;
        transform: translateY(18px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

#startButton:hover:not(:disabled) {
    background: linear-gradient(110deg, #6d28d9, #4f46e5);
    transform: translateY(-3px);
    box-shadow: 0 12px 30px rgba(124, 58, 237, 0.38);
}

#startButton:active:not(:disabled) {
    transform: scale(0.98);
}

button:disabled {
    opacity: 0.45;
    cursor: not-allowed;
    box-shadow: none;
}

.back-button {
    margin-top: 12px;
    background: rgba(71, 85, 105, 0.65);
    border: 1px solid rgba(148, 163, 184, 0.15);
    animation: buttonEnter 0.6s ease 0.72s both;
}

.back-button:hover {
    background: #475569;
    transform: translateY(-2px);
}

/* =====================================
   TOP NOTIFICATION
===================================== */

.disconnect-toast {

    position: fixed;

    top: 18px;

    left: 50%;

    width: calc(100% - 30px);

    max-width: 450px;

    display: flex;

    align-items: center;

    gap: 14px;

    padding: 16px 19px;

    background: rgba(30,41,59,0.97);

    border: 1px solid #22c55e;

    border-left: 5px solid #22c55e;

    border-radius: 14px;

    box-shadow: 0 15px 40px rgba(0,0,0,0.4);

    backdrop-filter: blur(15px);

    z-index: 10000;

    opacity: 0;

    visibility: hidden;

    pointer-events: none;

}

/* =====================================
   SHOW / HIDE ANIMATION
===================================== */

.disconnect-toast.show {

    visibility: visible;

    animation: toastEnter 0.4s cubic-bezier(0.2,0.8,0.2,1) forwards;

}

.disconnect-toast.hide {

    visibility: visible;

    animation: toastOutro 0.35s ease forwards;

}

/* =====================================
   NOTIFICATION ICON
===================================== */

.disconnect-toast-icon {

    width: 40px;

    height: 40px;

    flex-shrink: 0;

    display: flex;

    align-items: center;

    justify-content: center;

    border-radius: 50%;

    background: rgba(34,197,94,0.15);

    color: #4ade80;

    font-size: 20px;

    font-weight: bold;

}

/* =====================================
   NOTIFICATION TITLE
===================================== */

.disconnect-toast-title {

    color: #4ade80;

    font-size: 15px;

    font-weight: bold;

    margin-bottom: 5px;

}

/* =====================================
   NOTIFICATION MESSAGE
===================================== */

.disconnect-toast-message {

    color: #cbd5e1;

    font-size: 13px;

    line-height: 1.6;

}

/* =====================================
   RED - CONNECTION LOST
===================================== */

.disconnect-toast.connection-lost {

    border-color: #ef4444;

    border-left-color: #ef4444;

}

.disconnect-toast.connection-lost .disconnect-toast-icon {

    background: rgba(248,113,113,0.15);

    color: #f87171;

}

.disconnect-toast.connection-lost .disconnect-toast-title {

    color: #f87171;

}

/* =====================================
   GREEN - CONNECTION RESTORED
===================================== */

.disconnect-toast.connection-restored {

    border-color: #22c55e;

    border-left-color: #22c55e;

}

.disconnect-toast.connection-restored .disconnect-toast-icon {

    background: rgba(34,197,94,0.15);

    color: #4ade80;

}

.disconnect-toast.connection-restored .disconnect-toast-title {

    color: #4ade80;

}

/* =====================================
   ENTRANCE ANIMATION
===================================== */

@keyframes toastEnter {

    0% {

        opacity: 0;

        transform: translate(-50%, -35px) scale(0.96);

    }

    70% {

        opacity: 1;

        transform: translate(-50%, 4px) scale(1.01);

    }

    100% {

        opacity: 1;

        transform: translate(-50%, 0) scale(1);

    }

}

/* =====================================
   EXIT ANIMATION
===================================== */

@keyframes toastOutro {

    from {

        opacity: 1;

        transform: translate(-50%, 0) scale(1);

    }

    to {

        opacity: 0;

        transform: translate(-50%, -30px) scale(0.96);

    }

}

/* =====================================
   MESSAGE
===================================== */

.message {
    display: none;
    padding: 13px 15px;
    margin-bottom: 20px;
    border-radius: 12px;
    font-size: 13px;
    line-height: 1.6;
}

.error {
    display: block;
    color: #fecaca;
    background: rgba(239, 68, 68, 0.12);
    border: 1px solid rgba(248, 113, 113, 0.35);
    animation: messageEnter 0.3s ease both;
}

@keyframes messageEnter {
    from {
        opacity: 0;
        transform: translateY(-8px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

.loading {
    color: var(--muted);
    text-align: center;
    font-size: 12px;
    margin-top: 11px;
}

/* =====================================
   FOOTER
===================================== */

footer {
    position: relative;
    z-index: 1;
    text-align: center;
    padding: 22px;
    color: #64748b;
    font-size: 12px;
    animation: fadeIn 1s ease 0.8s both;
}

/* =====================================
   MOBILE
===================================== */

@media (max-width: 480px) {

    header {
        padding-top: 35px;
    }

    main {
        padding: 18px 15px;
    }

    .card {
        padding: 27px 21px;
        border-radius: 20px;
    }

    h1 {
        font-size: 29px;
    }

    .card-heading h2 {
        font-size: 19px;
    }

    input,
    select {
        height: 51px;
    }

}

/* =====================================
   REDUCED MOTION
===================================== */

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
<div class="disconnect-toast" id="disconnectToast">

    <div class="disconnect-toast-icon">!</div>

    <div>
        <div class="disconnect-toast-title" id="disconnectToastTitle">
            Connection Restored
        </div>

        <div class="disconnect-toast-message" id="disconnectToastMessage"></div>
    </div>

</div>
<div class="background-glow glow-one"></div>
<div class="background-glow glow-two"></div>

<header>

    <div class="small-title">
        Single Player Mode
    </div>

    <h1>
        Choose Your <span class="heading-highlight">Challenge!</span>
    </h1>

    <p class="subtitle">
        Enter your name and prepare to beat the clock!
    </p>

</header>

<main>

    <section class="card">

        <div class="card-heading">

            <div class="card-icon">🎯</div>

            <h2>Ready to Play?</h2>

            <p>
                Set up your player profile and choose your challenge.
            </p>

        </div>

        <div id="message" class="message"></div>

        <form id="setupForm">

            <div class="form-group">

                <label for="playerName">
                    PLAYER NAME
                </label>

                <div class="input-wrapper">

                    <span class="input-icon">👤</span>

                    <input
                        type="text"
                        id="playerName"
                        placeholder="Enter your name"
                        maxlength="100"
                        autocomplete="name"
                        required
                    >

                </div>

            </div>

            <div class="form-group">

                <label for="category">
                    SELECT CATEGORY
                </label>

                <div class="input-wrapper">

                    <span class="input-icon">📚</span>

                    <select id="category" disabled required>

                        <option value="">
                            Loading categories...
                        </option>

                    </select>

                </div>

                <div id="loading" class="loading">
                    Please wait...
                </div>

            </div>

            <button
                type="submit"
                id="startButton"
                disabled
            >
                Start Quiz
            </button>

            <button
                type="button"
                class="back-button"
                onclick="goHome()"
            >
                Back to Home
            </button>

        </form>

    </section>

</main>

<footer>
    Good luck and have fun! ✨
</footer>

<script>

// =====================================
// ELEMENTS
// =====================================

let disconnectToastTimeout = null;

const disconnectToast =
    document.getElementById("disconnectToast");
    
const categorySelect =
    document.getElementById("category");

const startButton =
    document.getElementById("startButton");

const loading =
    document.getElementById("loading");

const message =
    document.getElementById("message");

// =====================================
// LOAD CATEGORIES
// =====================================

async function loadCategories() {

    try {

        const response =
            await fetch("/api/categories");

        if (!response.ok) {

            throw new Error(
                "Could not load categories."
            );

        }

        const categories =
            await response.json();

        categorySelect.innerHTML = "";

        const randomOption =
            document.createElement("option");

        randomOption.value = "ALL";

        randomOption.textContent =
            "Random Challenge";

        categorySelect.appendChild(randomOption);

        categories.forEach(category => {

            const option =
                document.createElement("option");

            option.value = category;

            option.textContent = category;

            categorySelect.appendChild(option);

        });

        categorySelect.disabled = false;

        startButton.disabled = false;

        loading.style.display = "none";

    } catch (error) {

        loading.textContent =
            "Unable to load categories.";

        showMessage(
            "Could not connect to the quiz server. "
            + "Please try again later."
        );

    }

}

// =====================================
// START QUIZ
// =====================================

document.getElementById("setupForm")
    .addEventListener("submit", async function(e) {

        e.preventDefault();

        const playerName =
            document.getElementById("playerName")
                .value.trim();

        const category =
            categorySelect.value;

        if (!playerName) {

            showMessage(
                "Please enter your name."
            );

            return;

        }

        if (!category || categorySelect.disabled) {

            showMessage(
                "Please select a category."
            );

            return;

        }

        startButton.disabled = true;

        startButton.textContent = "Starting...";

        message.style.display = "none";

        try {

            const response = await fetch("/api/start", {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({

                    playerName: playerName,

                    category: category

                })

            });

            const data = await response.json();

            if (!response.ok) {

                throw new Error(
                    data.error || "Could not start quiz."
                );

            }

            // Save browser quiz session.

            sessionStorage.setItem(
                "quizSessionId",
                data.sessionId
            );

            sessionStorage.setItem(
                "playerName",
                playerName
            );

            sessionStorage.setItem(
                "quizCategory",
                category
            );

            sessionStorage.setItem(
                "quizQuestions",
                JSON.stringify(data.questions)
            );

            window.location.href = "/quiz";

        } catch (error) {

            showMessage(error.message);

            startButton.disabled = false;

            startButton.textContent = "Start Quiz →";

        }

    });

// =====================================
// MESSAGE
// =====================================

function showMessage(text) {

    message.textContent = text;

    message.className = "message error";

}

const urlParams = new URLSearchParams(window.location.search);

if (urlParams.get("connectionRestored") === "1") {

    		console.log("Connection restored parameter detected.");

console.log("Notification element:", disconnectToast);

    showTopNotification(
        "Connection Restored",
        "You have been reconnected to the quiz server. Please start your quiz again."
    );

    // Remove the query parameter from the address bar.
    window.history.replaceState(
        {},
        document.title,
        window.location.pathname
    );
}

// =====================================
// TOP NOTIFICATION
// =====================================

function showTopNotification(title, message, persistent = false) {

    clearTimeout(disconnectToastTimeout);

    disconnectToast.classList.remove("hide");
    disconnectToast.classList.remove("show");

    // Set notification text.
    document.getElementById("disconnectToastTitle").textContent = title;

    document.getElementById("disconnectToastMessage").textContent = message;
    disconnectToast.querySelector(".disconnect-toast-icon").textContent =
        title === "Connection Restored" ? "✓" : "!";

    // Reset notification colors.
    disconnectToast.classList.remove(
        "connection-lost",
        "connection-restored"
    );

    // Apply the correct notification color.
    if (title === "Connection Lost") {

        disconnectToast.classList.add("connection-lost");

    } else if (title === "Connection Restored") {

        disconnectToast.classList.add("connection-restored");

    }

    // Restart entrance animation.
    void disconnectToast.offsetWidth;

    disconnectToast.classList.add("show");

    console.log("Notification title:", title);
console.log("Notification classes:", disconnectToast.className);

    // Persistent notifications stay visible.
    if (persistent) {
        return;
    }

    // Automatically hide after 5 seconds.
    disconnectToastTimeout = setTimeout(function() {

        disconnectToast.classList.remove("show");

        disconnectToast.classList.add("hide");

        setTimeout(function() {

            disconnectToast.classList.remove("hide");

        }, 350);

    }, 5000);

}

let connectionFailureCount = 0;
let connectionMonitorInterval = null;
let serverConnectionLost = false;

async function checkServerConnection() {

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

        if (serverConnectionLost) {

            serverConnectionLost = false;

            showTopNotification(
                "Connection Restored",
                "You are connected to the quiz server again."
            );
        }

    } catch (error) {

        connectionFailureCount++;

        if (connectionFailureCount >= 2 && !serverConnectionLost) {

            serverConnectionLost = true;

            showTopNotification(
                "Connection Lost",
                "Unable to connect to the quiz server. Please check your connection.",
                true
            );
        }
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

// =====================================
// BACK TO HOME
// =====================================

function goHome() {

    window.location.href = "/";

}

// =====================================
// INITIALIZE
// =====================================

loadCategories();

startConnectionMonitor();

</script>

</body>
</html>

""".replace("<!-- DISCONNECT_TOAST_STYLES -->",
            DisconnectToastStyle.getCss());

}


}
