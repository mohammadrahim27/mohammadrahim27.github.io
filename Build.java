import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Builds the site: turns content/ into pages and writes them to docs/. Run with: java Build.java */
public class Build {
    record Item(String target, String title, String card) {
        boolean page() { return !target.startsWith("https://"); }
        String href() { return page() ? target + ".html" : target; }
    }

    static final Path OUT = Path.of("docs");
    static final StringBuilder search = new StringBuilder("const PAGES = [\n");

    public static void main(String[] args) throws IOException {
        var menu = new LinkedHashMap<String, List<Item>>();
        List<Item> group = null;
        for (String line : Files.readAllLines(Path.of("content/menu.txt"))) {
            if (line.isBlank() || line.startsWith("#")) continue;
            if (line.endsWith(":")) {
                menu.put(line.substring(0, line.length() - 1), group = new ArrayList<>());
                continue;
            }
            String[] part = line.split(" *\\| *");
            group.add(new Item(part[0], part[1], part.length > 2 ? part[2] : ""));
        }

        Files.createDirectories(OUT);
        String template = Files.readString(Path.of("src/page.html"));
        for (var items : menu.values())
            for (Item item : items)
                if (item.page()) Files.writeString(OUT.resolve(item.href()), page(template, menu, item));
        for (String name : List.of("styles.css", "main.js", "icon.svg"))
            Files.copy(Path.of("src", name), OUT.resolve(name), StandardCopyOption.REPLACE_EXISTING);
        Files.writeString(OUT.resolve("pages.js"), search + "];\n");
        Files.writeString(OUT.resolve(".nojekyll"), "");
        System.out.println("Built " + OUT.toAbsolutePath());
    }

    static String page(String template, Map<String, List<Item>> menu, Item current) throws IOException {
        var body = new StringBuilder();
        var sections = new StringBuilder();
        String title = "", intro = "";
        for (String line : Files.readAllLines(Path.of("content", current.target() + ".md"))) {
            if (line.isBlank()) continue;
            String text = line.replaceFirst("^(#+|\\$) ", ""), id = text.toLowerCase().replaceAll("[^a-z0-9]+", "-");
            if (line.startsWith("## ")) {
                body.append("<h2 id=\"" + id + "\">" + inline(text) + "</h2>\n");
                sections.append("<a href=\"#" + id + "\">" + inline(text) + "</a>\n");
                find(current.title(), text, current.href() + "#" + id);
            } else if (line.startsWith("# ")) {
                title = text;
                body.append("<h1>" + inline(text) + "</h1>\n");
                find(current.title(), "", current.href());
            } else if (line.startsWith("$ ")) {
                body.append("<button class=\"copy\" type=\"button\"><code>" + escape(text) + "</code></button>\n");
            } else {
                body.append((intro.isEmpty() ? "<p class=\"intro\">" : "<p>") + inline(line) + "</p>\n");
                if (intro.isEmpty()) intro = line.replaceAll("\\[(.+?)]\\(.+?\\)", "$1");
            }
        }

        var side = new StringBuilder();
        var cards = new StringBuilder();
        menu.forEach((name, items) -> {
            side.append("<p>" + name + "</p>\n");
            for (Item item : items) {
                boolean here = item == current;
                side.append("<a href=\"" + item.href() + "\"" + (here ? " aria-current=\"page\"" : "") + ">" + escape(item.title()) + "</a>\n");
                if (here) side.append("<div>\n" + sections + "</div>\n");
                if (!item.card().isEmpty())
                    cards.append("<a href=\"" + item.href() + "\"><b>" + escape(item.title()) + "</b>" + escape(item.card()) + "</a>\n");
            }
        });
        boolean home = current.target().equals("index");
        if (home) body.append("<div class=\"cards\">\n" + cards + "</div>\n");
        return template.replace("{{title}}", escape(home ? title : title + " | Mohammad Rahim"))
                .replace("{{description}}", escape(intro)).replace("{{menu}}", side).replace("{{body}}", body);
    }

    static void find(String page, String section, String href) {
        search.append("  [\"" + page + "\", \"" + section + "\", \"" + href + "\"],\n");
    }

    /** `code` and [links](address) inside a paragraph. */
    static String inline(String s) {
        return escape(s).replaceAll("`(.+?)`", "<code>$1</code>").replaceAll("\\[(.+?)]\\((.+?)\\)", "<a href=\"$2\">$1</a>");
    }

    static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
