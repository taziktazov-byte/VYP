import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Веб-сайт «Энциклопедия памятников Республики Беларусь» на чистом Java
 * (встроенный HTTP-сервер com.sun.net.httpserver, без внешних зависимостей).
 *
 * Запуск:  java MonumentServer [порт]        (по умолчанию 8080)
 * Данные:  web/data/monuments.tsv, фото — web/img/<id>-<n>.jpg
 * Стили:   web/style.css
 */
public class MonumentServer {

    private static final Path WEB_DIR = Path.of("web");
    private final List<Monument> monuments;
    private final List<String> categories;

    public MonumentServer(List<Monument> monuments) {
        this.monuments = monuments;
        this.categories = MonumentData.categories(monuments);
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        List<Monument> monuments = MonumentData.load(
                WEB_DIR.resolve("data/monuments.tsv"), WEB_DIR.resolve("img"));
        new MonumentServer(monuments).start(port);
    }

    public void start(int port) throws IOException {
        HttpServer http = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        http.createContext("/", this::route);
        http.start();
        System.out.println("Сайт «Энциклопедия памятников Беларуси» запущен: http://localhost:" + port);
        System.out.println("Памятников в энциклопедии: " + monuments.size());
        System.out.println("Категории: " + categories);
    }

    /** Единая точка входа: маршрутизация запросов. */
    private void route(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        try {
            if (path.equals("/") || path.equals("/index.html")) {
                sendHtml(exchange, HtmlRenderer.renderIndex(monuments, categories));
            } else if (path.startsWith("/monument/")) {
                String id = path.substring("/monument/".length());
                Monument m = findById(id);
                if (m == null) {
                    sendHtml(exchange, 404, HtmlRenderer.renderNotFound());
                } else {
                    sendHtml(exchange, HtmlRenderer.renderMonument(m, monuments));
                }
            } else if (path.equals("/api/monuments")) {
                Map<String, String> params = queryParams(exchange.getRequestURI().getRawQuery());
                List<Monument> found = MonumentData.search(monuments, params.get("q"), params.get("cat"));
                sendJson(exchange, HtmlRenderer.toJson(found));
            } else if (path.equals("/style.css")) {
                sendFile(exchange, WEB_DIR.resolve("style.css"), "text/css; charset=UTF-8");
            } else if (path.startsWith("/img/")) {
                Path img = WEB_DIR.resolve(path.substring(1)).normalize();
                if (!img.startsWith(WEB_DIR) || !Files.exists(img)) {
                    sendHtml(exchange, 404, HtmlRenderer.renderNotFound());
                } else {
                    sendFile(exchange, img, "image/jpeg");
                }
            } else {
                sendHtml(exchange, 404, HtmlRenderer.renderNotFound());
            }
        } catch (Exception e) {
            sendText(exchange, 500, "Внутренняя ошибка: " + e.getMessage());
        } finally {
            exchange.close();
        }
    }

    private Monument findById(String id) {
        for (Monument m : monuments) {
            if (m.getId().equals(id)) return m;
        }
        return null;
    }

    /** Разбор query-параметров вида ?q=мир&cat=Замки. */
    private Map<String, String> queryParams(String rawQuery) {
        Map<String, String> params = new HashMap<>();
        if (rawQuery == null || rawQuery.isBlank()) return params;
        for (String pair : rawQuery.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                String key = URLDecoder.decode(pair.substring(0, eq), StandardCharsets.UTF_8);
                String value = URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8);
                params.put(key, value);
            }
        }
        return params;
    }

    private void sendHtml(HttpExchange ex, String html) throws IOException {
        sendHtml(ex, 200, html);
    }

    private void sendHtml(HttpExchange ex, int code, String html) throws IOException {
        byte[] body = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.sendResponseHeaders(code, body.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(body);
        }
    }

    private void sendJson(HttpExchange ex, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        ex.sendResponseHeaders(200, body.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(body);
        }
    }

    private void sendFile(HttpExchange ex, Path file, String contentType) throws IOException {
        byte[] body = Files.readAllBytes(file);
        ex.getResponseHeaders().set("Content-Type", contentType);
        ex.sendResponseHeaders(200, body.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(body);
        }
    }

    private void sendText(HttpExchange ex, int code, String text) throws IOException {
        byte[] body = text.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        ex.sendResponseHeaders(code, body.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(body);
        }
    }
}
