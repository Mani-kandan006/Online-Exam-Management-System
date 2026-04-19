import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static Connection getConnection() {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            String url = "jdbc:mysql://localhost:3306/online_proctoring?useSSL=false&allowPublicKeyRetrieval=true";
            String user = "root";
            String pass = "mani";

            Connection con = DriverManager.getConnection(url, user, pass);

            System.out.println("DB Connected Successfully ✅");

            return con;

        } catch (Exception e) {
            System.out.println("DB Connection Failed ❌");
            e.printStackTrace();
            return null;
        }
    }
}