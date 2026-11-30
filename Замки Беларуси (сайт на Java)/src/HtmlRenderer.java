import java.util.List;

/**
 * Генерирует HTML-страницы энциклопедии из данных о замках.
 */
public class HtmlRenderer {

    private static final String HEAD =
            "<!DOCTYPE html>\n<html lang=\"ru\">\n<head>\n"
            + "<meta charset=\"UTF-8\">\n"
            + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n"
            + "<link rel=\"stylesheet\" href=\"/style.css\">\n";

    /** Экранирование HTML-спецсимволов. */
    public static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    /** Главная страница со списком замков и поиском. */
    public static String renderIndex(List<Castle> castles) {
        StringBuilder sb = new StringBuilder();
        sb.append(HEAD).append("<title>Энциклопедия замков Беларуси</title></head>\n<body>\n");
        sb.append("<header class=\"hero\">\n")
          .append("<h1>🏰 Энциклопедия замков Беларуси</h1>\n")
          .append("<p class=\"subtitle\">Восемь легендарных крепостей, дворцов и замков нашей страны</p>\n")
          .append("<input id=\"search\" type=\"text\" placeholder=\"🔍 Поиск по замкам...\" oninput=\"doSearch()\">\n")
          .append("</header>\n<main>\n<div class=\"grid\" id=\"grid\">\n");
        for (Castle c : castles) {
            sb.append(card(c));
        }
        sb.append("</div>\n<p id=\"notfound\" class=\"notfound\" hidden>Ничего не найдено 😕</p>\n");
        sb.append("</main>\n<footer>Учебный проект — сайт на Java (com.sun.net.httpserver)</footer>\n");
        sb.append("<script>\n")
          .append("function doSearch(){\n")
          .append("  const q=document.getElementById('search').value.toLowerCase();\n")
          .append("  let visible=0;\n")
          .append("  document.querySelectorAll('.card').forEach(function(card){\n")
          .append("    const match=card.textContent.toLowerCase().includes(q);\n")
          .append("    card.style.display=match?'':'none';\n")
          .append("    if(match)visible++;\n")
          .append("  });\n")
          .append("  document.getElementById('notfound').hidden=visible>0;\n")
          .append("}\n")
          .append("</script>\n</body>\n</html>\n");
        return sb.toString();
    }

    private static String card(Castle c) {
        return "<a class=\"card\" href=\"/castle/" + esc(c.getId()) + "\">\n"
                + "<img src=\"/" + esc(c.getImage()) + "\" alt=\"" + esc(c.getName()) + "\">\n"
                + "<div class=\"card-body\">\n"
                + "<h2>" + esc(c.getName()) + "</h2>\n"
                + "<p class=\"loc\">📍 " + esc(c.getLocation()) + "</p>\n"
                + "<p>" + esc(c.getShortDesc()) + "</p>\n"
                + "</div>\n</a>\n";
    }

    /** Страница отдельного замка. */
    public static String renderCastle(Castle c, List<Castle> all) {
        StringBuilder sb = new StringBuilder();
        sb.append(HEAD).append("<title>").append(esc(c.getName())).append(" — замки Беларуси</title></head>\n<body>\n");
        sb.append("<header class=\"hero small\">\n")
          .append("<a class=\"back\" href=\"/\">← Все замки</a>\n")
          .append("<h1>").append(esc(c.getName())).append("</h1>\n")
          .append("<p class=\"subtitle\">").append(esc(c.getLocation())).append("</p>\n")
          .append("</header>\n<main class=\"article\">\n");
        sb.append("<img class=\"main-photo\" src=\"/").append(esc(c.getImage()))
          .append("\" alt=\"").append(esc(c.getName())).append("\">\n");
        sb.append("<table class=\"facts-table\">\n<tr><th>Год постройки</th><td>")
          .append(esc(c.getFounded())).append("</td></tr>\n");
        sb.append("<tr><th>Статус</th><td>").append(esc(c.getStatus())).append("</td></tr>\n");
        sb.append("</table>\n<div class=\"text\">\n");
        for (String para : c.getDescription().split("\n")) {
            if (!para.isBlank()) {
                sb.append("<p>").append(esc(para)).append("</p>\n");
            }
        }
        sb.append("</div>\n<h2>Интересные факты</h2>\n<ul class=\"facts\">\n");
        for (String fact : c.getFacts()) {
            sb.append("<li>").append(esc(fact)).append("</li>\n");
        }
        sb.append("</ul>\n<h2>Другие замки</h2>\n<div class=\"grid\">\n");
        for (Castle other : all) {
            if (!other.getId().equals(c.getId())) {
                sb.append(card(other));
            }
        }
        sb.append("</div>\n</main>\n<footer>Учебный проект — сайт на Java (com.sun.net.httpserver)</footer>\n");
        sb.append("</body>\n</html>\n");
        return sb.toString();
    }

    /** Страница 404. */
    public static String renderNotFound() {
        return HEAD + "<title>404 — не найдено</title></head>\n<body>\n"
                + "<main class=\"article\"><h1>404</h1><p>Такой страницы нет. "
                + "<a href=\"/\">Вернуться на главную</a></p></main>\n</body>\n</html>\n";
    }

    /** JSON-массив замков для API поиска. */
    public static String toJson(List<Castle> castles) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < castles.size(); i++) {
            Castle c = castles.get(i);
            if (i > 0) sb.append(',');
            sb.append("{\"id\":\"").append(esc(c.getId()))
              .append("\",\"name\":\"").append(esc(c.getName()))
              .append("\",\"location\":\"").append(esc(c.getLocation()))
              .append("\",\"short\":\"").append(esc(c.getShortDesc()))
              .append("\",\"image\":\"").append(esc(c.getImage()))
              .append("\"}");
        }
        return sb.append(']').toString();
    }
}
