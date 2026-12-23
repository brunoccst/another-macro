"""docs/progress.md: its generated tables match the repo."""
from another_macro import progress


def test_progress_page_is_up_to_date():
    text = progress.PAGE.read_text(encoding="utf-8")
    assert progress.render(text) == text, "run `another-macro progress --write`"
