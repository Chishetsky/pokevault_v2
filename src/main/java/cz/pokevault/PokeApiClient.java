package cz.pokevault;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class PokeApiClient {


    public List<Pokemon> listPokemon(int page) {

        if (page < 0)  {
            throw new IllegalArgumentException("Page must be >= 0");
        }
        List<Pokemon> x = new ArrayList<>();
        try {
            int limit = 20;
            int offset = page * limit;
            URL url = new URL("https://pokeapi.co/api/v2/pokemon?limit=" + limit + "&offset=" + offset);
            HttpURLConnection conn = createConn(url);

            validateResp(conn);

            String response = readResponse(conn);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response);
            JsonNode results = root.get("results");

            for (JsonNode node : results) {
                String name = node.get("name").asText();
                Pokemon p = fetchPokemon(name);
                if (p != null) {
                    x.add(p);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to list pokemon ", e);
        }
        return x;
    }

    public Pokemon fetchPokemon(String name) {
        try {
            URL url = new URL("https://pokeapi.co/api/v2/pokemon/" + name.toLowerCase());
            HttpURLConnection conn = createConn(url);

            int status = conn.getResponseCode();
            if (status == 404) {
                return null;
            }
            if (status != 200)  {
                throw new RuntimeException("API error: " + status);
            }

            String response = readResponse(conn);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response);

            String pName = root.get("name").asText();
            int height = root.get("height").asInt();
            int weight = root.get("weight").asInt();
            int baseExperience = root.get("base_experience").asInt();


            List<String> typeList = new ArrayList<>();
            for (JsonNode typeNode : root.get("types")) {
                typeList.add(typeNode.get("type").get("name").asText());
            }
            String types = String.join(",", typeList);

            return new Pokemon(pName, height, weight, types, baseExperience);
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch pokemon " + name, e);
        }
    }

    public List<Pokemon> searchPokemon(String query) {
        if (query == null || query.isBlank()) {
            return new ArrayList<>();
        }

        List<Pokemon> results = new ArrayList<>();

        try {
            URL url = new URL("https://pokeapi.co/api/v2/pokemon?limit=151&offset=0");
            HttpURLConnection conn = createConn(url);

            validateResp(conn);

            String response = readResponse(conn);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response);

            String normQuery = query.toLowerCase();

            for (JsonNode node : root.get("results")) {
                String name = node.get("name").asText();
                if (name.toLowerCase().contains(normQuery)) {
                    Pokemon p = fetchPokemon(name);
                    if (p != null) {
                        results.add(p);
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to search Pokemon", e);
        }
        return results;
    }

    private HttpURLConnection createConn(URL url) throws IOException  {
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        return conn;
    }

    private String readResponse(HttpURLConnection conn) throws IOException  {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream()))) {

            StringBuilder data = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null)  {
                data.append(line);
            }
            return data.toString();

        }
    }

    private void validateResp(HttpURLConnection conn) throws IOException  {
        int status = conn.getResponseCode();

        if (status == 404)  {
            throw new RuntimeException("Resource not found (404)");
        }
        if (status != 200)  {
            throw new RuntimeException("API error: " + status);
        }
    }
}
