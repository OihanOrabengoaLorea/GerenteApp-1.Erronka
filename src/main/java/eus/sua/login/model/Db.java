package eus.sua.login.model;

import java.sql.*;
import java.util.*;

/** Acceso a la base de datos MySQL "nhibernate". */
public class Db {
    // CAMBIA estos tres valores por los de tu MySQL
    private static final String URL = "jdbc:mysql://192.168.2.2:3306/nhibernate";
    private static final String USER = "root";
    private static final String PASS = "root";

    public record User(int id, String rol, String izena, int pasahitza) {}
    public record Stock(String izena, int kop, String unitatea, int min) {}
    public record Stat(String label, int value) {}

    private interface Mapper<T> { T map(ResultSet rs) throws SQLException; }

    private static <T> List<T> query(String sql, Mapper<T> m) throws SQLException {
        try (Connection c = DriverManager.getConnection(URL, USER, PASS);
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            List<T> list = new ArrayList<>();
            while (rs.next()) list.add(m.map(rs));
            return list;
        }
    }

    public static List<Stock> stock() throws SQLException {
        return query("SELECT izena, stock_kop, neurri_unitatea, stock_min FROM osagaiak ORDER BY izena",
                r -> new Stock(r.getString(1), r.getInt(2), r.getString(3), r.getInt(4)));
    }

    /** Siete valores, de lunes (WEEKDAY = 0) a domingo. */
    public static List<Stat> reservationsPerDay() throws SQLException {
        String[] days = {"Astelehena", "Asteartea", "Asteazkena", "Osteguna", "Ostirala", "Larunbata", "Igandea"};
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
                        + "JOIN platerak p ON p.id = k.platera_id GROUP BY p.id, p.izena ORDER BY t DESC LIMIT 5",
                r -> new Stat(r.getString(1), r.getInt(2)));
    }
}
