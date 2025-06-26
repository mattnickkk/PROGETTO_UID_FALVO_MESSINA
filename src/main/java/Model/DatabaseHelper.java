package Model;

import java.sql.*;
import java.util.Random;

public class DatabaseHelper {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/match4you";
    private static final String DB_USER = "root"; // Cambia con il tuo user
    private static final String DB_PASS = "ibarbo10"; // Cambia con la tua password

    // Inserisce n utenti random nella tabella utenti
    public static void populateRandomUsers(int n) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement()) {
            Random rand = new Random();
            for (int i = 1; i <= n; i++) {
                String user = "user" + i;
                String pass = "pass" + (rand.nextInt(9000) + 1000);
                stmt.executeUpdate("INSERT INTO utenti (username, password) VALUES ('" + user + "', '" + pass + "')");
            }
            System.out.println(n + " utenti random inseriti!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean checkLogin(String username, String password) {
        String sql = "SELECT * FROM utenti WHERE username = ? AND password = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean insertUser(String username, String password) {
        String sql = "INSERT INTO utenti (username, password) VALUES (?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}