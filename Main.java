import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/** Yours2Ours server: serves public/ and JSON endpoints under /api/. */
public class Main {
    private static final int PORT = 8080;
    private static final Store store = new Store();
    private static final Path PUBLIC_DIR = Paths.get("public").toAbsolutePath().normalize();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/api/", Main::handleApi);
        server.createContext("/", Main::handleStatic);
        server.start();
        System.out.println("Yours2Ours running at http://localhost:" + PORT);
    }

    // ---------- static files ----------

    private static void handleStatic(HttpExchange ex) throws IOException {
        try {
            if (!ex.getRequestMethod().equals("GET")) {
                send(ex, 405, "text/plain; charset=utf-8", "Method not allowed".getBytes(StandardCharsets.UTF_8));
                return;
            }
            String path = ex.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";
            Path file = PUBLIC_DIR.resolve(path.substring(1)).normalize();
            if (!file.startsWith(PUBLIC_DIR) || !Files.isRegularFile(file)) {
                send(ex, 404, "text/plain; charset=utf-8", "Not found".getBytes(StandardCharsets.UTF_8));
                return;
            }
            send(ex, 200, contentType(file.toString()), Files.readAllBytes(file));
        } finally {
            ex.close();
        }
    }

    private static String contentType(String name) {
        if (name.endsWith(".html")) return "text/html; charset=utf-8";
        if (name.endsWith(".css")) return "text/css; charset=utf-8";
        if (name.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (name.endsWith(".json")) return "application/json; charset=utf-8";
        if (name.endsWith(".svg")) return "image/svg+xml";
        if (name.endsWith(".png")) return "image/png";
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) return "image/jpeg";
        return "application/octet-stream";
    }

    // ---------- API ----------

    private static void handleApi(HttpExchange ex) throws IOException {
        int status;
        String body;
        try {
            String method = ex.getRequestMethod();
            String path = ex.getRequestURI().getPath().substring("/api/".length());
            Map<String, String> query = parseQuery(ex.getRequestURI().getRawQuery());
            Map<String, String> data = new HashMap<>();
            if (method.equals("POST") || method.equals("PUT")) {
                String raw = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                data = Json.parseObject(raw);
            }
            String[] seg = path.isEmpty() ? new String[0] : path.split("/");
            String[] result = route(method, seg, query, data);
            status = Integer.parseInt(result[0]);
            body = result[1];
        } catch (Store.ApiException e) {
            status = e.status;
            body = "{\"error\":" + Json.str(e.getMessage()) + "}";
        } catch (IllegalArgumentException e) {
            status = 400;
            body = "{\"error\":" + Json.str("Invalid request: " + e.getMessage()) + "}";
        } catch (Exception e) {
            status = 500;
            body = "{\"error\":\"Server error.\"}";
        }
        try {
            send(ex, status, "application/json; charset=utf-8", body.getBytes(StandardCharsets.UTF_8));
        } finally {
            ex.close();
        }
    }

    private static String[] route(String method, String[] seg, Map<String, String> q, Map<String, String> d) {
        if (seg.length == 0) throw new Store.ApiException(404, "Unknown endpoint.");
        boolean get = method.equals("GET"), post = method.equals("POST"), put = method.equals("PUT");
        switch (seg[0]) {
            case "users":
                if (seg.length == 1 && get) return ok(store.listUsers());
                if (seg.length == 1 && post) return created(store.createUser(d));
                if (seg.length == 2 && get) return ok(store.getUser(id(seg[1])));
                if (seg.length == 2 && put) return ok(store.updateUser(id(seg[1]), d));
                break;
            case "resources":
                if (seg.length == 1 && get) return ok(store.listResources(q.get("type"), q.get("q"), q.get("ownerId")));
                if (seg.length == 1 && post) return created(store.createResource(d));
                break;
            case "requests":
                if (seg.length == 1 && get) return ok(store.listRequests(q.get("type")));
                if (seg.length == 1 && post) return created(store.createRequest(d));
                break;
            case "matches":
                if (seg.length == 1 && get) return ok(store.matches(id(q.getOrDefault("userId", ""))));
                break;
            case "bookings":
                if (seg.length == 1 && get) return ok(store.listBookings(id(q.getOrDefault("userId", ""))));
                if (seg.length == 1 && post) return created(store.createBooking(d));
                if (seg.length == 3 && seg[2].equals("status") && post) return ok(store.setBookingStatus(id(seg[1]), d));
                break;
            case "reviews":
                if (seg.length == 1 && get) return ok(store.listReviews(id(q.getOrDefault("userId", ""))));
                if (seg.length == 1 && post) return created(store.createReview(d));
                break;
            default:
                throw new Store.ApiException(404, "Unknown endpoint.");
        }
        throw new Store.ApiException(405, "Method not allowed for this endpoint.");
    }

    private static String[] ok(String json) { return new String[] {"200", json}; }

    private static String[] created(String json) { return new String[] {"201", json}; }

    private static int id(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new Store.ApiException(400, "A valid id is required.");
        }
    }

    private static Map<String, String> parseQuery(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isEmpty()) return map;
        for (String pair : raw.split("&")) {
            int i = pair.indexOf('=');
            String k = i < 0 ? pair : pair.substring(0, i);
            String v = i < 0 ? "" : pair.substring(i + 1);
            map.put(URLDecoder.decode(k, StandardCharsets.UTF_8), URLDecoder.decode(v, StandardCharsets.UTF_8));
        }
        return map;
    }

    private static void send(HttpExchange ex, int status, String type, byte[] bytes) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
