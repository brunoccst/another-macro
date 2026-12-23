"""docs/progress.md: its generated tables match the repo."""
from another_macro import progress


def test_progress_page_is_up_to_date():
    text = progress.PAGE.read_text(encoding="utf-8")
    assert progress.render(text) == text, "run `another-macro progress --write`"


def test_a_section_that_only_says_there_is_nothing_does_not_count():
    empty = ["## Found on the phone", "", "Not checked on the phone yet.", "", "## Icons on the area maps", "",
             "No picture of the area maps yet."]
    assert not progress.has_section(empty, progress.PHONE)
    assert not progress.has_section(empty, progress.ICONS)
    assert progress.has_section(["## Found on the phone", "", "Seen 2026-12-23."], progress.PHONE)
