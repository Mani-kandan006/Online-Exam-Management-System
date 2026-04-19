import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class RegisterPage extends JFrame {

    TextField nameField, emailField;
    PasswordFieldWithToggle passwordField;
    JComboBox<String> roleBox;

    public RegisterPage() {

        setTitle("Student Registration");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = screen.width;
        int screenHeight = screen.height;

        setSize(screenWidth, screenHeight);
        setLocation(0, 0);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        JLabel background = new JLabel(loadImage(
                "D:/OnlineExaminationSystem/src/Images/Regbg.jpeg",
                screenWidth,
                screenHeight
        ));
        background.setBounds(0, 0, screenWidth, screenHeight);
        background.setLayout(null);
        add(background);

        int cardWidth = 380;
        int cardHeight = 480;

        int centerX = (screenWidth - cardWidth) / 2 + 350;
        int centerY = (screenHeight - cardHeight) / 2;

        JPanel card = new JPanel(null);
        card.setBounds(centerX, centerY, cardWidth, cardHeight);
        card.setBackground(new Color(0, 0, 0, 170));
        background.add(card);

        JLabel title = new JLabel("STUDENT REGISTRATION", SwingConstants.CENTER);
        title.setFont(new Font("Raleway Bold", Font.BOLD, 24));
        title.setForeground(new Color(37,99,235));
        title.setBounds(15, 40, 350, 40);
        card.add(title);

        JLabel nameLabel = createLabel("Name:", 60, 110);
        card.add(nameLabel);

        nameField = new TextField(30);
        nameField.setBounds(60, 150, 240, 35);
        card.add(nameField);

        JLabel emailLabel = createLabel("Email:", 60, 190);
        card.add(emailLabel);

        emailField = new TextField(20);
        emailField.setBounds(60, 230, 240, 35);
        card.add(emailField);

        JLabel passLabel = createLabel("Password:", 60, 270);
        card.add(passLabel);

        passwordField = new PasswordFieldWithToggle(
                "D:/OnlineExaminationSystem/src/Images/lock.png",
                "D:/OnlineExaminationSystem/src/Images/eye.png"
        );
        passwordField.setBounds(60, 310, 240, 35);
        card.add(passwordField);

        JLabel roleLabel = createLabel("Role:", 60, 340);
        card.add(roleLabel);

        String roles[] = {"student", "admin"};

        roleBox = new JComboBox<>(roles);
        roleBox.setBounds(60, 370, 240, 35);
        roleBox.setFont(new Font("Lato", Font.BOLD, 14));
        card.add(roleBox);

        Button registerBtn = new Button("Register");
        registerBtn.setFont(new Font("Nunito", Font.BOLD, 15));
        registerBtn.setBounds(60, 420, 100, 40);
        registerBtn.setBackground(new Color(139, 92, 246));
        registerBtn.setForeground(Color.WHITE);
        card.add(registerBtn);

        Button backBtn = new Button("Sign In");
        backBtn.setFont(new Font("Nunito", Font.BOLD, 15));
        backBtn.setBounds(200, 420, 100, 40);
        backBtn.setBackground(new Color(236, 72, 153));
        backBtn.setForeground(Color.WHITE);
        card.add(backBtn);

        registerBtn.addActionListener(this::registerStudent);

        backBtn.addActionListener(e -> {
            new LoginPage();
            dispose();
        });

        setVisible(true);
    }

    private ImageIcon loadImage(String path, int w, int h) {
        try {
            ImageIcon icon = new ImageIcon(path);
            Image img = icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } catch (Exception e) {
            return new ImageIcon();
        }
    }

    public JLabel createLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(255, 255, 255));
        label.setFont(new Font("Lato", Font.ITALIC, 15));
        label.setBounds(x, y, 100, 30);
        return label;
    }

    private void registerStudent(ActionEvent e) {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();
        String role = roleBox.getSelectedItem().toString();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "* Name is required");
            nameField.requestFocus();
            return;
        }

        if (!name.matches("[a-zA-Z ]+")) {
            JOptionPane.showMessageDialog(this, "*Name must contain only letters");
            nameField.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "*Email is required");
            emailField.requestFocus();
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            JOptionPane.showMessageDialog(this, "*Invalid Email Format");
            emailField.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "* Set a password");
            passwordField.requestFocus();
            return;
        }

        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "*Password must be at least 6 characters");
            passwordField.requestFocus();
            return;
        }

        if (!password.matches("^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&]).+$")) {
            JOptionPane.showMessageDialog(this,
                    "*Password must contain letters, numbers and symbols");
            passwordField.requestFocus();
            return;
        }

        try {

            Connection con = DBConnection.getConnection();

            String query = "INSERT INTO users (name,email,password,role) VALUES (?,?,?,?)";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setString(4, role);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Registration Successful!");

            new LoginPage();
            dispose();

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}

/* PASSWORD FIELD WITH EYE TOGGLE */

class PasswordFieldWithToggle extends JPanel {

    JPasswordField field = new JPasswordField();
    boolean visible = false;
    int radius = 30;

    public PasswordFieldWithToggle(String lockIcon, String eyeIcon) {

        setLayout(new BorderLayout(5,0));
        setOpaque(false);

        ImageIcon lock = new ImageIcon(lockIcon);
        Image lockImg = lock.getImage().getScaledInstance(20,20,Image.SCALE_SMOOTH);
        JLabel icon = new JLabel(new ImageIcon(lockImg));
        icon.setBorder(BorderFactory.createEmptyBorder(0,10,0,10));

        field.setBorder(null);
        field.setOpaque(false);
        field.setEchoChar('●');

        ImageIcon eye = new ImageIcon(eyeIcon);
        Image eyeImg = eye.getImage().getScaledInstance(20,20,Image.SCALE_SMOOTH);

        JButton toggle = new JButton(new ImageIcon(eyeImg));
        toggle.setBorder(null);
        toggle.setContentAreaFilled(false);

        toggle.addActionListener(e -> {
            visible = !visible;
            field.setEchoChar(visible ? (char)0 : '●');
        });

        add(icon, BorderLayout.WEST);
        add(field, BorderLayout.CENTER);
        add(toggle, BorderLayout.EAST);
    }

    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0,0,getWidth(),getHeight(),radius,radius);

        g2.setColor(Color.LIGHT_GRAY);
        g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,radius,radius);
    }

    public String getText() {
        return new String(field.getPassword());
    }

    public void requestFocus() {
        field.requestFocus();
    }
}