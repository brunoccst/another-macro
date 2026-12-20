# Doc templates

Page layouts for the docs of this repository, and the doc set every macro needs. Read this before
you write or change a page in `docs/knowledge-base/`. `tests/test_docs_set.py` checks the doc set.

Rules for every page: one H1; the first paragraph says what the page covers and when to read it;
dates are `YYYY-MM-DD`; links are relative; write "the user", never a name; text only, no images.

## Doc set per macro

| Macro | Required docs |
|---|---|
| Dungeon (`macros/dungeon/<d>.yaml`) | `docs/knowledge-base/external/dungeons/<d>.md` (wiki facts, [external-dungeon.md](external-dungeon.md)), `docs/knowledge-base/learned/dungeons/<d>.md` (phone notes, [learned-dungeon.md](learned-dungeon.md)), icons page(s) `learned/dungeons/<d>-icons.md`, or one per area `<d>-<area>-icons.md` ([icons.md](icons.md)), and a row in `docs/knowledge-base/learned/dungeons/README.md` |
| Daily, game or basic macro | a row in `docs/macros.md` and `macros/README.md`; a learned topic page ([learned-topic.md](learned-topic.md)) when it depends on game behaviour |

Every dungeon macro is also in `docs/macros.md` and `docs/fixed-paths-audit.md`.

A doc may be missing only when the dungeon's row in `learned/dungeons/README.md` says
`not shared yet` in that column, with what the user needs to share (the wiki page, the maps).

## Templates

| Page | Template |
|---|---|
| Wiki fact page (any) | [external-page.md](external-page.md) |
| Wiki page of a dungeon | [external-dungeon.md](external-dungeon.md) |
| Phone notes of a dungeon | [learned-dungeon.md](learned-dungeon.md) |
| Icons of a dungeon's area maps | [icons.md](icons.md) |
| Phone notes of a topic (not a dungeon) | [learned-topic.md](learned-topic.md) |

Every page under `docs/knowledge-base/external/` has its `Source:` line first (the test checks it).
