package bot;

// ============================================================
//  ClienteApi.java  ->  EL AYUDANTE QUE HABLA CON LA API
//  Esta clase hace las peticiones HTTP al servicio principal.
//  LogicaBot no sabe nada de HTTP: solo le pide cosas a esta
//  clase y recibe el texto JSON que la API respondio.
//
//  Metodos:
//    get(ruta)          -> peticion GET, devuelve el JSON en texto.
//                          Si la API responde 404, devuelve null.
//    post(ruta, json)   -> peticion POST con Basic Auth, devuelve
//                          el codigo de estado (201, 400, 401...).
//
//  Las credenciales del Basic Auth se leen del archivo
//  credenciales.txt, con este formato en UNA linea:
//      usuario:contrasena
//  Ese archivo NO se sube a GitHub (esta en .gitignore),
//  igual que token.txt.
// ============================================================

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

public class ClienteApi {

    public static final String URL_BASE = obtenerUrlBase();

    private final HttpClient cliente = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static String obtenerUrlBase() {
        String url = System.getenv("API_URL");
        if (url == null || url.isBlank()) {
            url = "http://localhost:8080";
        }
        return url.trim().replaceAll("/+$", "");
    }

    public String get(String ruta) throws IOException, InterruptedException {
        HttpRequest peticion = HttpRequest.newBuilder()
                .uri(URI.create(URL_BASE + ruta))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());

        if (respuesta.statusCode() == 404) {
            return null;
        }
        if (respuesta.statusCode() != 200) {
            throw new IOException("La API respondio con estado " + respuesta.statusCode());
        }
        return respuesta.body();
    }

    // Lee un archivo de configuracion buscandolo en la carpeta desde
    // donde se corre el programa y, si ahi no esta, dentro de la
    // carpeta bot-telegram (junto al pom.xml, ahi van estos archivos).
    private String leerArchivo(String nombre) throws IOException {
        Path ruta = Path.of(nombre);
        if (!Files.exists(ruta)) {
            Path alterna = Path.of("bot-telegram", nombre);
            if (Files.exists(alterna)) {
                ruta = alterna;
            }
        }
        return Files.readString(ruta).trim();
    }

    public int post(String ruta, String json) throws IOException, InterruptedException {
        String credenciales = leerArchivo("credenciales.txt");
        String basic = Base64.getEncoder().encodeToString(credenciales.getBytes(StandardCharsets.UTF_8));

        HttpRequest peticion = HttpRequest.newBuilder()
                .uri(URI.create(URL_BASE + ruta))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .header("Authorization", "Basic " + basic)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
        return respuesta.statusCode();
    }
}
