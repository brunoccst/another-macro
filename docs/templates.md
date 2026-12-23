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

No section is ever left out: one with nothing in it says so (see below). The dungeon's row says
`not shared yet`, with what the user needs to share (the wiki page, the maps).

## Dungeon page

Every dungeon page, and the pages a family of dungeons shares, has the same headings in the same order
and the same table columns. `tests/test_docs_set.py` checks this.

```markdown
# <Dungeon>

What this page covers and when to read it.

## From the wiki

Source: <site>, page "<name>", revision <number>, saved <YYYY-MM-DD>. Facts only; no game art.

### Overview

| Fact | Value |
|---|---|
| Era tab | |
| Recommended level | |
| Required character | |
| Story character | |
| Entry cost | |
| Cat Express Ticket | |
| Completion reward slots | |

### Maps

| # | Regular name | Rare name | Chests | Notes |
|---|---|---|---|---|

### Every item spot

| Map | Spot | Where | Hard | Very Hard |
|---|---|---|---|---|

### Fights

| Enemy | Type | Map | Hard lv | Very Hard lv | Weak | Resist | Absorb | HP | Speed | Drops |
|---|---|---|---|---|---|---|---|---|---|---|

### Special rules
### Completion rewards
### Open questions

## Found on the phone

Last phone check: <YYYY-MM-DD>.

### How it is entered
### Route per map

| Map | Spot | Phone x, y | Seen | Note |
|---|---|---|---|---|

### What the macro's checks are based on
### Fallbacks left
### Open questions
### History

## Icons on the area maps

Source: what picture it came from and when the user shared it (the image is never saved).

### Conversion
### Map 1, <name>

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|

| Street row (y) | Parts (x from to) |
|---|---|

| Between rows (y) | Stairs (x) |
|---|---|

### Against the stored data
### Open questions
```

Rules:

- **One spot per row.** Three chests are three rows.
- **`-` means the source gives nothing.** The first seven Overview rows are fixed; more rows may follow.
- **One `###` section per map** under the icons, named `Map <n>, <name>` (`World <name>` where the dungeon has
  worlds), with its icon, streets and stairs tables. A table that can't be filled is a line starting
  `Streets:` or `Stairs:` saying why. A map with no picture is one line.
- A picture that can't be converted to phone coordinates uses the column `Picture x, y`, and Conversion
  says why.
- Tables go only where the template has one. A section with nothing to say keeps its heading and says so in
  one line.
- A page never tested on the phone keeps `## Found on the phone` with the single line
  `Not checked on the phone yet.` A page with no picture keeps `## Icons on the area maps` with the single
  line `No picture of the area maps yet.` `docs/progress.md` counts neither as done.
- **Special cases** are extra `###` sections at the end of the `##` section they belong to, their heading
  starting `Extra:` (for example `### Extra: Fishing pond`). Tables inside them are free.
- Where the facts are shared by a family of dungeons, the section holds one link to the shared page's
  section. A shared page with nothing to share in a section says `Different per dungeon: see its page.`
- History holds dated run notes, newest first. Trim a note once a later one supersedes it.

## Topic page

```markdown
# <Topic>

What this page covers and when to read it.

## From the wiki

Source: <site>, page "<name>", revision <number>, saved <YYYY-MM-DD>. Facts only; no game art.

## Found on the phone

Each fact with the date it was seen.
```
