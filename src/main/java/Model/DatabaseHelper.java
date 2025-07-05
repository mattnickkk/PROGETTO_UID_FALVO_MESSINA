package Model;

import java.sql.*;
import java.util.Random;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper {
    private static final String DB_URL = "jdbc:mysql://metro.proxy.rlwy.net:33021/match4you";
    private static final String DB_USER = "root"; // Cambia con il tuo user
    private static final String DB_PASS = "iuoOkZHVEgpqtTIaORsXDZINzXqCArKd"; // Cambia con la tua password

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

    public static boolean insertUser(String username, String password, String zona) {
        String sql = "INSERT INTO utenti (username, password, zona) VALUES (?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, zona);
            pstmt.executeUpdate();
            return true;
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

    // Metodo per ottenere l'ID di un utente dal username
    public static int getUserId(String username) {
        String sql = "SELECT id FROM utenti WHERE username = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // Se non trova l'utente
    }

    // Metodo per inserire una nuova partita
    public static boolean insertPartita(Partita partita) {
        String sql = "INSERT INTO partite (zona, num_giocatori, durata, orario, luogo, prezzo_per_giocatore, creatore_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, partita.getZona());
            pstmt.setInt(2, partita.getNumGiocatori());
            pstmt.setInt(3, partita.getDurata());
            pstmt.setObject(4, partita.getOrario());
            pstmt.setString(5, partita.getLuogo());
            pstmt.setBigDecimal(6, partita.getPrezzoPerGiocatore());
            pstmt.setInt(7, partita.getCreatoreId());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Metodo per ottenere tutte le partite
    public static List<Partita> getAllPartite() {
        List<Partita> partite = new ArrayList<>();
        String sql = "SELECT p.*, u.username as creatore_username FROM partite p " +
                "JOIN utenti u ON p.creatore_id = u.id " +
                "ORDER BY p.orario ASC";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Partita partita = new Partita(
                        rs.getInt("id"),
                        rs.getString("zona"),
                        rs.getInt("num_giocatori"),
                        rs.getInt("durata"),
                        rs.getObject("orario", LocalDateTime.class),
                        rs.getString("luogo"),
                        rs.getBigDecimal("prezzo_per_giocatore"),
                        rs.getInt("creatore_id"),
                        rs.getString("creatore_username")
                );
                partite.add(partita);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return partite;
    }

    // Metodo per ottenere partite per zona
    public static List<Partita> getPartiteByZona(String zona) {
        List<Partita> partite = new ArrayList<>();
        String sql = "SELECT p.*, u.username as creatore_username FROM partite p " +
                "JOIN utenti u ON p.creatore_id = u.id " +
                "WHERE p.zona = ? " +
                "ORDER BY p.orario ASC";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, zona);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Partita partita = new Partita(
                        rs.getInt("id"),
                        rs.getString("zona"),
                        rs.getInt("num_giocatori"),
                        rs.getInt("durata"),
                        rs.getObject("orario", LocalDateTime.class),
                        rs.getString("luogo"),
                        rs.getBigDecimal("prezzo_per_giocatore"),
                        rs.getInt("creatore_id"),
                        rs.getString("creatore_username")
                );
                partite.add(partita);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return partite;
    }

    // Metodo per ottenere la zona dell'utente
    public static String getUserZona(String username) {
        String sql = "SELECT zona FROM utenti WHERE username = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("zona");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}