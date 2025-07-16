package Model;

import java.sql.*;
import java.util.Random;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class DatabaseHelper {
    private static final String DB_URL = "jdbc:mysql://metro.proxy.rlwy.net:33021/match4you";
    private static final String DB_USER = "root"; // Cambia con il tuo user
    private static final String DB_PASS = "iuoOkZHVEgpqtTIaORsXDZINzXqCArKd"; // Cambia con la tua password


    public static boolean checkLogin(String username, String password) {
        String sql = "SELECT password FROM utenti WHERE username = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String hashedPassword = rs.getString("password");
                BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
                return encoder.matches(password, hashedPassword);
            } else {
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean insertUser(String username, String password, String zona, String nome, String cognome, java.sql.Date dataNascita, String telefono, String ruolo, String piedePreferito, String email) {
        String sql = "INSERT INTO utenti (username, password, zona, nome, cognome, data_nascita, telefono, ruolo, piede_preferito, email) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, zona);
            pstmt.setString(4, nome);
            pstmt.setString(5, cognome);
            pstmt.setDate(6, dataNascita);
            pstmt.setString(7, telefono);
            pstmt.setString(8, ruolo);
            pstmt.setString(9, piedePreferito);
            pstmt.setString(10, email);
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
    public static int insertPartita(Partita partita) {
        String sql = "INSERT INTO partite (zona, num_giocatori, durata, orario, luogo, prezzo_per_giocatore, creatore_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, partita.getZona());
            pstmt.setInt(2, partita.getNumGiocatori());
            pstmt.setInt(3, partita.getDurata());
            pstmt.setObject(4, partita.getOrario());
            pstmt.setString(5, partita.getLuogo());
            pstmt.setBigDecimal(6, partita.getPrezzoPerGiocatore());
            pstmt.setInt(7, partita.getCreatoreId());
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                return -1;
            }
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    return -1;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    // Metodo per ottenere tutte le partite (solo future) - OTTIMIZZATO
    public static List<Partita> getAllPartite() {
        List<Partita> partite = new ArrayList<>();
        String sql = "SELECT p.*, u.username as creatore_username, " +
                "(SELECT COUNT(*) FROM prenotazioni WHERE partita_id = p.id) as num_prenotazioni " +
                "FROM partite p " +
                "JOIN utenti u ON p.creatore_id = u.id " +
                "WHERE p.orario > CURRENT_TIMESTAMP " +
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
                // Usa il numero di prenotazioni già calcolato dalla query
                int numPrenotazioni = rs.getInt("num_prenotazioni");
                partita.setNumPrenotazioni(numPrenotazioni);
                partite.add(partita);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return partite;
    }

    // Metodo per ottenere partite per zona (solo future) - OTTIMIZZATO
    public static List<Partita> getPartiteByZona(String zona) {
        List<Partita> partite = new ArrayList<>();
        String sql = "SELECT p.*, u.username as creatore_username, " +
                "0 as num_prenotazioni " + // Temporaneamente disabilitato per test velocità
                "FROM partite p " +
                "JOIN utenti u ON p.creatore_id = u.id " +
                "WHERE p.zona = ? AND p.orario > CURRENT_TIMESTAMP " +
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
                // Usa il numero di prenotazioni già calcolato dalla query
                int numPrenotazioni = rs.getInt("num_prenotazioni");
                partita.setNumPrenotazioni(numPrenotazioni);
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

    // Metodo per ottenere il numero di prenotazioni per una partita
    public static int getNumPrenotazioni(int partitaId) {
        String sql = "SELECT COUNT(*) as num_prenotazioni FROM prenotazioni WHERE partita_id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, partitaId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("num_prenotazioni");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Metodo per verificare se un utente è già prenotato per una partita
    public static boolean isUserPrenotato(int userId, int partitaId) {
        String sql = "SELECT COUNT(*) as count FROM prenotazioni WHERE utente_id = ? AND partita_id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, partitaId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Metodo per aggiungere una prenotazione
    public static boolean addPrenotazione(int userId, int partitaId) {
        // Prima verifica se l'utente è già prenotato
        if (isUserPrenotato(userId, partitaId)) {
            return false; // Già prenotato
        }

        String sql = "INSERT INTO prenotazioni (utente_id, partita_id, data_prenotazione) VALUES (?, ?, NOW())";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, partitaId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Metodo per rimuovere una prenotazione
    public static boolean removePrenotazione(int userId, int partitaId) {
        String sql = "DELETE FROM prenotazioni WHERE utente_id = ? AND partita_id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, partitaId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Metodo per eliminare le partite scadute (forza l'eliminazione)
    public static int cleanExpiredPartite() {
        System.out.println("=== FORZATURA ELIMINAZIONE PARTITE SCADUTE ===");
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement()) {

            // 1. Trova tutte le partite scadute
            String selectSql = "SELECT id FROM partite WHERE orario < NOW()";
            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql);
                 ResultSet rs = selectStmt.executeQuery()) {
                while (rs.next()) {
                    int partitaId = rs.getInt("id");
                    // 2. Trova tutti gli utenti prenotati a questa partita
                    String utentiSql = "SELECT utente_id FROM prenotazioni WHERE partita_id = ?";
                    try (PreparedStatement utentiStmt = conn.prepareStatement(utentiSql)) {
                        utentiStmt.setInt(1, partitaId);
                        try (ResultSet utentiRs = utentiStmt.executeQuery()) {
                            while (utentiRs.next()) {
                                int utenteId = utentiRs.getInt("utente_id");
                                // 3. Incrementa il contatore partite_giocate
                                String updateSql = "UPDATE utenti SET partite_giocate = partite_giocate + 1 WHERE id = ?";
                                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                                    updateStmt.setInt(1, utenteId);
                                    updateStmt.executeUpdate();
                                }
                            }
                        }
                    }
                }
            }

            // 4. Elimina le partite scadute (logica originale)
            String deleteSql = "DELETE FROM partite WHERE orario < NOW()";
            System.out.println("Esecuzione SQL: " + deleteSql);

            int rowsAffected = stmt.executeUpdate(deleteSql);
            System.out.println("Partite eliminate dal database: " + rowsAffected);

            if (rowsAffected > 0) {
                System.out.println("SUCCESSO: Eliminate " + rowsAffected + " partite scadute dal database!");
            }

            return rowsAffected;
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERRORE nell'eliminazione delle partite scadute: " + e.getMessage());
            return 0;
        }
    }

    public static void deleteUserByUsername(String username) {
        String sql = "DELETE FROM utenti WHERE username = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static class User {
        public String username, nome, cognome, telefono, ruolo, piedePreferito, zona, email;
        public java.sql.Date dataNascita, dataIscrizione;
        public int partiteGiocate;
        public User(String username, String nome, String cognome, java.sql.Date dataNascita, String telefono, String ruolo, String piedePreferito, String zona, String email, java.sql.Date dataIscrizione, int partiteGiocate) {
            this.username = username;
            this.nome = nome;
            this.cognome = cognome;
            this.dataNascita = dataNascita;
            this.telefono = telefono;
            this.ruolo = ruolo;
            this.piedePreferito = piedePreferito;
            this.zona = zona;
            this.email = email;
            this.dataIscrizione = dataIscrizione;
            this.partiteGiocate = partiteGiocate;
        }
    }

    public static User getUserByUsername(String username) {
        String sql = "SELECT username, nome, cognome, data_nascita, telefono, ruolo, piede_preferito, zona, email, data_iscrizione, partite_giocate FROM utenti WHERE username = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getString("username"),
                        rs.getString("nome"),
                        rs.getString("cognome"),
                        rs.getDate("data_nascita"),
                        rs.getString("telefono"),
                        rs.getString("ruolo"),
                        rs.getString("piede_preferito"),
                        rs.getString("zona"),
                        rs.getString("email"),
                        rs.getDate("data_iscrizione"),
                        rs.getInt("partite_giocate")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static List<Partita> getPartitePrenotateByUser(int userId) {
        List<Partita> partite = new ArrayList<>();
        String sql = "SELECT p.*, u.username as creatore_username, (SELECT COUNT(*) FROM prenotazioni WHERE partita_id = p.id) as num_prenotazioni " +
                "FROM partite p " +
                "JOIN prenotazioni pr ON pr.partita_id = p.id " +
                "JOIN utenti u ON p.creatore_id = u.id " +
                "WHERE pr.utente_id = ? AND p.orario > CURRENT_TIMESTAMP " +
                "ORDER BY p.orario ASC";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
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
                int numPrenotazioni = rs.getInt("num_prenotazioni");
                partita.setNumPrenotazioni(numPrenotazioni);
                partite.add(partita);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return partite;
    }

    // Incrementa il campo partite_giocate per uno user dato lo username
    public static void incrementaPartiteGiocate(String username) {
        String sql = "UPDATE utenti SET partite_giocate = partite_giocate + 1 WHERE username = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Restituisce la classifica globale (tutti gli utenti ordinati per partite giocate)
    public static List<User> getGlobalLeaderboard() {
        List<User> leaderboard = new ArrayList<>();
        String sql = "SELECT username, nome, cognome, data_nascita, telefono, ruolo, piede_preferito, zona, email, data_iscrizione, partite_giocate FROM utenti ORDER BY partite_giocate DESC, username ASC";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                leaderboard.add(new User(
                        rs.getString("username"),
                        rs.getString("nome"),
                        rs.getString("cognome"),
                        rs.getDate("data_nascita"),
                        rs.getString("telefono"),
                        rs.getString("ruolo"),
                        rs.getString("piede_preferito"),
                        rs.getString("zona"),
                        rs.getString("email"),
                        rs.getDate("data_iscrizione"),
                        rs.getInt("partite_giocate")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return leaderboard;
    }

    // Restituisce la classifica locale per una zona
    public static List<User> getLocalLeaderboard(String zona) {
        List<User> leaderboard = new ArrayList<>();
        String sql = "SELECT username, nome, cognome, data_nascita, telefono, ruolo, piede_preferito, zona, email, data_iscrizione, partite_giocate FROM utenti WHERE zona = ? ORDER BY partite_giocate DESC, username ASC";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, zona);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    leaderboard.add(new User(
                            rs.getString("username"),
                            rs.getString("nome"),
                            rs.getString("cognome"),
                            rs.getDate("data_nascita"),
                            rs.getString("telefono"),
                            rs.getString("ruolo"),
                            rs.getString("piede_preferito"),
                            rs.getString("zona"),
                            rs.getString("email"),
                            rs.getDate("data_iscrizione"),
                            rs.getInt("partite_giocate")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return leaderboard;
    }

    // Elimina una partita dal database dato il suo id
    public static boolean deletePartita(int partitaId) {
        String sql = "DELETE FROM partite WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, partitaId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Aggiorna la zona di un utente dato lo username
    public static boolean updateUserZona(String username, String nuovaZona) {
        String sql = "UPDATE utenti SET zona = ? WHERE username = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nuovaZona);
            pstmt.setString(2, username);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}

