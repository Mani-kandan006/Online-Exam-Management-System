import javax.swing.*;
import java.awt.*;

class TextField extends JTextField {

    private final int radius;

    public TextField(int radius){
        this.radius = radius;
        setOpaque(false);
    }

    protected void paintComponent(Graphics g){
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(getBackground());
        g2.fillRoundRect(0,0,getWidth(),getHeight(),radius,radius);
        super.paintComponent(g);
    }

    protected void paintBorder(Graphics g){
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(new Color(180,180,180));
        g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,radius,radius);
    }
}

class PasswordField extends JPasswordField {

    private final int radius;

    public PasswordField(int radius){
        this.radius = radius;
        setOpaque(false);
    }

    protected void paintComponent(Graphics g){
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(getBackground());
        g2.fillRoundRect(0,0,getWidth(),getHeight(),radius,radius);
        super.paintComponent(g);
    }

    protected void paintBorder(Graphics g){
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(new Color(180,180,180));
        g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,radius,radius);
    }
}
class Button extends JButton {

    public Button(String text) {
        super(text);
        setFocusPainted(false);
        setBorder(null);
        setContentAreaFilled(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.BOLD, 14));
    }

    protected void paintComponent(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 40, 40);

        super.paintComponent(g2);

        g2.dispose();
    }

}