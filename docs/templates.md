# Doc templates

Page layouts for the knowledge base and the doc set every macro needs. Read this before you write
or change a page in `docs/knowledge-base/`. `tests/test_docs_set.py` checks the doc set.

Rules for every page: one H1; the first paragraph says what the page covers and when to read it;
dates are `YYYY-MM-DD`; links are relative; write "the user", never a name; text only, no images.

## Doc set per macro

| Macro | Required docs |
|---|---|
| Dungeon (`macros/dungeon/<d>.yaml`) | one page `docs/knowledge-base/dungeons/<d>.md` with the three sections below, and a row in `docs/knowledge-base/dungeons/README.md` |
| Daily, game or basic macro | a row in `docs/macros.md`; notes on a topic page when it depends on game behaviour |

A dungeon section may be missing only when the dungeon's row says `not shared yet`, with what the
user needs to share (the wiki page, the maps).

## Dungeon page

```markdown
# <Dungeon>

What this page covers and when to read it.

## From the wiki

Source: <site>, page "<name>", revision <number>, saved <YYYY-MM-DD>. Facts only; no game art.

### Overview
### Maps
### Every item spot
### Fights
### Special rules
### Completion rewards
### Open questions

## Found on the phone

Last phone check: <YYYY-MM-DD>.

### How it is entered
### Route per map
### What the macro's checks are based on
### Fallbacks left
### Open questions
### History

## Icons on the area maps

Source: what picture it came from and when the user shared it (the image is never saved).

### Conversion
### <Map name>

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|

### Against the stored data
```

History holds dated run notes, newest first. Trim a note once a later one supersedes it.

## Topic page

```markdown
# <Topic>

What this page covers and when to read it.

## From the wiki

Source: <site>, page "<name>", revision <number>, saved <YYYY-MM-DD>. Facts only; no game art.

## Found on the phone

Each fact with the date it was seen.
```
