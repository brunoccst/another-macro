"""The clickable page (docs/try): its button pictures are the app's own, and every file it asks for is there."""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
TRY = ROOT / "docs" / "try"
ART = ROOT / "android" / "app" / "src" / "main" / "res" / "drawable-nodpi"


def test_buttons_are_the_apps():
    pictures = list((TRY / "art").glob("overlay_*.webp"))
    assert pictures
    for picture in pictures:
        assert picture.read_bytes() == (ART / picture.name).read_bytes(), f"{picture.name} is not the app's button"


def test_every_file_the_page_asks_for_is_there():
    page = (TRY / "frostveil.js").read_text(encoding="utf-8")
    clips = re.search(r"clips: \[(.*?)\]", page).group(1)
    loops = re.search(r"loops: \{(.*?)\}", page).group(1)
    for name in re.findall(r'"(\w+)"', clips) + re.findall(r"(\w+):", loops):
        assert (TRY / "sound" / f"{name}.mp3").stat().st_size, name
    index = (TRY / "index.html").read_text(encoding="utf-8")
    for name in re.findall(r'(?:src|href)="([\w./]+\.(?:js|css|webp))"', index):
        assert (TRY / name).is_file(), name


def test_the_page_is_linked():
    assert "another-macro/try/" in (ROOT / "README.md").read_text(encoding="utf-8")
    assert 'href="try/' in (ROOT / "docs" / "index.html").read_text(encoding="utf-8")
