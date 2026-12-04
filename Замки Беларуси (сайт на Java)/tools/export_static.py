#!/usr/bin/env python3
"""
Экспортёр статической копии сайта «Энциклопедия памятников Беларуси».

В песочнице нет полноценного JDK, поэтому для предпросмотра сайт
раздаётся статически. Скрипт читает тот же web/data/monuments.tsv
и web/img/<id>-<n>.jpg, что и Java-сервер, и генерирует web_static/.

Запуск:  python3 tools/export_static.py
"""
import html
import random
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


def load_monuments():
    monuments = []
    lines = (WEB / "data" / "monuments.tsv").read_text(encoding="utf-8").splitlines()
    for line in lines:
        if not line.strip() or line.startswith("id\t"):
            continue
        f = line.split("\t")
        mid = f[0]
        photos = sorted((WEB / "img").glob(f"{mid}-*.jpg"),
                        key=lambda p: int(p.stem.split("-")[-1]))
        monuments.append({
            "id": mid, "name": f[1], "category": f[2], "location": f[3],
            "founded": f[4], "status": f[5], "short": f[6],
            "desc": f[7].replace("\\n", "\n"), "facts": f[8].split(" | "),
            "photos": [f"img/{p.name}" for p in photos],
        })
    return monuments


def esc_js(s):
    return html.escape(s).replace("'", "\\'")


def card(m):
    cover = m["photos"][0] if m["photos"] else "img/no-photo.jpg"
    return (f'<a class="card" data-cat="{html.escape(m["category"])}" href="/monument/{html.escape(m["id"])}/">\n'
            f'<img src="/{html.escape(cover)}" alt="{html.escape(m["name"])}" loading="lazy">\n'
            f'<div class="card-body">\n<span class="badge">{html.escape(m["category"])}</span>\n'
            f'<h2>{html.escape(m["name"])}</h2>\n'
            f'<p class="loc">📍 {html.escape(m["location"])}</p>\n'
            f'<p>{html.escape(m["short"])}</p>\n</div>\n</a>\n')


INDEX_JS = """<script>
let currentCat='';
const allIds=[__IDS__];
function setCat(c){
  currentCat=c;
  document.querySelectorAll('.chip').forEach(b=>b.classList.toggle('active',b.dataset.cat===c));
  applyFilters();
}
function applyFilters(){
  const q=document.getElementById('search').value.toLowerCase();
  let visible=0;
  document.querySelectorAll('.card').forEach(function(card){
    const okCat=!currentCat||card.dataset.cat===currentCat;
    const okQ=!q||card.textContent.toLowerCase().includes(q);
    const show=okCat&&okQ;
    card.style.display=show?'':'none';
    if(show)visible++;
  });
  document.getElementById('notfound').hidden=visible>0;
}
function randomMonument(){
  const id=allIds[Math.floor(Math.random()*allIds.length)];
  window.location.href='/monument/'+id+'/';
}
</script>
</body>
</html>
"""


def render_index(monuments, categories):
    cats = "<button class=\"chip active\" data-cat=\"\" onclick=\"setCat('')\">Все</button>\n"
    for c in categories:
        cats += (f'<button class="chip" data-cat="{html.escape(c)}" '
                 f'onclick="setCat(\'{esc_js(c)}\')">{html.escape(c)}</button>\n')
    ids = ",".join(f'"{esc_js(m["id"])}"' for m in monuments)
    parts = [HEAD, "<title>Энциклопедия памятников Беларуси</title></head>\n<body>\n",
             '<header class="hero">\n<h1>🏛️ Энциклопедия памятников Беларуси</h1>\n',
             f'<p class="subtitle">{len(monuments)} замков, крепостей, храмов, мемориалов и достопримечательностей</p>\n',
             '<input id="search" type="text" placeholder="🔍 Поиск по памятникам..." oninput="applyFilters()">\n',
             f'<div class="filters" id="filters">\n{cats}</div>\n',
             '<a class="random-btn" href="#" onclick="randomMonument();return false;">🎲 Случайный памятник</a>\n',
             '</header>\n<main>\n<div class="grid" id="grid">\n']
    parts += [card(m) for m in monuments]
    parts.append('</div>\n<p id="notfound" class="notfound" hidden>Ничего не найдено 😕</p>\n')
    parts.append('</main>\n<footer>Учебный проект — сайт на Java (com.sun.net.httpserver)</footer>\n')
    parts.append(INDEX_JS.replace("__IDS__", ids))
    return "".join(parts)


GALLERY_JS = """<script>
const photos=[__PHOTOS__];
let cur=0;
function showPhoto(i){
  if(photos.length<2)return;
  cur=(i+photos.length)%photos.length;
  document.getElementById('gimg').src=photos[cur];
  document.getElementById('gcount').textContent=(cur+1)+' / '+photos.length;
  document.querySelectorAll('.thumb').forEach(t=>t.classList.toggle('active',+t.dataset.i===cur));
}
document.addEventListener('keydown',e=>{
  if(e.key==='ArrowLeft')showPhoto(cur-1);
  if(e.key==='ArrowRight')showPhoto(cur+1);
});
</script>
"""


def gallery(m):
    photos = m["photos"]
    parts = ['<div class="gallery" id="gallery">\n<div class="gallery-main">\n',
             f'<img id="gimg" src="/{html.escape(photos[0])}" alt="{html.escape(m["name"])}">\n']
    if len(photos) > 1:
        parts.append('<button class="gnav prev" onclick="showPhoto(cur-1)" aria-label="Назад">‹</button>\n'
                     '<button class="gnav next" onclick="showPhoto(cur+1)" aria-label="Вперёд">›</button>\n'
                     f'<span class="gcount" id="gcount">1 / {len(photos)}</span>\n')
    parts.append('</div>\n')
    if len(photos) > 1:
        parts.append('<div class="thumbs">\n')
        for i, p in enumerate(photos):
            active = " active" if i == 0 else ""
            parts.append(f'<img class="thumb{active}" data-i="{i}" src="/{html.escape(p)}" '
                         f'onclick="showPhoto({i})" alt="фото {i + 1}">\n')
        parts.append('</div>\n')
    parts.append('</div>\n')
    photos_js = ",".join(f"'/{esc_js(p)}'" for p in photos)
    parts.append(GALLERY_JS.replace("__PHOTOS__", photos_js))
    return "".join(parts)


def render_monument(m, all_monuments):
    parts = [HEAD, f'<title>{html.escape(m["name"])} — энциклопедия памятников Беларуси</title></head>\n<body>\n',
             '<header class="hero small">\n<a class="back" href="/">← Все памятники</a>\n',
             f'<h1>{html.escape(m["name"])}</h1>\n',
             f'<p class="subtitle">{html.escape(m["location"])}</p>\n</header>\n',
             '<main class="article">\n']
    parts.append(gallery(m))
    parts.append('<table class="facts-table">\n'
                 f'<tr><th>Категория</th><td>{html.escape(m["category"])}</td></tr>\n'
                 f'<tr><th>Год постройки</th><td>{html.escape(m["founded"])}</td></tr>\n'
                 f'<tr><th>Статус</th><td>{html.escape(m["status"])}</td></tr>\n</table>\n'
                 '<div class="text">\n')
    for para in m["desc"].split("\n"):
        if para.strip():
            parts.append(f"<p>{html.escape(para)}</p>\n")
    parts.append('</div>\n<h2>Интересные факты</h2>\n<ul class="facts">\n')
    parts += [f"<li>{html.escape(fact)}</li>\n" for fact in m["facts"]]
    parts.append('</ul>\n<h2>Похожие памятники</h2>\n<div class="grid">\n')
    related = [o for o in all_monuments if o["id"] != m["id"] and o["category"] == m["category"]]
    if related:
        parts += [card(o) for o in related]
    else:
        parts.append('<p class="notfound">В этой категории пока один памятник</p>\n')
    parts.append('</div>\n</main>\n<footer>Учебный проект — сайт на Java (com.sun.net.httpserver)</footer>\n</body>\n</html>\n')
    return "".join(parts)


def main():
    monuments = load_monuments()
    categories = list(dict.fromkeys(m["category"] for m in monuments))
    if OUT.exists():
        shutil.rmtree(OUT)
    (OUT / "monument").mkdir(parents=True)
    shutil.copy(WEB / "style.css", OUT / "style.css")
    shutil.copytree(WEB / "img", OUT / "img")
    (OUT / "index.html").write_text(render_index(monuments, categories), encoding="utf-8")
    for m in monuments:
        d = OUT / "monument" / m["id"]
        d.mkdir(parents=True)
        (d / "index.html").write_text(render_monument(m, monuments), encoding="utf-8")
    print(f"Статическая версия готова: {OUT} ({len(monuments)} памятников, категорий: {len(categories)})")


if __name__ == "__main__":
    main()
