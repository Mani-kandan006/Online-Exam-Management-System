import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ExamScreen extends JFrame {

    int studentId;
    int examId;

    JLabel questionLabel, timerLabel;
    JRadioButton optionA, optionB, optionC, optionD;
    JButton nextBtn, exitBtn;

    ButtonGroup group;

    java.util.List<Integer> questionIds = new ArrayList<>();
    Map<Integer, String> correctAnswers = new HashMap<>();
    Map<Integer, String> studentAnswers = new HashMap<>();

    int currentIndex = 0;
    int timeLeft = 30;
    Timer timer;

    public ExamScreen(int studentId, int examId) {

        this.studentId = studentId;
        this.examId = examId;

        setTitle("Exam Screen");

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = screen.width;
        int screenHeight = screen.height;

        setSize(screenWidth, screenHeight);
        setLocation(0,0);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // BACKGROUND IMAGE
        JLabel background = new JLabel(loadImage(
                "D:/OnlineExaminationSystem/src/Images/EXbg.jpeg",
                screenWidth,
                screenHeight
        ));

        background.setLayout(null);
        add(background);

        // TRANSPARENT CARD
        JPanel card = new JPanel(null);
        card.setBounds((screenWidth-900)/2,(screenHeight-550)/2,900,550);
        card.setBackground(new Color(30, 40, 60));
        background.add(card);

        // TIMER
        timerLabel = new JLabel("Time Left: 30");
        timerLabel.setFont(new Font("Orbitron", Font.BOLD, 20));
        timerLabel.setBounds(720,20,150,30);
        timerLabel.setForeground(new Color(0,255,120));
        card.add(timerLabel);

        // QUESTION
        questionLabel = new JLabel();
        questionLabel.setBounds(40,70,800,40);
        questionLabel.setForeground(Color.WHITE);
        questionLabel.setFont(new Font("Inter", Font.ITALIC, 18));
        card.add(questionLabel);

        // OPTIONS
        optionA = createOption();
        optionB = createOption();
        optionC = createOption();
        optionD = createOption();

        optionA.setBounds(80,140,700,35);
        optionB.setBounds(80,180,700,35);
        optionC.setBounds(80,220,700,35);
        optionD.setBounds(80,260,700,35);

        optionA.setFont(new Font("Roboto", Font.PLAIN, 16));
        optionB.setFont(new Font("Roboto", Font.PLAIN, 16));
        optionC.setFont(new Font("Roboto", Font.PLAIN, 16));
        optionD.setFont(new Font("Roboto", Font.PLAIN, 16));

        group = new ButtonGroup();
        group.add(optionA);
        group.add(optionB);
        group.add(optionC);
        group.add(optionD);

        card.add(optionA);
        card.add(optionB);
        card.add(optionC);
        card.add(optionD);

        // BUTTONS

        Button nextBtn = new Button("Next Question");
        nextBtn.setBackground(new Color(99,102,241));
        nextBtn.setForeground(new Color(255, 255, 255));
        nextBtn.setFont(new Font("Poppins", Font.BOLD, 16));
        nextBtn.setBounds(350,340,180,40);
        card.add(nextBtn);

        Button exitBtn = new Button("Exit");
        exitBtn.setBackground(new Color(236, 26, 87));
        exitBtn.setForeground(new Color(255, 255, 255));
        exitBtn.setFont(new Font("Poppins", Font.BOLD, 16));
        exitBtn.setBounds(350,400,180,40);
        card.add(exitBtn);

        loadQuestions();

        if (questionIds.isEmpty()) {
            JOptionPane.showMessageDialog(this,"No questions available for this exam!");
            dispose();
            return;
        }

        showQuestion();
        startTimer();

        nextBtn.addActionListener(this::nextQuestion);

        // EXIT BUTTON
        exitBtn.addActionListener(e -> {

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to exit the exam?",
                    "Exit Exam",
                    JOptionPane.YES_NO_OPTION
            );

            if(confirm == JOptionPane.YES_OPTION){

                if(timer != null) timer.stop();

                dispose();

                new StudentDashboard(studentId,"Student","user");
            }
        });

        setVisible(true);
    }

    // OPTION STYLE
    private JRadioButton createOption(){

        JRadioButton rb = new JRadioButton();
        rb.setFont(new Font("Nunito", Font.BOLD, 15));
        rb.setForeground(Color.WHITE);

        rb.setBackground(new Color(33, 47, 61));
        rb.setOpaque(true);

        rb.setFocusPainted(false);

        return rb;
    }


    // LOAD QUESTIONS
    private void loadQuestions() {

        try {

            Connection con = DBConnection.getConnection();

            String query = "SELECT id FROM questions WHERE exam_id=?";

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, examId);

            ResultSet rs = ps.executeQuery();

            while(rs.next()){
                questionIds.add(rs.getInt("id"));
            }

        } catch(Exception e){
            e.printStackTrace();
        }
    }

    // SHOW QUESTION
    private void showQuestion() {

        if(currentIndex >= questionIds.size()){
            submitExam();
            return;
        }

        timeLeft = 30;
        timerLabel.setText("Time Left: 30");
        timerLabel.setForeground(new Color(0,255,120));

        try {

            Connection con = DBConnection.getConnection();

            String query = "SELECT * FROM questions WHERE id=?";

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, questionIds.get(currentIndex));

            ResultSet rs = ps.executeQuery();

            if(rs.next()){

                questionLabel.setText("Q"+(currentIndex+1)+": "+rs.getString("question_text"));

                optionA.setText("A. "+rs.getString("option_a"));
                optionB.setText("B. "+rs.getString("option_b"));
                optionC.setText("C. "+rs.getString("option_c"));
                optionD.setText("D. "+rs.getString("option_d"));

                correctAnswers.put(
                        questionIds.get(currentIndex),
                        rs.getString("correct_option")
                );
            }

            group.clearSelection();

        } catch(Exception e){
            e.printStackTrace();
        }
    }

    // NEXT QUESTION
    private void nextQuestion(ActionEvent e) {

        String selected = "";

        if(optionA.isSelected()) selected = "A";
        else if(optionB.isSelected()) selected = "B";
        else if(optionC.isSelected()) selected = "C";
        else if(optionD.isSelected()) selected = "D";

        studentAnswers.put(questionIds.get(currentIndex),selected);

        currentIndex++;
        showQuestion();
    }

    // TIMER
    private void startTimer(){

        timer = new Timer(1000, e -> {

            timeLeft--;

            timerLabel.setText("Time Left: " + timeLeft);

            // WARNING COLOR
            if(timeLeft <= 10)
            {
                timerLabel.setForeground(new Color(177, 11, 58));
            }

            if(timeLeft <= 20 && timeLeft > 10)
            {
                timerLabel.setForeground(new Color(255, 112, 26));
            }

            if(timeLeft > 20)
            {
                timerLabel.setForeground(new Color(0,255,120));
            }

            // TIME FINISHED
            if(timeLeft <= 0)
            {
                studentAnswers.put(questionIds.get(currentIndex),"");

                currentIndex++;

                showQuestion();
            }

        });

        timer.start();
    }

    // SUBMIT EXAM
    private void submitExam(){

        if(timer != null) timer.stop();

        int score = 0;

        for(int qId : questionIds){

            String correct = correctAnswers.get(qId);
            String student = studentAnswers.get(qId);

            if(correct != null && correct.equals(student)){
                score++;
            }
        }

        try {

            Connection con = DBConnection.getConnection();

            String query = "INSERT INTO results(student_id,exam_id,score) VALUES(?,?,?)";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setInt(1,studentId);
            ps.setInt(2,examId);
            ps.setInt(3,score);

            ps.executeUpdate();

        } catch(Exception e){
            e.printStackTrace();
        }

        JOptionPane.showMessageDialog(this,
                "Exam Finished!\nYour Score: "+score+"/"+questionIds.size());

        dispose();

        new StudentDashboard(studentId,"Student","user");
    }

    // IMAGE LOADER
    private ImageIcon loadImage(String path,int w,int h){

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