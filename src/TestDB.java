import java.sql.DriverManager;

public class TestDB {
    public static void main(String[] args) throws Exception {
        var conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/ecommerce_db", "root", "Anish@2022"
        );
        System.out.println("Connected successfully!");
        conn.close();
    }
}
