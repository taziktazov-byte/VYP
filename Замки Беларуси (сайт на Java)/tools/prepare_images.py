#!/usr/bin/env python3
"""Раскладывает исходники из image-search/ в web/img/<id>-<n>.jpg и сжимает их."""
import shutil
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT.parent / "image-search"
IMG = ROOT / "web" / "img"

# id -> список файлов-источников (по 3 фото на памятник)
PLAN = {
    "mir": ["web/img/mir.jpg", "mir-castle-belarus-different-views-tower-2.jpg", "mir-castle-belarus-different-views-tower-3.jpg"],
    "nesvizh": ["web/img/nesvizh.jpg", "nesvizh-radziwill-palace-belarus-courtya-1.jpg", "nesvizh-radziwill-palace-belarus-courtya-2.jpg"],
    "brest": ["web/img/brest.jpg", "brest-fortress-belarus-museum-holmsk-gat-1.jpg", "brest-fortress-belarus-museum-holmsk-gat-2.jpg"],
    "lida": ["web/img/lida.jpg", "lida-castle-belarus-courtyard-view-1.jpg", "lida-castle-belarus-courtyard-view-2.jpg"],
    "grodno": ["web/img/grodno.jpg", "grodno-old-castle-belarus-interior-museu-2.jpg", "grodno-old-castle-belarus-interior-museu-4.jpg"],
    "kossava": ["web/img/kossava.jpg", "kossava-puslovsky-palace-belarus-differe-1.jpg", "kossava-puslovsky-palace-belarus-differe-3.jpg"],
    "novogrudok": ["web/img/novogrudok.jpg", "novogrudok-castle-belarus-shchitovka-tow-1.jpg", "novogrudok-castle-belarus-shchitovka-tow-3.jpg"],
    "golshaany": ["web/img/golshaany.jpg", "golshany-castle-belarus-towers-ruins-fac-1.jpg", "golshany-castle-belarus-towers-ruins-fac-3.jpg"],
    "kreva": ["kreva-castle-ruins-belarus-round-tower-1.jpg", "kreva-castle-ruins-belarus-round-tower-2.jpg", "kreva-castle-ruins-belarus-round-tower-3.jpg"],
    "ruzhany": ["ruzhany-palace-belarus-sapieha-palace-ru-1.jpg", "ruzhany-palace-belarus-sapieha-palace-ru-3.jpg", "ruzhany-palace-belarus-sapieha-palace-ru-4.jpg"],
    "bobruisk": ["bobruisk-fortress-belarus-bastion-1.jpg", "bobruisk-fortress-belarus-bastion-2.jpg", "bobruisk-fortress-belarus-bastion-4.jpg"],
    "gervyaty": ["gervyaty-church-belarus-wooden-church-th-1.jpg", "gervyaty-church-belarus-wooden-church-th-3.jpg", "gervyaty-church-belarus-wooden-church-th-4.jpg"],
    "kolozha": ["kolozha-church-grodno-belarus-boris-and--1.jpg", "kolozha-church-grodno-belarus-boris-and--2.jpg", "kolozha-church-grodno-belarus-boris-and--4.jpg"],
    "hatyn": ["khatyn-memorial-belarus-eternal-flame-me-1.jpg", "khatyn-memorial-belarus-eternal-flame-me-2.jpg", "khatyn-memorial-belarus-eternal-flame-me-4.jpg"],
    "kurganslavy": ["kurgan-slavy-belarus-memorial-hill-minsk-1.jpg", "kurgan-slavy-belarus-memorial-hill-minsk-2.jpg", "kurgan-slavy-belarus-memorial-hill-minsk-3.jpg"],
    "natlib": ["national-library-of-belarus-minsk-diamon-1.jpg", "national-library-of-belarus-minsk-diamon-2.jpg", "national-library-of-belarus-minsk-diamon-4.jpg"],
    "opera": ["bolshoi-opera-and-ballet-theatre-minsk-b-1.jpg", "bolshoi-opera-and-ballet-theatre-minsk-b-2.jpg", "bolshoi-opera-and-ballet-theatre-minsk-b-4.jpg"],
}

MAX_W = 1280
QUALITY = 82


def resolve(rel):
    p = ROOT / rel
    if p.exists():
        return p
    return SRC / rel


def main():
    IMG.mkdir(parents=True, exist_ok=True)
    for old in IMG.glob("*.jpg"):
        old.unlink()
    total = 0
    for mid, files in PLAN.items():
        for i, rel in enumerate(files, start=1):
            src = resolve(rel)
            if not src.exists():
                print(f"!! нет файла: {rel}")
                continue
            dst = IMG / f"{mid}-{i}.jpg"
            with Image.open(src) as im:
                im = im.convert("RGB")
                if im.width > MAX_W:
                    im = im.resize((MAX_W, int(im.height * MAX_W / im.width)), Image.LANCZOS)
                im.save(dst, "JPEG", quality=QUALITY, optimize=True)
            total += 1
    print(f"Готово: {total} фото в {IMG}")


if __name__ == "__main__":
    main()
