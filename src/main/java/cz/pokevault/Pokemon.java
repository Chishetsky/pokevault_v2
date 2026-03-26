package cz.pokevault;

import java.sql.Connection;
import java.sql.DriverManager;

public class Pokemon {

    private int id;
    private String name;
    private int height;
    private int weight;
    private String types;
    private int baseExperience;

    public Pokemon() {}

    public Pokemon(String name, int height, int weight, String types, int baseExperience)  {
        this.name = name;
        this.height = height;
        this.weight = weight;
        this.types = types;
        this.baseExperience = baseExperience;
    }


    public Pokemon(int id,String name, int height, int weight, String types, int baseExperience)  {
        this(name, height, weight, types, baseExperience);
        this.id = id;
    }

    public String getName() { return name; }
    public int getHeight() { return height; }
    public int getWeight() { return weight; }
    public String getTypes() { return types; }
    public int getBaseExperience() { return baseExperience; }

    public void setName(String name)  { this.name = name; }
    public void  setHeight(int height) { this.height = height; }
    public void setWeight(int weight)  {this.weight = weight; }
    public void setTypes(String types)  { this.types = types; }
    public void setBaseExperience(int baseExperience) { this.baseExperience = baseExperience; }



    public void saveToDatabase() {
        Database.save(this);
    }


    public String formatForDisplay() {
        return String.format("%-15s | Height: %3d | Weight: %3d | Types: %-20s | XP: %d",
                name, height, weight, types, baseExperience);
    }

    @Override
    public String toString() {
        return id + "|" + name + "|" + height + "|" + weight + "|" + types + "|" + baseExperience;
    }
}
