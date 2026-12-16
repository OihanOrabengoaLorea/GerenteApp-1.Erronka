package eus.sua.login.model;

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
    /** POST /api/erabiltzailea/ con {"Pasahitza":"123"} */
    public LoginResult login(String password) {
        int pasahitza;
        try {
            pasahitza = Integer.parseInt(password.trim());
        } catch (NumberFormatException e) {
            return new LoginResult(false, -1, "La contraseña debe ser numérica", null);
        }

        String url = BASE_URL + LOGIN_PATH;
        // Las comillas alrededor del valor hacen que viaje como String
        String json = "{\"" + PASS_FIELD + "\":\"" + String.valueOf(pasahitza) + "\"}";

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

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}