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
 * Веб-сайт «Энциклопедия замков Беларуси» на чистом Java
 * (встроенный HTTP-сервер com.sun.net.httpserver, без внешних зависимостей).
 *
 * Запуск:  java CastleServer [порт]        (по умолчанию 8080)
 * Данные:  web/data/castles.tsv (путь ищется рядом с рабочей директорией)
 * Статика: web/style.css, web/img/*
 */
public class CastleServer {

    private static final Path WEB_DIR = Path.of("web");
    private final List<Castle> castles;

    public CastleServer(List<Castle> castles) {
        this.castles = castles;
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        List<Castle> castles = CastleData.load(WEB_DIR.resolve("data/castles.tsv"));
        CastleServer server = new CastleServer(castles);
        server.start(port);
    }

    public void start(int port) throws IOException {
        HttpServer http = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        http.createContext("/", this::route);
        http.start();
        System.out.println("Сайт «Энциклопедия замков Беларуси» запущен: http://localhost:" + port);
        System.out.println("Замков в энциклопедии: " + castles.size());
    }

    /** Единая точка входа: маршрутизация запросов. */
    private void route(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        try {
            if (path.equals("/") || path.equals("/index.html")) {
                sendHtml(exchange, HtmlRenderer.renderIndex(castles));
            } else if (path.startsWith("/castle/")) {
                String id = path.substring("/castle/".length());
                Castle castle = findById(id);
                if (castle == null) {
                    sendHtml(exchange, 404, HtmlRenderer.renderNotFound());
                } else {
                    sendHtml(exchange, HtmlRenderer.renderCastle(castle, castles));
                }
            } else if (path.equals("/api/castles")) {
                Map<String, String> params = queryParams(exchange.getRequestURI().getRawQuery());
                List<Castle> found = CastleData.search(castles, params.get("q"));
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

    private Castle findById(String id) {
        for (Castle c : castles) {
            if (c.getId().equals(id)) return c;
        }
        return null;
    }

    /** Разбор query-параметров вида ?q=мир&x=1. */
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
