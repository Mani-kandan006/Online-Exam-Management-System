import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ManageQuestions extends JFrame {

    JComboBox<String> examCombo;
    JTextArea questionArea;
    TextField aField, bField, cField, dField;
    JComboBox<String> correctCombo;
    JTable questionTable;

    int selectedQuestionId = -1;

    public ManageQuestions() {

        setTitle("Manage Questions");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = screen.width;
        int screenHeight = screen.height;

        setSize(screenWidth, screenHeight);
        setLocation(0, 0);

        // BACKGROUND IMAGE
        JLabel background = new JLabel(loadImage(
                "D:/OnlineExaminationSystem/src/Images/MQbg.jpeg",
                screenWidth,
                screenHeight
        ));
        background.setLayout(null);
        add(background);

        // TRANSPARENT CARD
        TransparentPanel card = new TransparentPanel(new Color(0,0,0,150));
        card.setLayout(null);
        card.setBounds(
                (screenWidth - 950) / 2,
                (screenHeight - 620) / 2,
                950,
                620
        );

        background.add(card);

        // TITLE
        JLabel title = new JLabel("MANAGE QUESTIONS", SwingConstants.CENTER);
        title.setFont(new Font("Raleway Bold", Font.BOLD, 26));
        title.setForeground(new Color(37,99,235));
        title.setBounds(250, 20, 450, 40);
        card.add(title);

        // SELECT EXAM
        JLabel examLabel = new JLabel("Select Exam:");
        examLabel.setFont(new Font("Lato", Font.BOLD, 14));
        examLabel.setForeground(Color.WHITE);
        examLabel.setBounds(50, 90, 120, 30);
        card.add(examLabel);

        examCombo = new JComboBox<>();
        examCombo.setFont(new Font("Inter", Font.BOLD, 14));
        examCombo.setBounds(160, 90, 300, 35);
        card.add(examCombo);

        loadExamsToCombo();

        examCombo.addActionListener(e -> {
            if(examCombo.getSelectedIndex() != 0){
                loadQuestions();
            }
        });

        // QUESTION AREA
        JLabel qLabel = new JLabel("Question:");
        qLabel.setFont(new Font("Lato", Font.BOLD, 14));
        qLabel.setForeground(Color.WHITE);
        qLabel.setBounds(50, 140, 120, 30);
        card.add(qLabel);

        questionArea = new JTextArea();
        questionArea.setFont(new Font("Inter", Font.BOLD, 14));
        JScrollPane qScroll = new JScrollPane(questionArea);
        qScroll.setBounds(160, 140, 350, 80);
        card.add(qScroll);

        // OPTIONS
        aField = new TextField(30);
        aField.setFont(new Font("Inter", Font.ITALIC, 12));
        aField.setBounds(160, 240, 350, 30);
        card.add(aField);

        bField = new TextField(30);
        bField.setFont(new Font("Inter", Font.ITALIC, 12));
        bField.setBounds(160, 280, 350, 30);
        card.add(bField);

        cField = new TextField(30);
        cField.setFont(new Font("Inter", Font.ITALIC, 12));
        cField.setBounds(160, 320, 350, 30);
        card.add(cField);

        dField = new TextField(30);
        dField.setFont(new Font("Inter", Font.ITALIC, 12));
        dField.setBounds(160, 360, 350, 30);
        card.add(dField);

        // CORRECT OPTION
        JLabel correctLabel = new JLabel("Correct:");
        correctLabel.setFont(new Font("Lato", Font.ITALIC, 14));
        correctLabel.setForeground(Color.WHITE);
        correctLabel.setBounds(50, 410, 120, 30);
        card.add(correctLabel);

        correctCombo = new JComboBox<>(new String[]{"A", "B", "C", "D"});
        correctCombo.setFont(new Font("Inter", Font.ITALIC, 14));
        correctCombo.setBounds(160, 410, 100, 30);
        card.add(correctCombo);

        // BUTTONS
        Button addBtn = new Button("Add");
        addBtn.setFont(new Font("Nunito", Font.BOLD, 15));
        addBtn.setBounds(560, 180, 160, 45);
        addBtn.setBackground(new Color(99,102,241));
        addBtn.setForeground(new Color(255, 255, 255));
        card.add(addBtn);

        Button updateBtn = new Button("Update");
        updateBtn.setFont(new Font("Nunito", Font.BOLD, 15));
        updateBtn.setBounds(560, 250, 160, 45);
        updateBtn.setBackground(new Color(0, 102, 204));
        updateBtn.setForeground(new Color(255, 255, 255));
        card.add(updateBtn);

        Button deleteBtn = new Button("Delete");
        deleteBtn.setFont(new Font("Nunito", Font.BOLD, 15));
        deleteBtn.setBounds(560, 320, 160, 45);
        deleteBtn.setBackground(new Color(233, 150, 122));
        deleteBtn.setForeground(new Color(255, 255, 255));
        card.add(deleteBtn);

        // TABLE
        questionTable = new JTable();
        questionTable.setFont(new Font("Inter", Font.ITALIC, 12));
        JScrollPane scroll = new JScrollPane(questionTable);
        scroll.setBounds(50, 470, 850, 120);
        card.add(scroll);

        // BUTTON ACTIONS
        addBtn.addActionListener(e -> addQuestion());
        updateBtn.addActionListener(e -> updateQuestion());
        deleteBtn.addActionListener(e -> deleteQuestion());

        // TABLE CLICK
        questionTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {

                int row = questionTable.getSelectedRow();

                selectedQuestionId = (int) questionTable.getValueAt(row, 0);

                questionArea.setText(questionTable.getValueAt(row, 1).toString());
                aField.setText(questionTable.getValueAt(row, 2).toString());
                bField.setText(questionTable.getValueAt(row, 3).toString());
                cField.setText(questionTable.getValueAt(row, 4).toString());
                dField.setText(questionTable.getValueAt(row, 5).toString());

                correctCombo.setSelectedItem(
                        questionTable.getValueAt(row, 6).toString()
                );
            }
        });

        setVisible(true);
    }

    // LOAD EXAMS
    private void loadExamsToCombo(){

        try{

            examCombo.addItem("-- Select Exam --"); // default option

            Connection con = DBConnection.getConnection();

            ResultSet rs = con.createStatement()
                    .executeQuery("SELECT * FROM exams");

            while(rs.next()){

                examCombo.addItem(
                        rs.getInt("id")+" - "+rs.getString("exam_name")
                );
            }

        }catch(Exception e){
            e.printStackTrace();
        }
    }
    private int getSelectedExamId(){

        if(examCombo.getSelectedIndex()==0){
            return -1;
        }

        String selected = examCombo.getSelectedItem().toString();
        return Integer.parseInt(selected.split(" - ")[0]);
    }
    private boolean validateFields() {

        // Check exam selection
        if (examCombo.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Please select an exam");
            return false;
        }

        // Check question
        if (questionArea.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Question cannot be empty");
            return false;
        }

        // Check options
        if (aField.getText().trim().isEmpty() ||
                bField.getText().trim().isEmpty() ||
                cField.getText().trim().isEmpty() ||
                dField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this, "All options must be filled");
            return false;
        }

        return true;
    }



    //  LOAD QUESTIONS
    private void loadQuestions(){

        try{

            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM questions WHERE exam_id=?"
            );

            ps.setInt(1,getSelectedExamId());

            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = new DefaultTableModel();

            model.addColumn("ID");
            model.addColumn("Question");
            model.addColumn("A");
            model.addColumn("B");
            model.addColumn("C");
            model.addColumn("D");
            model.addColumn("Correct");

            while(rs.next()){

                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("question_text"),
                        rs.getString("option_a"),
                        rs.getString("option_b"),
                        rs.getString("option_c"),
                        rs.getString("option_d"),
                        rs.getString("correct_option")
                });
            }

            questionTable.setModel(model);

        }catch(Exception e){
            e.printStackTrace();
        }
    }

    // ADD QUESTION
    private void addQuestion(){

        if(!validateFields()) return;

        try{

            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO questions VALUES(NULL,?,?,?,?,?,?,?)"
            );

            ps.setInt(1,getSelectedExamId());
            ps.setString(2,questionArea.getText());
            ps.setString(3,aField.getText());
            ps.setString(4,bField.getText());
            ps.setString(5,cField.getText());
            ps.setString(6,dField.getText());
            ps.setString(7,correctCombo.getSelectedItem().toString());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,"Question Added Successfully");

            clearFields();
            loadQuestions();

        }catch(Exception e){
            JOptionPane.showMessageDialog(this,"Error: "+e.getMessage());
        }
    }
    // UPDATE QUESTION
    private void updateQuestion(){

        if(selectedQuestionId==-1){
            JOptionPane.showMessageDialog(this,"Please select a question to update");
            return;
        }

        if(!validateFields()) return;

        try{

            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                    "UPDATE questions SET question_text=?, option_a=?, option_b=?, option_c=?, option_d=?, correct_option=? WHERE id=?"
            );

            ps.setString(1,questionArea.getText());
            ps.setString(2,aField.getText());
            ps.setString(3,bField.getText());
            ps.setString(4,cField.getText());
            ps.setString(5,dField.getText());
            ps.setString(6,correctCombo.getSelectedItem().toString());
            ps.setInt(7,selectedQuestionId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,"Question Updated Successfully");

            clearFields();
            loadQuestions();

        }catch(Exception e){
            JOptionPane.showMessageDialog(this,"Error: "+e.getMessage());
        }
    }

    // DELETE QUESTION
    private void deleteQuestion(){

        if(selectedQuestionId==-1){
            JOptionPane.showMessageDialog(this,"Please select a question to delete");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure delete this question?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if(confirm!=JOptionPane.YES_OPTION) return;

        try{

            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM questions WHERE id=?"
            );

            ps.setInt(1,selectedQuestionId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,"Question Deleted");

            clearFields();
            loadQuestions();

        }catch(Exception e){
            JOptionPane.showMessageDialog(this,"Error: "+e.getMessage());
        }
    }
    private void clearFields(){

        questionArea.setText("");
        aField.setText("");
        bField.setText("");
        cField.setText("");
        dField.setText("");

        correctCombo.setSelectedIndex(0);

        selectedQuestionId = -1;
    }

    // IMAGE LOADER
    private ImageIcon loadImage(String path, int w, int h){

        try{

            ImageIcon icon = new ImageIcon(path);

            Image img = icon.getImage()
                    .getScaledInstance(w,h,Image.SCALE_SMOOTH);

            return new ImageIcon(img);

        }catch(Exception e){

            return new ImageIcon();
        }
    }

}

