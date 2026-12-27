import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

/**
 * Builds the site: fills src/index.html with the entries in content/ and writes docs/.
 *
 *   java Build.java            build
 *   java Build.java --serve    build, then show it at http://localhost:8000
 *   java Build.java --single   also write preview.html, the whole site in one file
 */
public class Build {
    static final Path SRC = Path.of("src"), OUT = Path.of("docs");
    static final Set<String> KEYS = Set.of("title", "role", "text", "point", "link");

    record Line(String key, String value) {}

    public static void main(String[] args) throws IOException {
        List<String> options = List.of(args);
        String page = Files.readString(SRC.resolve("index.html"));
        for (String name : List.of("education", "work", "projects"))
            page = page.replace("{{" + name + "}}", read(Path.of("content", name + ".txt")).stream()
                    .map(Build::article).collect(Collectors.joining("\n")));
        if (page.contains("{{")) throw new IllegalStateException("src/index.html has a {{placeholder}} nobody fills");

        clear(OUT);
        copy(SRC, OUT);
        Files.writeString(OUT.resolve("index.html"), page);
        System.out.println("Built " + OUT.toAbsolutePath());

        if (options.contains("--single")) single(page);
        if (options.contains("--serve")) serve();
    }

    /** Reads "key: value" blocks separated by blank lines. Lines starting with # are notes. */
    static List<List<Line>> read(Path file) throws IOException {
        List<List<Line>> entries = new ArrayList<>();
        List<Line> entry = new ArrayList<>();
        List<String> lines = new ArrayList<>(Files.readAllLines(file));
        lines.add("");
        for (int n = 0; n < lines.size(); n++) {
            String line = lines.get(n).strip(), where = file + " line " + (n + 1) + ": ";
            if (line.startsWith("#")) continue;
            if (line.isEmpty()) {
                if (!entry.isEmpty()) entries.add(entry);
                entry = new ArrayList<>();
                continue;
            }
            int colon = line.indexOf(':');
            String key = colon < 0 ? line : line.substring(0, colon).strip();
            if (colon < 0 || !KEYS.contains(key))
                throw new IllegalArgumentException(where + "expected one of " + new TreeSet<>(KEYS));
            String value = line.substring(colon + 1).strip();
            if (entry.isEmpty() != key.equals("title"))
                throw new IllegalArgumentException(where + "every block starts with one title");
            if (key.equals("link") && !value.matches(".+\\| *https://\\S+"))
                throw new IllegalArgumentException(where + "write links as  Words | https://address");
            entry.add(new Line(key, value));
        }
        return entries;
    }

    static String article(List<Line> entry) {
        StringBuilder html = new StringBuilder("      <article>\n        <h3>" + escape(entry.get(0).value())
                + "</h3>\n        <div class=\"body\">\n");
        boolean points = false;
        for (Line line : entry.subList(1, entry.size())) {
            boolean point = line.key().equals("point");
            if (point && !points) html.append("          <div class=\"points\">\n");
            if (!point && points) html.append("          </div>\n");
            points = point;
            html.append("          ").append(switch (line.key()) {
                case "role" -> "<p class=\"role\">" + escape(line.value()) + "</p>";
                case "link" -> {
                    String[] parts = line.value().split(" *\\| *", 2);
                    yield "<p><a href=\"" + escape(parts[1]) + "\">" + escape(parts[0]) + "</a></p>";
                }
                // "Languages: Python" gets its first word in bold
                case "point" -> "<p>" + escape(line.value()).replaceFirst("^(\\w+):", "<b>$1:</b>") + "</p>";
                default -> "<p>" + escape(line.value()) + "</p>";
            }).append("\n");
        }
        if (points) html.append("          </div>\n");
        return html.append("        </div>\n      </article>").toString();
    }

    static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    static void copy(Path from, Path to) throws IOException {
        try (Stream<Path> files = Files.walk(from)) {
            for (Path p : (Iterable<Path>) files::iterator) {
                Path target = to.resolve(from.relativize(p));
                if (Files.isDirectory(p)) Files.createDirectories(target);
                else Files.copy(p, target, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    static void clear(Path folder) throws IOException {
        if (!Files.exists(folder)) return;
        try (Stream<Path> files = Files.walk(folder)) {
            for (Path p : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(p);
        }
    }

    static void single(String page) throws IOException {
        String font = "data:font/woff2;base64,"
                + Base64.getEncoder().encodeToString(Files.readAllBytes(SRC.resolve("fonts/inter.woff2")));
        page = page.replaceAll("  <link rel=\"preload\"[^>]*>\\R", "")
                .replace("<link rel=\"stylesheet\" href=\"styles.css\">", "<style>\n"
                        + Files.readString(SRC.resolve("styles.css")).replace("fonts/inter.woff2", font) + "</style>");
        for (String js : List.of("theme.js", "main.js"))
            page = page.replace("<script src=\"" + js + "\"></script>",
                    "<script>\n" + Files.readString(SRC.resolve(js)) + "</script>");
        Files.writeString(Path.of("preview.html"), page);
        System.out.println("Wrote preview.html");
    }

    static void serve() throws IOException {
        Map<String, String> types = Map.of("html", "text/html; charset=utf-8", "css", "text/css",
                "js", "text/javascript", "woff2", "font/woff2");
        Path root = OUT.toAbsolutePath().normalize();
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 8000), 0);
        server.createContext("/", x -> {
            String path = x.getRequestURI().getPath();
            Path file = root.resolve(path.endsWith("/") ? path.substring(1) + "index.html" : path.substring(1)).normalize();
            boolean found = file.startsWith(root) && Files.isRegularFile(file);
            byte[] body = found ? Files.readAllBytes(file) : "Not found".getBytes();
            String name = file.toString();
            x.getResponseHeaders().set("Content-Type",
                    found ? types.getOrDefault(name.substring(name.lastIndexOf('.') + 1), "text/plain") : "text/plain");
            x.sendResponseHeaders(found ? 200 : 404, body.length);
            try (var out = x.getResponseBody()) { out.write(body); }
        });
        server.start();
        System.out.println("Open http://localhost:8000  (Ctrl+C to stop)");
    }
}
