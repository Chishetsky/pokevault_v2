package cz.pokevault;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Database {

    private static final String URL = "jdbc:sqlite:pokedex.db";

    public static void init() {
        String sql = "CREATE TABLE IF NOT EXISTS pokedex (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "height INTEGER, " +
                "weight INTEGER, " +
                "types TEXT, " +
                "base_experience INTEGER)";
        try (Connection conn = DriverManager.getConnection(URL);
            Statement stmnt = conn.createStatement()) {

            stmnt.execute(sql);
            System.out.println("Database initialized");
        } catch (Exception e) {
            throw new RuntimeException("Failed to init database", e);
        }
    }

    public static void save(Pokemon p) {
        String sql = "INSERT INTO pokedex (name, height, weight, types, base_experience) VALUES(?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(URL);
            PreparedStatement stmnt = conn.prepareStatement(sql)) {

            stmnt.setString(1, p.getName());
            stmnt.setInt(2, p.getHeight());
            stmnt.setInt(3, p.getWeight());
            stmnt.setString(4, p.getTypes());
            stmnt.setInt(5, p.getBaseExperience());

            stmnt.executeUpdate();
            System.out.println("Added " + p.getName() + " to your Pokedex!");
        } catch (Exception e) {
            throw new RuntimeException("Failed to save " + p.getName(), e);
        }
    }

    public static void remove(String name) {
        String sql = "DELETE FROM pokedex WHERE name = ?";
        try (Connection conn = DriverManager.getConnection(URL);
            PreparedStatement stmnt = conn.prepareStatement(sql)) {

            stmnt.setString(1, name);
            stmnt.executeUpdate();

            System.out.println("Removed " + name + " from your Pokedex.");
        } catch (Exception e) {
            throw new RuntimeException("Failed to remove Pokemon " + name, e);
        }
    }

    public static List<Pokemon> getAll(String sortOrder) {
        List<Pokemon> list = new ArrayList<>();

        String order = "ASC";
        if ("DESC".equalsIgnoreCase(sortOrder)) {
            order = "DESC";
        }

        String sql = "SELECT * FROM pokedex ORDER BY name " + order;

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmnt = conn.createStatement();
             ResultSet rs = stmnt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load Pokemon list ", e);
        }
        return list;
    }

    public static Pokemon findByName(String name) {
        String sql = "SELECT * FROM pokedex WHERE name = ?";

        try (Connection conn = DriverManager.getConnection(URL);
            PreparedStatement stmnt = conn.prepareStatement(sql)) {

            stmnt.setString(1,name);
            ResultSet rs = stmnt.executeQuery();

            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to find Pokemon by Name ", e);
        }
        return null;
    }

    public static Pokemon findById(int id) {
        String sql = "SELECT * FROM pokedex WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement stmnt = conn.prepareStatement(sql)){

            stmnt.setInt(1, id);

            ResultSet rs = stmnt.executeQuery();

            if (rs.next()) {
                return mapRow(rs);
            }

        } catch (Exception e)  {
            throw new RuntimeException("Failed to find Pokemon by id ", e);
        }
        return null;
    }

    private static Pokemon mapRow(ResultSet rs) throws SQLException  {
        return new Pokemon(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getInt("height"),
                rs.getInt("weight"),
                rs.getString("types"),
                rs.getInt("base_experience")
        );
    }
}
