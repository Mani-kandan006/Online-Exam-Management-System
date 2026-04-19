import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;

public class StudentDashboard extends JFrame implements ExamClient.ClientListener {

    JTable examTable;
    int studentId;
    String studentName;

    // NEW: networking
    ExamClient client;
    JLabel networkStatusLabel;
    DefaultTableModel historyModel;
    int answeredCount = 0;

    // NEW constructor (accepts serverIP)
    public StudentDashboard(int studentId, String studentName, String serverIP) {

        this.studentId   = studentId;
        this.studentName = studentName;

        setTitle("Student Dashboard — " + studentName);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth  = screen.width;
        int screenHeight = screen.height;

        setSize(screenWidth, screenHeight);
        setLocation(0, 0);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        // BACKGROUND (original)
        JLabel background = new JLabel(loadImage(
                "D:/OnlineExaminationSystem/src/Images/SDbg.jpeg", screenWidth, screenHeight));
        background.setBounds(0, 0, screenWidth, screenHeight);
        add(background);

        // MAIN CARD
        JPanel card = new JPanel(null);
        card.setBackground(new Color(0, 0, 0, 185));
        card.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        int cardW = 1000, cardH = 700;
        card.setBounds((screenWidth - cardW) / 2, (screenHeight - cardH) / 2, cardW, cardH);
        background.add(card, BorderLayout.CENTER);

        // TITLE
        JLabel title = new JLabel("Welcome, " + studentName);
        title.setFont(new Font("Meme", Font.BOLD, 22));
        title.setForeground(new Color(102, 143, 237));
        title.setBounds(50, 90, 400, 30);
        card.add(title);

        // NEW: network status badge
        networkStatusLabel = new JLabel("🔴 Connecting...");
        networkStatusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        networkStatusLabel.setForeground(new Color(252, 165, 165));
        networkStatusLabel.setBounds(650, 90, 290, 25);
        networkStatusLabel.setBackground(new Color(0, 0, 0, 20));
        card.add(networkStatusLabel);

        // LOGOUT BUTTON
        Button logoutBtn = new Button("Sign out");
        logoutBtn.setFont(new Font("Nunito", Font.BOLD, 15));
        logoutBtn.setBounds(780, 90, 100, 35);
        logoutBtn.setBackground(new Color(30, 41, 59));
        logoutBtn.setForeground(new Color(234, 226, 186));
        card.add(logoutBtn);

        // EXAM TABLE
        examTable = new JTable();
        designTable(examTable);
        JScrollPane scroll = new JScrollPane(examTable);
        scroll.setBounds(150, 150, 760, 200);
        card.add(scroll);

        // START EXAM BUTTON
        Button startBtn = new Button("Start Exam");
        startBtn.setFont(new Font("Nunito", Font.BOLD, 15));
        startBtn.setBounds(450, 400, 150, 35);
        startBtn.setBackground(new Color(34, 197, 94));
        startBtn.setForeground(Color.WHITE);
        card.add(startBtn);

        loadExams();

        // Live answers history table
        JLabel histLabel = new JLabel("📋 Live Answers from Teacher:");
        histLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        histLabel.setForeground(new Color(250, 204, 21));
        histLabel.setBounds(50, 450, 280, 22);
        card.add(histLabel);

        historyModel = new DefaultTableModel(
            new String[]{"#", "Question", "My Answer", "Result"}, 0
        ) { public boolean isCellEditable(int r, int c) { return false; } };

        JTable histTable = new JTable(historyModel);
        histTable.setRowHeight(26);
        histTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        histTable.setBackground(new Color(15, 23, 42));
        histTable.setForeground(Color.WHITE);
        histTable.getTableHeader().setBackground(new Color(30, 58, 138));
        histTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane histScroll = new JScrollPane(histTable);
        histScroll.setBounds(150, 500, 760, 160);
        card.add(histScroll);

        // ── Start Exam action (original) ──
        startBtn.addActionListener(e -> {
            int row = examTable.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Please select an exam!"); return; }
            int examId = (int) examTable.getValueAt(row, 0);
            new ExamScreen(studentId, examId);
            dispose();
        });

        // ── Logout (original) ──
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (client != null) client.disconnect();
                new LoginPage();
                dispose();
            }
        });

        setVisible(true);

        // ── Connect to teacher's server ──
        client = new ExamClient(serverIP, ExamServer.PORT, studentName);
        client.setListener(this);
        client.connect();
    }

    // ── ExamClient.ClientListener callbacks ──

    @Override
    public void onConnected(String welcomeMessage) {
        SwingUtilities.invokeLater(() -> {
            networkStatusLabel.setText("🟢 Connected to Teacher");
            networkStatusLabel.setForeground(new Color(134, 239, 172));
        });
    }

    @Override
    public void onDisconnected(String reason) {
        SwingUtilities.invokeLater(() -> {
            networkStatusLabel.setText("🔴 Disconnected");
            networkStatusLabel.setForeground(new Color(252, 165, 165));
        });
    }

    @Override
    public void onLog(String message) {
        System.out.println("[STUDENT CLIENT] " + message);
    }

    /**
     * Called when teacher broadcasts a question.
     * Shows an answer popup on the student's screen.
     */
    @Override
    public void onQuestionReceived(String question,
                                   String optA, String optB,
                                   String optC, String optD,
                                   String correctOption) {
        SwingUtilities.invokeLater(() ->
            showQuestionPopup(question, optA, optB, optC, optD, correctOption)
        );
    }

    /** Question popup — student picks an answer and clicks Submit */
    private void showQuestionPopup(String question,
                                   String optA, String optB,
                                   String optC, String optD,
                                   String correctOption) {

        JDialog dialog = new JDialog(this, "📝 New Question from Teacher!", true);
        dialog.setSize(600, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.getContentPane().setBackground(new Color(15, 23, 42));

        // Question text at top
        JPanel qTop = new JPanel(new BorderLayout());
        qTop.setBackground(new Color(30, 58, 138));
        qTop.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel qText = new JLabel("<html><body style='width:520px'>" + question + "</body></html>");
        qText.setFont(new Font("Segoe UI", Font.BOLD, 17));
        qText.setForeground(Color.WHITE);
        qTop.add(qText);
        dialog.add(qTop, BorderLayout.NORTH);

        // Options
        JPanel optPanel = new JPanel(new GridLayout(4, 1, 0, 10));
        optPanel.setBackground(new Color(15, 23, 42));
        optPanel.setBorder(BorderFactory.createEmptyBorder(16, 30, 10, 30));

        ButtonGroup bg  = new ButtonGroup();
        JRadioButton rA = makeOpt("A.  " + optA);
        JRadioButton rB = makeOpt("B.  " + optB);
        JRadioButton rC = makeOpt("C.  " + optC);
        JRadioButton rD = makeOpt("D.  " + optD);
        bg.add(rA); bg.add(rB); bg.add(rC); bg.add(rD);
        optPanel.add(rA); optPanel.add(rB); optPanel.add(rC); optPanel.add(rD);
        dialog.add(optPanel, BorderLayout.CENTER);

        // Submit button
        JPanel btnRow = new JPanel(new FlowLayout());
        btnRow.setBackground(new Color(15, 23, 42));
        JButton submitBtn = new JButton("✅  Submit Answer");
        submitBtn.setBackground(new Color(34, 197, 94));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        submitBtn.setFocusPainted(false);
        submitBtn.setPreferredSize(new Dimension(210, 42));

        submitBtn.addActionListener(e -> {
            String selected = rA.isSelected() ? "A"
                            : rB.isSelected() ? "B"
                            : rC.isSelected() ? "C"
                            : rD.isSelected() ? "D" : null;

            if (selected == null) {
                JOptionPane.showMessageDialog(dialog, "Please select an answer!"); return;
            }

            client.submitAnswer(selected);

            boolean correct = selected.equalsIgnoreCase(correctOption);
            answeredCount++;
            historyModel.addRow(new Object[]{
                answeredCount,
                question.length() > 50 ? question.substring(0, 50) + "…" : question,
                selected,
                correct ? "✅ Correct" : "❌ Wrong"
            });

            String msg = correct ? "✅ Correct! Well done!" : "❌ Wrong. Correct answer was: " + correctOption;
            JOptionPane.showMessageDialog(dialog, msg, "Result",
                correct ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
            dialog.dispose();
        });

        btnRow.add(submitBtn);
        dialog.add(btnRow, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private JRadioButton makeOpt(String text) {
        JRadioButton rb = new JRadioButton(text);
        rb.setForeground(Color.WHITE);
        rb.setBackground(new Color(30, 41, 59));
        rb.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        rb.setOpaque(true);
        rb.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(59, 130, 246)),
            BorderFactory.createEmptyBorder(7, 12, 7, 12)
        ));
        return rb;
    }

    // ── Original methods (unchanged) ──

    private void designTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font("Inter", Font.ITALIC, 15));
        table.setGridColor(Color.LIGHT_GRAY);
        table.getTableHeader().setFont(new Font("Raleway Bold", Font.BOLD, 15));
        table.getTableHeader().setBackground(new Color(44, 62, 80));
        table.getTableHeader().setForeground(Color.WHITE);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        table.setDefaultRenderer(Object.class, center);
    }

    private void loadExams() {
        try {
            Connection con = DBConnection.getConnection();
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM exams");
            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Exam ID");
            model.addColumn("Exam Name");
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt("id"), rs.getString("exam_name")});
            }
            examTable.setModel(model);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private ImageIcon loadImage(String path, int w, int h) {
        try {
            ImageIcon icon = new ImageIcon(path);
            Image img = icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } catch (Exception e) { return new ImageIcon(); }
    }
}
