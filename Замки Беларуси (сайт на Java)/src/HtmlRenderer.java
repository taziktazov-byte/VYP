import java.util.List;

/**
 * Генерирует HTML-страницы энциклопедии памятников Беларуси.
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

    /** Экранирование для вставки в JS-строку. */
    private static String escJs(String s) {
        return esc(s).replace("'", "\\'");
    }

    /** Главная страница: поиск, фильтр по категориям, случайный памятник, карточки. */
    public static String renderIndex(List<Monument> monuments, List<String> categories) {
        StringBuilder sb = new StringBuilder();
        sb.append(HEAD).append("<title>Энциклопедия памятников Беларуси</title></head>\n<body>\n");
        sb.append("<header class=\"hero\">\n")
          .append("<h1>🏛️ Энциклопедия памятников Беларуси</h1>\n")
          .append("<p class=\"subtitle\">").append(monuments.size())
          .append(" замков, крепостей, храмов, мемориалов и достопримечательностей</p>\n")
          .append("<input id=\"search\" type=\"text\" placeholder=\"🔍 Поиск по памятникам...\" oninput=\"applyFilters()\">\n")
          .append("<div class=\"filters\" id=\"filters\">\n")
          .append("<button class=\"chip active\" data-cat=\"\" onclick=\"setCat('')\">Все</button>\n");
        for (String cat : categories) {
            sb.append("<button class=\"chip\" data-cat=\"").append(esc(cat))
              .append("\" onclick=\"setCat('").append(escJs(cat)).append("')\">")
              .append(esc(cat)).append("</button>\n");
        }
        sb.append("</div>\n")
          .append("<a class=\"random-btn\" href=\"#\" onclick=\"randomMonument();return false;\">🎲 Случайный памятник</a>\n")
          .append("</header>\n<main>\n<div class=\"grid\" id=\"grid\">\n");
        for (Monument m : monuments) {
            sb.append(card(m));
        }
        sb.append("</div>\n<p id=\"notfound\" class=\"notfound\" hidden>Ничего не найдено 😕</p>\n");
        sb.append("</main>\n<footer>Учебный проект — сайт на Java (com.sun.net.httpserver)</footer>\n");
        sb.append("<script>\n")
          .append("let currentCat='';\n")
          .append("const allIds=[").append(jsIds(monuments)).append("];\n")
          .append("function setCat(c){currentCat=c;\n")
          .append("  document.querySelectorAll('.chip').forEach(b=>b.classList.toggle('active',b.dataset.cat===c));\n")
          .append("  applyFilters();}\n")
          .append("function applyFilters(){\n")
          .append("  const q=document.getElementById('search').value.toLowerCase();\n")
          .append("  let visible=0;\n")
          .append("  document.querySelectorAll('.card').forEach(function(card){\n")
          .append("    const okCat=!currentCat||card.dataset.cat===currentCat;\n")
          .append("    const okQ=!q||card.textContent.toLowerCase().includes(q);\n")
          .append("    const show=okCat&&okQ;\n")
          .append("    card.style.display=show?'':'none';\n")
          .append("    if(show)visible++;\n")
          .append("  });\n")
          .append("  document.getElementById('notfound').hidden=visible>0;\n")
          .append("}\n")
          .append("function randomMonument(){\n")
          .append("  const id=allIds[Math.floor(Math.random()*allIds.length)];\n")
          .append("  window.location.href='/monument/'+id;\n")
          .append("}\n")
          .append("</script>\n</body>\n</html>\n");
        return sb.toString();
    }

    private static String jsIds(List<Monument> monuments) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < monuments.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append('"').append(escJs(monuments.get(i).getId())).append('"');
        }
        return sb.toString();
    }

    private static String card(Monument m) {
        return "<a class=\"card\" data-cat=\"" + esc(m.getCategory()) + "\" href=\"/monument/"
                + esc(m.getId()) + "\">\n"
                + "<img src=\"/" + esc(m.getCover()) + "\" alt=\"" + esc(m.getName()) + "\" loading=\"lazy\">\n"
                + "<div class=\"card-body\">\n"
                + "<span class=\"badge\">" + esc(m.getCategory()) + "</span>\n"
                + "<h2>" + esc(m.getName()) + "</h2>\n"
                + "<p class=\"loc\">📍 " + esc(m.getLocation()) + "</p>\n"
                + "<p>" + esc(m.getShortDesc()) + "</p>\n"
                + "</div>\n</a>\n";
    }

    /** Страница памятника с фотогалереей. */
    public static String renderMonument(Monument m, List<Monument> all) {
        StringBuilder sb = new StringBuilder();
        sb.append(HEAD).append("<title>").append(esc(m.getName()))
          .append(" — энциклопедия памятников Беларуси</title></head>\n<body>\n");
        sb.append("<header class=\"hero small\">\n")
          .append("<a class=\"back\" href=\"/\">← Все памятники</a>\n")
          .append("<h1>").append(esc(m.getName())).append("</h1>\n")
          .append("<p class=\"subtitle\">").append(esc(m.getLocation())).append("</p>\n")
          .append("</header>\n<main class=\"article\">\n");

        // --- фотогалерея ---
        sb.append(gallery(m));

        // --- таблица характеристик ---
        sb.append("<table class=\"facts-table\">\n")
          .append("<tr><th>Категория</th><td>").append(esc(m.getCategory())).append("</td></tr>\n")
          .append("<tr><th>Год постройки</th><td>").append(esc(m.getFounded())).append("</td></tr>\n")
          .append("<tr><th>Статус</th><td>").append(esc(m.getStatus())).append("</td></tr>\n")
          .append("</table>\n<div class=\"text\">\n");
        for (String para : m.getDescription().split("\n")) {
            if (!para.isBlank()) {
                sb.append("<p>").append(esc(para)).append("</p>\n");
            }
        }
        sb.append("</div>\n<h2>Интересные факты</h2>\n<ul class=\"facts\">\n");
        for (String fact : m.getFacts()) {
            sb.append("<li>").append(esc(fact)).append("</li>\n");
        }
        sb.append("</ul>\n");

        // --- похожие памятники той же категории ---
        sb.append("<h2>Похожие памятники</h2>\n<div class=\"grid\">\n");
        boolean any = false;
        for (Monument other : all) {
            if (!other.getId().equals(m.getId()) && other.getCategory().equals(m.getCategory())) {
                sb.append(card(other));
                any = true;
            }
        }
        if (!any) {
            sb.append("<p class=\"notfound\">В этой категории пока один памятник</p>\n");
        }
        sb.append("</div>\n</main>\n<footer>Учебный проект — сайт на Java (com.sun.net.httpserver)</footer>\n");
        sb.append("</body>\n</html>\n");
        return sb.toString();
    }

    /** Галерея с листанием: стрелки, клавиатура, миниатюры, счётчик. */
    private static String gallery(Monument m) {
        StringBuilder sb = new StringBuilder();
        List<String> photos = m.getPhotos();
        sb.append("<div class=\"gallery\" id=\"gallery\">\n")
          .append("<div class=\"gallery-main\">\n")
          .append("<img id=\"gimg\" src=\"/").append(esc(photos.get(0))).append("\" alt=\"")
          .append(esc(m.getName())).append("\">\n");
        if (photos.size() > 1) {
            sb.append("<button class=\"gnav prev\" onclick=\"showPhoto(cur-1)\" aria-label=\"Назад\">‹</button>\n")
              .append("<button class=\"gnav next\" onclick=\"showPhoto(cur+1)\" aria-label=\"Вперёд\">›</button>\n")
              .append("<span class=\"gcount\" id=\"gcount\">1 / ").append(photos.size()).append("</span>\n");
        }
        sb.append("</div>\n");
        if (photos.size() > 1) {
            sb.append("<div class=\"thumbs\">\n");
            for (int i = 0; i < photos.size(); i++) {
                sb.append("<img class=\"thumb").append(i == 0 ? " active" : "")
                  .append("\" data-i=\"").append(i).append("\" src=\"/").append(esc(photos.get(i)))
                  .append("\" onclick=\"showPhoto(").append(i).append(")\" alt=\"фото ").append(i + 1).append("\">\n");
            }
            sb.append("</div>\n");
        }
        sb.append("</div>\n<script>\n")
          .append("const photos=[");
        for (int i = 0; i < photos.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append("'/").append(escJs(photos.get(i))).append("'");
        }
        sb.append("];\nlet cur=0;\n")
          .append("function showPhoto(i){\n")
          .append("  if(photos.length<2)return;\n")
          .append("  cur=(i+photos.length)%photos.length;\n")
          .append("  document.getElementById('gimg').src=photos[cur];\n")
          .append("  document.getElementById('gcount').textContent=(cur+1)+' / '+photos.length;\n")
          .append("  document.querySelectorAll('.thumb').forEach(t=>t.classList.toggle('active',+t.dataset.i===cur));\n")
          .append("}\n")
          .append("document.addEventListener('keydown',e=>{\n")
          .append("  if(e.key==='ArrowLeft')showPhoto(cur-1);\n")
          .append("  if(e.key==='ArrowRight')showPhoto(cur+1);\n")
          .append("});\n")
          .append("</script>\n");
        return sb.toString();
    }

    /** Страница 404. */
    public static String renderNotFound() {
        return HEAD + "<title>404 — не найдено</title></head>\n<body>\n"
                + "<main class=\"article\"><h1>404</h1><p>Такой страницы нет. "
                + "<a href=\"/\">Вернуться на главную</a></p></main>\n</body>\n</html>\n";
    }

    /** JSON-массив памятников для API. */
    public static String toJson(List<Monument> monuments) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < monuments.size(); i++) {
            Monument m = monuments.get(i);
            if (i > 0) sb.append(',');
            sb.append("{\"id\":\"").append(esc(m.getId()))
              .append("\",\"name\":\"").append(esc(m.getName()))
              .append("\",\"category\":\"").append(esc(m.getCategory()))
              .append("\",\"location\":\"").append(esc(m.getLocation()))
              .append("\",\"short\":\"").append(esc(m.getShortDesc()))
              .append("\",\"cover\":\"").append(esc(m.getCover()))
              .append("\"}");
        }
        return sb.append(']').toString();
    }
}
