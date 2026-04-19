import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ViewResults extends JFrame {

    JTable resultTable;

    public ViewResults() {

        setTitle("Student Results");

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = screen.width;
        int screenHeight = screen.height;

        setSize(screenWidth, screenHeight);
        setLocation(0,0);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // BACKGROUND IMAGE
        JLabel background = new JLabel(loadImage(
                "D:/OnlineExaminationSystem/src/Images/Rbg.jpeg",
                screenWidth,
                screenHeight
        ));

        background.setLayout(null);
        add(background);

        // TRANSPARENT CARD
        JPanel card = new JPanel(null);
        card.setBounds((screenWidth-800)/2,(screenHeight-550)/2,800,550);
        card.setBackground(new Color(0,0,0,170));
        background.add(card);

        // TITLE
        JLabel title = new JLabel("STUDENT RESULTS",SwingConstants.CENTER);
        title.setFont(new Font("Raleway Bold",Font.BOLD,28));
        title.setForeground(new Color(37,99,235));
        title.setBounds(200,20,400,40);
        card.add(title);

        // TABLE
        resultTable = new JTable();
        resultTable.setFont(new Font("Inter",Font.ITALIC,14));
        JScrollPane scroll = new JScrollPane(resultTable);
        scroll.setBounds(60,100,680,350);
        card.add(scroll);

        loadResults();

        setVisible(true);
    }

    // LOAD RESULTS
    private void loadResults() {

        try {

            Connection con = DBConnection.getConnection();

            String query =
                    "SELECT u.name, e.exam_name, r.score, " +
                            "(SELECT COUNT(*) FROM questions q WHERE q.exam_id = e.id) AS total_marks " +
                            "FROM results r " +
                            "JOIN users u ON r.student_id = u.id " +
                            "JOIN exams e ON r.exam_id = e.id " +
                            "ORDER BY r.score DESC";

            PreparedStatement ps = con.prepareStatement(query);
            ResultSet rs = ps.executeQuery();
            DefaultTableModel model = new DefaultTableModel();

            model.addColumn("Student Name");
            model.addColumn("Exam");
            model.addColumn("Marks");

            int rowIndex = 0;

            while (rs.next()) {

                int score = rs.getInt("score");
                int total = rs.getInt("total_marks");

                String name = rs.getString("name");

                if(rowIndex == 0){
                    name = "🥇 " + name;
                }
                else if(rowIndex == 1){
                    name = "🥈 " + name;
                }
                else if(rowIndex == 2){
                    name = "🥉 " + name;
                }

                model.addRow(new Object[]{
                        name,
                        rs.getString("exam_name"),
                        score + "/" + total
                });

                rowIndex++;
            }

            resultTable.setModel(model);
            // Table UI Design

            resultTable.setRowHeight(28);
            resultTable.setBackground(new Color(0,0,0,200));

            resultTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {

                @Override
                public Component getTableCellRendererComponent(
                        JTable table, Object value, boolean isSelected,
                        boolean hasFocus, int row, int column) {

                    Component c = super.getTableCellRendererComponent(
                            table, value, isSelected, hasFocus, row, column);

                    // 🥇 TOP 1 - GOLD
                    if(row == 0){
                        c.setForeground(new Color(255, 215, 0));
                        resultTable.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
                    }
                    // 🥈 TOP 2 - SILVER
                    else if(row == 1){
                        c.setForeground(new Color(191,193,194));
                        resultTable.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
                    }
                    // 🥉 TOP 3 - BRONZE
                    else if(row == 2){
                        c.setForeground(new Color(205, 127, 50));
                        resultTable.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
                    }
                    else {
                        // NORMAL ROWS
                        c.setForeground(Color.WHITE);
                        resultTable.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
                    }

                    // CENTER ALIGN
                    setHorizontalAlignment(JLabel.CENTER);

                    return c;
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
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