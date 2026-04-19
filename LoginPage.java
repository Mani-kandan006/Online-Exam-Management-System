import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginPage extends JFrame {

    JTextField emailField;
    PasswordFieldWithToggle passwordField;
    JTextField serverIPField;     // ← NEW: student enters teacher's IP here

    public LoginPage() {

        setTitle("Online Examination System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth  = screen.width;
        int screenHeight = screen.height;

        setSize(screenWidth, screenHeight);
        setLocation(0, 0);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        int cardWidth  = 400;
        int cardHeight = 500;

        // BACKGROUND
        JLabel background = new JLabel(loadImage(
                "D:/OnlineExaminationSystem/src/Images/Lbg.jpeg",
                screenWidth, screenHeight
        ));
        background.setBounds(0, 0, screenWidth, screenHeight);
        background.setLayout(null);
        add(background);

        int centerX = (screenWidth - cardWidth) / 2 + 350;
        int centerY = (screenHeight - cardHeight) / 2;

        JPanel card = new JPanel(null);
        card.setBounds(centerX, centerY, cardWidth, cardHeight);
        card.setBackground(new Color(0, 0, 0, 170));
        background.add(card);

        // TITLE
        JLabel title = new JLabel("ONLINE EXAM SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("Raleway Bold", Font.BOLD, 22));
        title.setForeground(new Color(37, 99, 235));
        title.setBounds(15, 25, 370, 35);
        card.add(title);

        // ── SERVER IP FIELD (NEW) ──
        JLabel ipNote = new JLabel("Server IP  (students only — leave blank if teacher)");
        ipNote.setFont(new Font("Lato", Font.ITALIC, 11));
        ipNote.setForeground(new Color(250, 204, 21));
        ipNote.setBounds(70, 68, 290, 18);
        card.add(ipNote);

        serverIPField = new JTextField("192.168.1.5");
        serverIPField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        serverIPField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(100, 120, 160)),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        serverIPField.setBackground(new Color(30, 40, 60));
        serverIPField.setForeground(Color.WHITE);
        serverIPField.setCaretColor(Color.WHITE);
        serverIPField.setBounds(70, 88, 260, 35);
        card.add(serverIPField);

        // EMAIL
        JLabel emailLabel = new JLabel("Email");
        emailLabel.setFont(new Font("Lato", Font.ITALIC, 15));
        emailLabel.setForeground(new Color(200, 200, 200));
        emailLabel.setBounds(70, 140, 200, 20);
        card.add(emailLabel);

        emailField = new IconTextField("D:/OnlineExaminationSystem/src/Images/Mail.png");
        emailField.setBounds(70, 165, 260, 40);
        card.add(emailField);

        // PASSWORD
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("Lato", Font.ITALIC, 15));
        passLabel.setForeground(new Color(200, 200, 200));
        passLabel.setBounds(70, 220, 200, 20);
        card.add(passLabel);

        passwordField = new PasswordFieldWithToggle(
                "D:/OnlineExaminationSystem/src/Images/Lock.png",
                "D:/OnlineExaminationSystem/src/Images/Eye.png"
        );
        passwordField.setBounds(70, 248, 260, 40);
        card.add(passwordField);

        // LOGIN BUTTON
        Button loginBtn = new Button("Login");
        loginBtn.setFont(new Font("Nunito", Font.BOLD, 15));
        loginBtn.setBounds(70, 310, 260, 42);
        loginBtn.setBackground(new Color(59, 130, 246));
        loginBtn.setForeground(Color.WHITE);
        card.add(loginBtn);

        // SIGNUP BUTTON
        Button registerBtn = new Button("Sign Up");
        registerBtn.setFont(new Font("Nunito", Font.BOLD, 15));
        registerBtn.setBounds(70, 368, 260, 35);
        registerBtn.setBackground(new Color(99, 102, 241));
        registerBtn.setForeground(Color.WHITE);
        card.add(registerBtn);

        registerBtn.addActionListener(e -> { new RegisterPage(); dispose(); });
        loginBtn.addActionListener(this::loginUser);

        setVisible(true);
    }

    private void loginUser(ActionEvent e) {

        String email    = emailField.getText().trim();
        String password = passwordField.getText().trim();
        String serverIP = serverIPField.getText().trim();

        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "*Enter Your Email"); return;
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            JOptionPane.showMessageDialog(this, "*Invalid Email Format"); return;
        }
        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "*Enter Password"); return;
        }

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT id, name, role FROM users WHERE email=? AND password=?"
            );
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int    userId   = rs.getInt("id");
                String userName = rs.getString("name");
                String role     = rs.getString("role");

                if ("admin".equalsIgnoreCase(role)) {
                    // ── TEACHER: open AdminDashboard — it starts the server ──
                    new AdminDashboard(userId, userName);

                } else if ("student".equalsIgnoreCase(role)) {
                    // ── STUDENT: pass serverIP so they can connect ──
                    if (serverIP.isEmpty()) {
                        JOptionPane.showMessageDialog(this,
                            "Students must enter the Teacher's Server IP!\n" +
                            "Ask your teacher for their IP address.");
                        return;
                    }
                    new StudentDashboard(userId, userName, serverIP);  // ← passes IP

                } else {
                    JOptionPane.showMessageDialog(this, "Unknown role: " + role);
                    return;
                }

                dispose();
                con.close();

            } else {
                JOptionPane.showMessageDialog(this, "Invalid Email or Password ❌");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private ImageIcon loadImage(String path, int w, int h) {
        try {
            ImageIcon icon = new ImageIcon(path);
            Image img = icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } catch (Exception e) { return new ImageIcon(); }
    }

    // ── Inner classes (identical to original) ──

    class PasswordFieldWithToggle extends JPanel {
        JPasswordField field;
        Image lockIcon, eyeIcon;
        JButton toggle;
        boolean visible = false;
        int radius = 30;

        public PasswordFieldWithToggle(String lockPath, String eyePath) {
            setLayout(new BorderLayout());
            setOpaque(false);
            lockIcon = new ImageIcon(lockPath).getImage().getScaledInstance(20,20,Image.SCALE_SMOOTH);
            eyeIcon  = new ImageIcon(eyePath).getImage().getScaledInstance(20,20,Image.SCALE_SMOOTH);
            field = new JPasswordField();
            field.setBorder(null);
            field.setOpaque(false);
            field.setEchoChar('●');
            field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            field.setBorder(BorderFactory.createEmptyBorder(5,40,5,35));
            toggle = new JButton(new ImageIcon(eyeIcon));
            toggle.setBorder(null);
            toggle.setContentAreaFilled(false);
            toggle.setFocusPainted(false);
            toggle.addActionListener(e -> { visible = !visible; field.setEchoChar(visible ? (char)0 : '●'); });
            add(field, BorderLayout.CENTER);
            add(toggle, BorderLayout.EAST);
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0,0,getWidth(),getHeight(),radius,radius);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,radius,radius);
            if (lockIcon != null) g.drawImage(lockIcon,10,(getHeight()-20)/2,20,20,null);
        }

        public String getText() { return new String(field.getPassword()); }
    }

    class IconTextField extends JTextField {
        Image icon;
        int radius = 30;

        public IconTextField(String iconPath) {
            icon = new ImageIcon(iconPath).getImage();
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(5,40,5,10));
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0,0,getWidth(),getHeight(),radius,radius);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,radius,radius);
            if (icon != null) g.drawImage(icon,10,(getHeight()-20)/2,20,20,null);
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginPage::new);
    }
}
