package eus.sua.login.model;

import java.sql.*;
import java.util.*;

/** Acceso a la base de datos MySQL "nhibernate". */
public class Db {
    // CAMBIA estos tres valores por los de tu MySQL
    private static final String URL = "jdbc:mysql://localhost:3306/nhibernate";
    private static final String USER = "root";
    private static final String PASS = "Yugoslavia91";

    public record User(int id, String rol, String izena, int pasahitza) {}
    public record Stock(String izena, int kop, String unitatea, int min) {}
    public record Stat(String label, int value) {}

    private interface Mapper<T> { T map(ResultSet rs) throws SQLException; }

    private static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private static <T> List<T> query(String sql, Mapper<T> m) throws SQLException {
        try (Connection c = connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            List<T> list = new ArrayList<>();
            while (rs.next()) list.add(m.map(rs));
            return list;
        }
    }

    // ---------- Usuarios ----------

    public static List<User> users() throws SQLException {
        return query("SELECT id, rol, izena, pasahitza FROM erabiltzaileak ORDER BY rol, izena",
                r -> new User(r.getInt(1), r.getString(2), r.getString(3), r.getInt(4)));
    }

    /** Inserta un usuario nuevo. */
    public static void save(User u) throws SQLException {
        String sql = "INSERT INTO erabiltzaileak (rol, izena, pasahitza) VALUES (?, ?, ?)";
        try (Connection c = connect();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, u.rol());
            p.setString(2, u.izena());
            p.setInt(3, u.pasahitza());
            p.executeUpdate();
        }
    }

    /** Actualiza solo las columnas que han cambiado. */
    public static void update(int id, Map<String, Object> changes) throws SQLException {
        if (changes.isEmpty()) return;

        // Los nombres de columna salen del código, nunca de lo que escribe el usuario
        String sql = "UPDATE erabiltzaileak SET "
                + String.join(" = ?, ", changes.keySet()) + " = ? WHERE id = ?";

        try (Connection c = connect();
             PreparedStatement p = c.prepareStatement(sql)) {
            int i = 1;
            for (Object value : changes.values()) p.setObject(i++, value);
            p.setInt(i, id);
            p.executeUpdate();
        }
    }

    public static void delete(int id) throws SQLException {
        try (Connection c = connect();
             PreparedStatement p = c.prepareStatement("DELETE FROM erabiltzaileak WHERE id = ?")) {
            p.setInt(1, id);
            p.executeUpdate();
        }
    }

    // ---------- Stock ----------

    public static List<Stock> stock() throws SQLException {
        return query("SELECT izena, stock_kop, neurri_unitatea, stock_min FROM osagaiak ORDER BY izena",
                r -> new Stock(r.getString(1), r.getInt(2), r.getString(3), r.getInt(4)));
    }

    // ---------- Estadísticas ----------

    /** Siete valores, de lunes (WEEKDAY = 0) a domingo. */
    public static List<Stat> reservationsPerDay() throws SQLException {
        String[] days = {"Astelehena", "Asteartea", "Asteazkena", "Osteguna",
                "Ostirala", "Larunbata", "Igandea"};
        int[] total = new int[7];
        query("SELECT WEEKDAY(erreserba_data), COUNT(*) FROM erreserbak GROUP BY 1",
                r -> total[r.getInt(1)] = r.getInt(2));
        List<Stat> list = new ArrayList<>();
        for (int i = 0; i < 7; i++) list.add(new Stat(days[i], total[i]));
        return list;
    }

    public static List<Stat> peoplePerOrder() throws SQLException {
        return query("SELECT bezero_kop, COUNT(*) FROM komandak GROUP BY bezero_kop ORDER BY bezero_kop",
                r -> new Stat(r.getInt(1) + " pertsona", r.getInt(2)));
    }

    public static List<Stat> topDishes() throws SQLException {
        return query("SELECT p.izena, SUM(k.kantitatea) AS t FROM komanda_platerak k "
                        + "JOIN platerak p ON p.id = k.platera_id "
                        + "GROUP BY p.id, p.izena ORDER BY t DESC LIMIT 5",
                r -> new Stat(r.getString(1), r.getInt(2)));
    }
}