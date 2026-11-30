# 🏰 Энциклопедия замков Беларуси — сайт на Java

Небольшой веб-сайт-энциклопедия о 8 замках и крепостях Беларуси, написанный
на **чистом Java** (встроенный HTTP-сервер `com.sun.net.httpserver`), без внешних
зависимостей и фреймворков.

## Возможности
- главная страница с карточками всех замков и живым поиском;
- страница каждого замка (фото, год постройки, статус, описание, интересные факты);
- JSON API: `GET /api/castles?q=мир` — поиск замков;
- статика (`/style.css`, `/img/*`) отдаётся самим сервером.

## Структура
```
src/Castle.java         — модель замка
src/CastleData.java     — загрузка данных из TSV + поиск
src/HtmlRenderer.java   — генерация HTML/JSON
src/CastleServer.java   — HTTP-сервер и маршрутизация
web/data/castles.tsv    — данные о замках (единый источник для сайта)
web/style.css           — стили
web/img/                — фотографии замков
tools/export_static.py  — экспорт статической копии сайта в web_static/
web_static/             — статическая версия (для предпросмотра без JDK)
```

## Запуск (нужен JDK 11+)
```bash
cd "Замки Беларуси (сайт на Java)"
javac -d out src/*.java
java -cp out CastleServer 8080
# затем открыть http://localhost:8080
```

## Статическая версия (без компиляции Java)
```bash
python3 tools/export_static.py   # создаст web_static/
# раздать web_static/ любым статическим сервером, например:
#   python3 -m http.server 8080 -d web_static
```
