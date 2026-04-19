import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class AdminDashboard extends JFrame implements ExamServer.ServerListener {

    JTable studentTable;

    // ── NEW live panels ──
    DefaultTableModel liveAnswersModel;
    DefaultTableModel connectedModel;
    JLabel statusLabel;
    JLabel connectedCountLabel;

    public AdminDashboard(int userId, String email) {

        setTitle("Admin / Teacher Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth  = screen.width;
        int screenHeight = screen.height;

        setSize(screenWidth, screenHeight);
        setLocation(0, 0);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout(0, 0));

        //  BACKGROUND PANEL
        JLabel background = new JLabel(loadImage(
                "D:/OnlineExaminationSystem/src/Images/ADbg.jpeg", screenWidth, screenHeight));
        background.setLayout(new BorderLayout());
        add(background);

        // ── Split: left = original card, right = live panel ──
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(screenWidth / 2 + 50);
        split.setDividerSize(4);
        split.setOpaque(false);
        background.add(split, BorderLayout.CENTER);

        //  LEFT — original dashboard
        JPanel leftWrap = new JPanel(new GridBagLayout());
        leftWrap.setOpaque(false);
        JPanel card = new JPanel(null);
        card.setBounds(60, 50, 900, 600);
        card.setPreferredSize(new Dimension(900, 600));
        card.setBackground(new Color(0, 0, 0, 170));
        leftWrap.add(card);

        // TITLE
        JLabel title = new JLabel("ADMIN DASHBOARD", SwingConstants.CENTER);
        title.setFont(new Font("Raleway Bold", Font.BOLD, 28));
        title.setForeground(new Color(37, 99, 235));
        title.setBounds(250, 20, 400, 40);
        card.add(title);

        // STUDENT TABLE
        JLabel studentLabel = new JLabel("Registered Students");
        studentLabel.setFont(new Font("Raleway Bold", Font.BOLD, 15));
        studentLabel.setForeground(Color.WHITE);
        studentLabel.setBounds(50, 90, 200, 25);
        card.add(studentLabel);

        studentTable = new JTable();
        studentTable.setFont(new Font("Inter", Font.ITALIC, 11));
        studentTable.setRowHeight(30);
        JScrollPane scroll = new JScrollPane(studentTable);
        scroll.setBounds(50, 120, 800, 280);
        card.add(scroll);

        // BUTTONS (original)
        Button manageExamBtn = new Button("Manage Exams");
        manageExamBtn.setFont(new Font("Nunito", Font.BOLD, 15));
        manageExamBtn.setBackground(new Color(99, 102, 241));
        manageExamBtn.setForeground(Color.WHITE);
        manageExamBtn.setBounds(150, 430, 170, 45);
        card.add(manageExamBtn);

        Button resultBtn = new Button("View Results");
        resultBtn.setFont(new Font("Nunito", Font.BOLD, 15));
        resultBtn.setBackground(new Color(20, 184, 166));
        resultBtn.setForeground(Color.WHITE);
        resultBtn.setBounds(370, 430, 170, 45);
        card.add(resultBtn);

        Button logoutBtn = new Button("Logout");
        logoutBtn.setFont(new Font("Nunito", Font.BOLD, 15));
        logoutBtn.setBackground(new Color(139, 92, 246));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBounds(590, 430, 170, 45);
        card.add(logoutBtn);

        manageExamBtn.addActionListener(e -> new ManageExams());
        resultBtn.addActionListener(e -> new ViewResults());
        logoutBtn.addActionListener(e -> { ExamServer.stopServer(); new LoginPage(); dispose(); });

        loadStudents();

        leftWrap.add(card);
        split.setLeftComponent(leftWrap);

        //  RIGHT — NEW live server panel
        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBackground(new Color(10, 18, 35, 220));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        split.setRightComponent(rightPanel);

        // Status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        statusBar.setBackground(new Color(20, 30, 55));
        statusLabel = new JLabel("⚙ Starting server...");
        statusLabel.setForeground(new Color(134, 239, 172));
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        connectedCountLabel = new JLabel("👥 0 students");
        connectedCountLabel.setForeground(new Color(147, 197, 253));
        connectedCountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        String myIP = getLocalIP();
        JLabel ipLabel = new JLabel(" Your IP: " + myIP + "  Port: " + ExamServer.PORT);
        ipLabel.setForeground(new Color(250, 204, 21));
        ipLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        Button copyBtn = new Button("Copy IP");
        copyBtn.setBackground(new Color(134, 239, 172));
        copyBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        copyBtn.setMargin(new Insets(2,6,2,6));
        copyBtn.addActionListener(e -> {
            java.awt.Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(new java.awt.datatransfer.StringSelection(myIP), null);
            JOptionPane.showMessageDialog(this, "IP copied: " + myIP + "\nShare this with your students!");
        });

        statusBar.add(statusLabel);
        statusBar.add(connectedCountLabel);
        statusBar.add(ipLabel);
        statusBar.add(copyBtn);
        rightPanel.add(statusBar, BorderLayout.NORTH);

        // ── Center: broadcast + live answers ──
        JPanel centerRight = new JPanel(new BorderLayout(8, 8));
        centerRight.setOpaque(false);
        rightPanel.add(centerRight, BorderLayout.CENTER);

        // ── Broadcast Panel ──
        JPanel broadcastPanel = new JPanel(null);
        broadcastPanel.setBackground(new Color(20, 32, 58));
        broadcastPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(59, 130, 246), 2),
            "  📡 Broadcast Question to All Students  ",
            0, 0, new Font("Segoe UI", Font.BOLD, 13), new Color(147, 197, 253)
        ));
        broadcastPanel.setPreferredSize(new Dimension(0, 240));

        // Question field
        JLabel qLbl = mkLabel("Question:"); qLbl.setBounds(10, 30, 90, 25); broadcastPanel.add(qLbl);
        TextField questionField = new TextField(30); styleField(questionField);
        questionField.setBounds(105, 30, 450, 30); broadcastPanel.add(questionField);

        // Option fields
        JLabel aLbl = mkLabel("A:"); aLbl.setBounds(10, 75, 20, 25); broadcastPanel.add(aLbl);
        TextField optA = new TextField(30); styleField(optA); optA.setBounds(35, 75, 200, 28); broadcastPanel.add(optA);

        JLabel bLbl = mkLabel("B:"); bLbl.setBounds(250, 75, 20, 25); broadcastPanel.add(bLbl);
        TextField optB = new TextField(30); styleField(optB); optB.setBounds(275, 75, 200, 28); broadcastPanel.add(optB);

        JLabel cLbl = mkLabel("C:"); cLbl.setBounds(10, 115, 20, 25); broadcastPanel.add(cLbl);
        TextField optC = new TextField(30); styleField(optC); optC.setBounds(35, 115, 200, 28); broadcastPanel.add(optC);

        JLabel dLbl = mkLabel("D:"); dLbl.setBounds(250, 115, 20, 25); broadcastPanel.add(dLbl);
        TextField optD = new TextField(30); styleField(optD); optD.setBounds(275, 115, 200, 28); broadcastPanel.add(optD);

        JLabel corrLbl = mkLabel("Correct Answer:"); corrLbl.setBounds(10, 157, 120, 25); broadcastPanel.add(corrLbl);
        JComboBox<String> correctCombo = new JComboBox<>(new String[]{"A","B","C","D"});
        correctCombo.setBounds(135, 157, 70, 28);
        correctCombo.setBackground(new Color(51, 65, 85));
        correctCombo.setForeground(Color.WHITE);
        broadcastPanel.add(correctCombo);

        Button broadcastBtn = new Button("📡  Broadcast to All Students");
        broadcastBtn.setBounds(230, 152, 280, 38);
        broadcastBtn.setBackground(new Color(37, 99, 235));
        broadcastBtn.setForeground(Color.WHITE);
        broadcastBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        broadcastBtn.setFocusPainted(false);
        broadcastBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        broadcastPanel.add(broadcastBtn);

        broadcastBtn.addActionListener(e -> {
            String q  = questionField.getText().trim();
            String a  = optA.getText().trim();
            String b  = optB.getText().trim();
            String c  = optC.getText().trim();
            String d  = optD.getText().trim();
            String cr = (String) correctCombo.getSelectedItem();

            if (q.isEmpty() || a.isEmpty() || b.isEmpty() || c.isEmpty() || d.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in the question and all 4 options!");
                return;
            }
            List<String> connected = ExamServer.getConnectedStudents();
            if (connected.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "No students connected yet!\n\nAsk students to:\n" +
                    "1. Open the app on their computer\n" +
                    "2. Enter your IP: " + getLocalIP() + "\n" +
                    "3. Login with their credentials",
                    "No Students Connected", JOptionPane.WARNING_MESSAGE);
                return;
            }
            ExamServer.broadcastQuestion(q, a, b, c, d, cr);
            statusLabel.setText("📡 Question sent to " + connected.size() + " student(s)");
        });

        centerRight.add(broadcastPanel, BorderLayout.NORTH);

        // ── Live Answers + Connected Students (split) ──
        JSplitPane bottomSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        bottomSplit.setOpaque(false);
        bottomSplit.setDividerLocation(160);
        bottomSplit.setDividerSize(4);
        centerRight.add(bottomSplit, BorderLayout.CENTER);

        // Connected students panel
        JPanel connPanel = new JPanel(new BorderLayout());
        connPanel.setBackground(new Color(15, 23, 42));
        connPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(34, 197, 94)),
            " 👨‍🎓 Online ", 0, 0,
            new Font("Segoe UI", Font.BOLD, 12), new Color(134, 239, 172)
        ));
        connectedModel = new DefaultTableModel(new String[]{"Student"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable connTable = new JTable(connectedModel);
        connTable.setBackground(new Color(15, 23, 42));
        connTable.setForeground(Color.WHITE);
        connTable.setRowHeight(26);
        connTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        connTable.getTableHeader().setBackground(new Color(20, 83, 45));
        connTable.getTableHeader().setForeground(Color.WHITE);
        connPanel.add(new JScrollPane(connTable));
        bottomSplit.setLeftComponent(connPanel);

        // Live answers table
        JPanel answersPanel = new JPanel(new BorderLayout());
        answersPanel.setBackground(new Color(15, 23, 42));
        answersPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(245, 158, 11)),
            " 📊 Live Student Answers ", 0, 0,
            new Font("Segoe UI", Font.BOLD, 12), new Color(253, 230, 138)
        ));

        liveAnswersModel = new DefaultTableModel(
            new String[]{"Student", "Question", "Answer", "Result", "Time"}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable answersTable = new JTable(liveAnswersModel);
        answersTable.setBackground(new Color(15, 23, 42));
        answersTable.setForeground(Color.WHITE);
        answersTable.setRowHeight(28);
        answersTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        answersTable.getTableHeader().setBackground(new Color(78, 52, 0));
        answersTable.getTableHeader().setForeground(Color.WHITE);
        answersTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        answersPanel.add(new JScrollPane(answersTable), BorderLayout.CENTER);

        Button clearBtn = new Button("Clear");
        clearBtn.setBackground(new Color(127, 29, 29));
        clearBtn.setForeground(Color.WHITE);
        clearBtn.addActionListener(e -> liveAnswersModel.setRowCount(0));
        answersPanel.add(clearBtn, BorderLayout.SOUTH);

        bottomSplit.setRightComponent(answersPanel);

        // ── Start Server ──
        ExamServer.setListener(this);
        ExamServer.startServer();

        setVisible(true);
    }

    // ── ExamServer.ServerListener callbacks ──

    @Override
    public void onStudentConnected(String studentName) {
        SwingUtilities.invokeLater(() -> {
            connectedModel.addRow(new Object[]{studentName});
            connectedCountLabel.setText("👥 " + connectedModel.getRowCount() + " students");
            statusLabel.setText("🟢 " + studentName + " joined!");
        });
    }

    @Override
    public void onStudentDisconnected(String studentName) {
        SwingUtilities.invokeLater(() -> {
            for (int i = 0; i < connectedModel.getRowCount(); i++) {
                if (connectedModel.getValueAt(i, 0).equals(studentName)) {
                    connectedModel.removeRow(i); break;
                }
            }
            connectedCountLabel.setText("👥 " + connectedModel.getRowCount() + " students");
        });
    }

    @Override
    public void onAnswerReceived(String studentName, String question, String answer, boolean correct) {
        SwingUtilities.invokeLater(() -> {
            String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
            liveAnswersModel.addRow(new Object[]{
                studentName,
                question.length() > 45 ? question.substring(0, 45) + "…" : question,
                answer,
                correct ? "✅ CORRECT" : "❌ WRONG",
                time
            });
        });
    }

    @Override
    public void onLog(String message) {
        SwingUtilities.invokeLater(() -> statusLabel.setText("🟢 " + message));
    }

    // ── Original helper methods (unchanged) ──

    private void loadStudents() {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT id,name,email FROM users WHERE role='student'"
            );
            ResultSet rs = ps.executeQuery();
            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("ID");
            model.addColumn("Name");
            model.addColumn("Email");
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"), rs.getString("name"), rs.getString("email")
                });
            }
            studentTable.setModel(model);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private ImageIcon loadImage(String path, int w, int h) {
        try {
            ImageIcon icon = new ImageIcon(path);
            Image img = icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } catch (Exception e) { return new ImageIcon(); }
    }

    private String getLocalIP() {
        try { return java.net.InetAddress.getLocalHost().getHostAddress(); }
        catch (Exception e) { return "127.0.0.1"; }
    }

    private JLabel mkLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(203, 213, 225));
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }

    private void styleField(JTextField f) {
        f.setBackground(new Color(51, 65, 85));
        f.setForeground(Color.WHITE);
        f.setCaretColor(Color.WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105)),
            BorderFactory.createEmptyBorder(3, 8, 3, 8)
        ));
    }

    @Override
    public void dispose() {
        ExamServer.stopServer();
        super.dispose();
    }
}

