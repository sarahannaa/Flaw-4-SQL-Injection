import java.sql.*;

public class FinCoreSqliDemo {

    static Connection conn;

    public static void main(String[] args) throws Exception {
        conn = DriverManager.getConnection("jdbc:h2:mem:fincore", "sa", "");
        setupMockData();

        String[][] tests = {
            {"alice", "alice123"},
            {"alice", "wrongpass"},
            {"' OR '1'='1' -- ", "anything"},
            {"alice' -- ", "anything"}
        };

        System.out.println("=== VULNERABLE LOGIN ===");
        for (int i = 0; i < tests.length; i++) {
            boolean ok = vulnerableLogin(tests[i][0], tests[i][1]);
            System.out.println("Test " + (i + 1) + ": " + (ok ? "Login successful" : "Invalid username or password"));
        }

        System.out.println();
        System.out.println("=== SECURE LOGIN (PreparedStatement) ===");
        for (int i = 0; i < tests.length; i++) {
            boolean ok = safeLogin(tests[i][0], tests[i][1]);
            System.out.println("Test " + (i + 1) + ": " + (ok ? "Login successful" : "Invalid username or password"));
        }
    }

    // Local mock data only (dummy users)
    static void setupMockData() throws SQLException {
        Statement s = conn.createStatement();
        s.execute("CREATE TABLE users(id INT PRIMARY KEY, username VARCHAR(50), password VARCHAR(50), balance DECIMAL(10,2))");
        s.execute("INSERT INTO users VALUES (1,'alice','alice123',1500.00)");
        s.execute("INSERT INTO users VALUES (2,'bob','bob456',800.00)");
    }

    // VULNERABLE: user input concatenated into the SQL string
    static boolean vulnerableLogin(String username, String password) throws SQLException {
        String query = "SELECT * FROM users WHERE username = '" + username
                     + "' AND password = '" + password + "'";
        System.out.println("  [SQL executed] " + query);
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(query);
        return rs.next();
    }

    // SECURE: parameterised query using PreparedStatement
    static boolean safeLogin(String username, String password) throws SQLException {
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";
        PreparedStatement ps = conn.prepareStatement(query);
        ps.setString(1, username);
        ps.setString(2, password);
        ResultSet rs = ps.executeQuery();
        return rs.next();
    }
}
