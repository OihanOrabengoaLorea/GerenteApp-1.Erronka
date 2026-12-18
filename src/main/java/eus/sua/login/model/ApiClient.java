package eus.sua.login.model;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import eus.sua.login.model.Db.User;

import java.io.IOException;
import java.util.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ApiClient {
    
    public static final String BASE_URL = "http://192.168.2.2:5000";
    /** POST {BASE_URL}{LOGIN_PATH}  con la contraseña en el cuerpo */
    public static final String LOGIN_PATH = "/api/erabiltzailea/";
    /** Nombre del campo JSON que espera tu API (cámbialo si es otro: "password", "pasahitza"...) */
    public static final String PASS_FIELD = "Pasahitza";
    // =======================

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    /** Comprueba si el servidor responde (cualquier respuesta HTTP cuenta como "conectado"). */
    public boolean ping() {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(BASE_URL))
                    .timeout(Duration.ofSeconds(4))
                    .GET().build();
            http.send(req, HttpResponse.BodyHandlers.discarding());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** POST /api/erabiltzailea/ con {"password":"..."} : si la API responde 2xx, se entra. */
    public LoginResult login(String password) {
        // ID del usuario + cuatro cifras: como mínimo 5 cifras
        if (!password.matches("\\d{5,9}"))
            return new LoginResult(false, -1, "La contraseña es tu ID seguido de 4 números", null);
        int pasahitza = Integer.parseInt(password);
        String url = BASE_URL + LOGIN_PATH;
        String json = "{\"" + PASS_FIELD + "\":" + "\"" + pasahitza + "\"}";
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(8))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
            int s = res.statusCode();
            String body = res.body();
            System.out.println("POST " + url + " " + json + " -> " + s + " " + body); // depuración

            if (s == 401 || s == 404) return new LoginResult(false, s, "Contraseña incorrecta", body);
            if (s < 200 || s >= 300) return new LoginResult(false, s, "Error del servidor (HTTP " + s + ")", body);

            String b = body == null ? "" : body.trim();
            if (b.equals("null") || b.equals("[]") || b.equals("false"))
                return new LoginResult(false, s, "Contraseña incorrecta", body);

            return new LoginResult(true, s, "Login correcto", body);

        } catch (java.net.http.HttpTimeoutException | java.net.ConnectException e) {
            return new LoginResult(false, -1, "No se pudo conectar con " + BASE_URL, null);
        } catch (Exception e) {
            return new LoginResult(false, -1, "Error: " + e.getMessage(), null);
        }
    }

    // ---------- Usuarios ----------

    private final ObjectMapper mapper = new ObjectMapper();

    public List<User> users() throws Exception {
        JsonNode root = mapper.readTree(send("GET", LOGIN_PATH, null));
        // Admite una lista directa o envuelta en un objeto ({"data":[...]})
        if (!root.isArray())
            for (JsonNode child : root)
                if (child.isArray()) { root = child; break; }
        if (!root.isArray()) throw new IOException("Respuesta inesperada: " + root);

        List<User> list = new ArrayList<>();
        for (JsonNode n : root) {
            Map<String, JsonNode> f = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
            n.fields().forEachRemaining(e -> f.put(e.getKey(), e.getValue()));
            list.add(new User(num(f.get("id")), text(f.get("rol")),
                    text(f.get("izena")), num(f.get("pasahitza"))));
        }
        return list;
    }

    /** Crea el usuario y después le pone como contraseña su ID + las cuatro cifras. */
    public void create(String rol, String izena, String digits) throws Exception {
        send("POST", LOGIN_PATH + "sortu/",
                Map.of("Rol", rol, "Izena", izena, "Pasahitza", digits));
    }

    /** PATCH solo con el Id y los campos cambiados. */
    public void update(int id, Map<String, Object> changes) throws Exception {
        if (changes.isEmpty()) return;
        Map<String, Object> body = new LinkedHashMap<>(changes);
        body.put("Id", id);
        send("PATCH", LOGIN_PATH, body);
    }

    public void delete(int id) throws Exception {
        send("DELETE", LOGIN_PATH + id + "/", null);
    }

    private String send(String method, String path, Object body) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                .timeout(Duration.ofSeconds(8))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                .build();
        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        System.out.println(method + " " + path + " -> " + res.statusCode() + " " + res.body());
        if (res.statusCode() / 100 != 2)
            throw new IOException("La API responde HTTP " + res.statusCode() + " " + res.body());
        return res.body();
    }

    private static int num(JsonNode n) { return n == null ? 0 : n.asInt(); }
    private static String text(JsonNode n) { return n == null ? "" : n.asText(); }
}
