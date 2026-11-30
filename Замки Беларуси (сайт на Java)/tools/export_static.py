#!/usr/bin/env python3
"""
Экспортёр статической копии сайта «Энциклопедия замков Беларуси».

В песочнице нет полноценного JDK, поэтому для предпросмотра сайт
раздаётся статически (jwebserver). Этот скрипт читает тот же
web/data/castles.tsv, что и Java-сервер, и генерирует web_static/.

Запуск:  python3 tools/export_static.py
"""
import html
import shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
WEB = ROOT / "web"
OUT = ROOT / "web_static"

HEAD = """<!DOCTYPE html>
<html lang="ru">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<link rel="stylesheet" href="/style.css">
"""


def load_castles():
    castles = []
    lines = (WEB / "data" / "castles.tsv").read_text(encoding="utf-8").splitlines()
    for line in lines:
        if not line.strip() or line.startswith("id\t"):
            continue
        f = line.split("\t")
        castles.append({
            "id": f[0], "name": f[1], "location": f[2], "founded": f[3],
            "status": f[4], "image": f[5], "short": f[6],
            "desc": f[7].replace("\\n", "\n"), "facts": f[8].split(" | "),
        })
    return castles


def card(c):
    return (f'<a class="card" href="/castle/{html.escape(c["id"])}/">\n'
            f'<img src="/{html.escape(c["image"])}" alt="{html.escape(c["name"])}">\n'
            f'<div class="card-body">\n<h2>{html.escape(c["name"])}</h2>\n'
            f'<p class="loc">📍 {html.escape(c["location"])}</p>\n'
            f'<p>{html.escape(c["short"])}</p>\n</div>\n</a>\n')


SEARCH_JS = """<script>
function doSearch(){
  const q=document.getElementById('search').value.toLowerCase();
  let visible=0;
  document.querySelectorAll('.card').forEach(function(card){
    const match=card.textContent.toLowerCase().includes(q);
    card.style.display=match?'':'none';
    if(match)visible++;
  });
  document.getElementById('notfound').hidden=visible>0;
}
</script>
</body>
</html>
"""


def render_index(castles):
    parts = [HEAD, "<title>Энциклопедия замков Беларуси</title></head>\n<body>\n",
             '<header class="hero">\n<h1>🏰 Энциклопедия замков Беларуси</h1>\n',
             '<p class="subtitle">Восемь легендарных крепостей, дворцов и замков нашей страны</p>\n',
             '<input id="search" type="text" placeholder="🔍 Поиск по замкам..." oninput="doSearch()">\n',
             '</header>\n<main>\n<div class="grid" id="grid">\n']
    parts += [card(c) for c in castles]
    parts.append('</div>\n<p id="notfound" class="notfound" hidden>Ничего не найдено 😕</p>\n')
    parts.append('</main>\n<footer>Учебный проект — сайт на Java (com.sun.net.httpserver)</footer>\n')
    parts.append(SEARCH_JS)
    return "".join(parts)


def render_castle(c, all_castles):
    parts = [HEAD, f'<title>{html.escape(c["name"])} — замки Беларуси</title></head>\n<body>\n',
             '<header class="hero small">\n<a class="back" href="/">← Все замки</a>\n',
             f'<h1>{html.escape(c["name"])}</h1>\n',
             f'<p class="subtitle">{html.escape(c["location"])}</p>\n</header>\n',
             '<main class="article">\n',
             f'<img class="main-photo" src="/{html.escape(c["image"])}" alt="{html.escape(c["name"])}">\n',
             '<table class="facts-table">\n<tr><th>Год постройки</th><td>'
             f'{html.escape(c["founded"])}</td></tr>\n'
             f'<tr><th>Статус</th><td>{html.escape(c["status"])}</td></tr>\n</table>\n',
             '<div class="text">\n']
    for para in c["desc"].split("\n"):
        if para.strip():
            parts.append(f"<p>{html.escape(para)}</p>\n")
    parts.append('</div>\n<h2>Интересные факты</h2>\n<ul class="facts">\n')
    parts += [f"<li>{html.escape(fact)}</li>\n" for fact in c["facts"]]
    parts.append('</ul>\n<h2>Другие замки</h2>\n<div class="grid">\n')
    parts += [card(o) for o in all_castles if o["id"] != c["id"]]
    parts.append('</div>\n</main>\n<footer>Учебный проект — сайт на Java (com.sun.net.httpserver)</footer>\n</body>\n</html>\n')
    return "".join(parts)


def main():
    castles = load_castles()
    if OUT.exists():
        shutil.rmtree(OUT)
    (OUT / "castle").mkdir(parents=True)
    shutil.copy(WEB / "style.css", OUT / "style.css")
    shutil.copytree(WEB / "img", OUT / "img")
    (OUT / "index.html").write_text(render_index(castles), encoding="utf-8")
    for c in castles:
        d = OUT / "castle" / c["id"]
        d.mkdir(parents=True)
        (d / "index.html").write_text(render_castle(c, castles), encoding="utf-8")
    print(f"Статическая версия сайта готова: {OUT} ({len(castles)} замков)")


if __name__ == "__main__":
    main()
