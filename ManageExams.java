import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ManageExams extends JFrame {

    JTextField examNameField;
    JTable examTable;
    int selectedExamId = -1;

    public ManageExams() {

        setTitle("Manage Exams");

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = screen.width;
        int screenHeight = screen.height;

        setSize(screenWidth,screenHeight);
        setLocation(0,0);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // BACKGROUND IMAGE
        JLabel background = new JLabel(loadImage(
                "D:/OnlineExaminationSystem/src/Images/MEbg.jpeg",
                screenWidth,
                screenHeight
        ));

        background.setLayout(null);
        add(background);

        // TRANSPARENT CARD
        JPanel card = new JPanel(null);
        card.setBounds((screenWidth-800)/2,(screenHeight-600)/2,800,600);
        card.setBackground(new Color(0,0,0,170));
        background.add(card);

        // TITLE
        JLabel title = new JLabel("EXAM MANAGEMENT",SwingConstants.CENTER);
        title.setBounds(200,20,400,40);
        title.setFont(new Font("Raleway Bold",Font.BOLD,26));
        title.setForeground(new Color(37,99,235));
        card.add(title);

        JLabel nameLabel = new JLabel("Exam Name:");
        nameLabel.setFont(new Font("Lato", Font.BOLD, 15));
        nameLabel.setBounds(60,100,120,30);
        nameLabel.setForeground(Color.WHITE);
        card.add(nameLabel);

        examNameField = new TextField(30);
        examNameField.setBounds(180,100,250,35);
        card.add(examNameField);

        // BUTTONS
        Button addBtn = new Button("Add");
        addBtn.setFont(new Font("Nunito", Font.BOLD, 15));
        addBtn.setBounds(470,95,120,40);
        addBtn.setBackground(new Color(144, 238, 144));
        addBtn.setForeground(new Color(255, 255, 255));
        card.add(addBtn);

        Button updateBtn = new Button("Update");
        updateBtn.setFont(new Font("Nunito", Font.BOLD, 15));
        updateBtn.setBounds(610,95,120,40);
        updateBtn.setBackground(new Color(135, 206, 250));
        updateBtn.setForeground(new Color(255, 255, 255));
        card.add(updateBtn);

        Button deleteBtn = new Button("Delete");
        deleteBtn.setFont(new Font("Nunito", Font.BOLD, 15));
        deleteBtn.setBounds(470,150,120,40);
        deleteBtn.setBackground(new Color(250, 128, 114));
        deleteBtn.setForeground(new Color(255, 255, 255));
        card.add(deleteBtn);

        Button manageQuestionBtn = new Button("Manage Questions");
        manageQuestionBtn.setFont(new Font("Nunito", Font.BOLD, 15));
        manageQuestionBtn.setBounds(610,150,160,40);
        manageQuestionBtn.setBackground(new Color(70, 130, 180));
        manageQuestionBtn.setForeground(new Color(255, 255, 255));
        card.add(manageQuestionBtn);

        // TABLE
        examTable = new JTable();
        examTable.setFont(new Font("Inter", Font.ITALIC, 14));
        JScrollPane scroll = new JScrollPane(examTable);
        scroll.setBounds(60,220,700,320);
        card.add(scroll);

        loadExams();

        // TABLE CLICK
        examTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {

                int row = examTable.getSelectedRow();

                selectedExamId = (int) examTable.getValueAt(row,0);

                examNameField.setText(
                        examTable.getValueAt(row,1).toString()
                );
            }
        });

        // ADD EXAM
        addBtn.addActionListener(e -> {

            if(examNameField.getText().trim().isEmpty()){
                JOptionPane.showMessageDialog(this,"Please enter exam name");
                return;
            }

            try {

                Connection con = DBConnection.getConnection();

                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO exams (exam_name) VALUES (?)"
                );

                ps.setString(1, examNameField.getText());

                ps.executeUpdate();

                JOptionPane.showMessageDialog(this,"Exam Added!");

                examNameField.setText("");

                loadExams();

            } catch(Exception ex){
                ex.printStackTrace();
            }

        });

        // UPDATE EXAM
        updateBtn.addActionListener(e -> {

            if(selectedExamId == -1){
                JOptionPane.showMessageDialog(this,"Please select exam to update");
                return;
            }

            if(examNameField.getText().trim().isEmpty()){
                JOptionPane.showMessageDialog(this,"Exam name cannot be empty");
                return;
            }

            try {

                Connection con = DBConnection.getConnection();

                PreparedStatement ps = con.prepareStatement(
                        "UPDATE exams SET exam_name=? WHERE id=?"
                );

                ps.setString(1, examNameField.getText());
                ps.setInt(2, selectedExamId);

                ps.executeUpdate();

                JOptionPane.showMessageDialog(this,"Exam Updated!");

                examNameField.setText("");
                selectedExamId = -1;

                loadExams();

            } catch(Exception ex){
                ex.printStackTrace();
            }

        });

        // DELETE EXAM
        deleteBtn.addActionListener(e -> {

            if(selectedExamId == -1){
                JOptionPane.showMessageDialog(this,"Please select exam to delete");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete this exam?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            if(confirm != JOptionPane.YES_OPTION) return;

            try {

                Connection con = DBConnection.getConnection();

                PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM exams WHERE id=?"
                );

                ps.setInt(1, selectedExamId);

                ps.executeUpdate();

                JOptionPane.showMessageDialog(this,"Exam Deleted!");

                examNameField.setText("");
                selectedExamId = -1;

                loadExams();

            } catch(Exception ex){
                ex.printStackTrace();
            }

        });

        // MANAGE QUESTIONS
        manageQuestionBtn.addActionListener(e -> {
            new ManageQuestions();
        });

        setVisible(true);
    }

    // LOAD EXAMS
    private void loadExams() {

        try {

            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery("SELECT * FROM exams");

            DefaultTableModel model = new DefaultTableModel();

            model.addColumn("ID");
            model.addColumn("Exam Name");

            while(rs.next()) {

                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("exam_name")
                });

            }

            examTable.setModel(model);

        } catch(Exception e){
            e.printStackTrace();
        }
    }

    // IMAGE LOADER
    private ImageIcon loadImage(String path,int w,int h){

        try{

            ImageIcon icon = new ImageIcon(path);

            Image img = icon.getImage().getScaledInstance(
                    w,h,Image.SCALE_SMOOTH
            );

            return new ImageIcon(img);

        }catch(Exception e){
            return new ImageIcon();
        }
    }
}