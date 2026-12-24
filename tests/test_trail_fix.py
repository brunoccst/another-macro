"""fix-from-trail (trail_fix.py): made-up trails, no phone."""
import gzip
import json

from another_macro import cli, trail_fix

RUN = [
    {"t": 0, "k": "start", "macro": "demo-dungeon"},
    {"t": 10, "k": "fallback", "what": "map 2: chest at (0.500, 0.300) (no fixed path)", "key": "map 2 chest at (0.500, 0.300)", "map": 2, "kind": "searched"},
    {"t": 50, "k": "leg_end", "map": 2, "target": "chest 1", "pos": [0.52, 0.31]},
    {"t": 90, "k": "fallback", "what": "exit", "key": "exit", "map": 2},
    {"t": 99, "k": "end"},
]


def test_draft_finds_where_the_run_was_next():
    rows = trail_fix.draft(RUN)
    assert [r["key"] for r in rows] == ["map 2 chest at (0.500, 0.300)", "exit"]
    assert rows[0]["macro"] == "demo-dungeon"
    assert rows[0]["found"] == {"after": "leg_end", "map": 2, "pos": [0.52, 0.31]}
    assert rows[1]["found"] is None


def test_merge_counts_runs():
    entries = trail_fix.merge(trail_fix.draft(RUN) + trail_fix.draft(RUN[:3]))
    assert entries[0]["runs"] == 2 and entries[1]["runs"] == 1


def test_cli_reads_plain_and_gzip(tmp_path, capsys):
    (tmp_path / "a.jsonl").write_text("\n".join(json.dumps(e) for e in RUN) + "\nbroken\n")
    with gzip.open(tmp_path / "b.jsonl.gz", "wt") as f:
        f.write("\n".join(json.dumps(e) for e in RUN))
    assert cli.main(["fix-from-trail", str(tmp_path / "a.jsonl"), str(tmp_path / "b.jsonl.gz")]) == 0
    out = capsys.readouterr().out
    assert "runs: 2" in out and "demo-dungeon" in out


def test_no_fallbacks(tmp_path, capsys):
    (tmp_path / "a.jsonl").write_text(json.dumps(RUN[0]) + "\n")
    assert cli.main(["fix-from-trail", str(tmp_path / "a.jsonl")]) == 0
    assert "nothing to fix" in capsys.readouterr().out


def test_first_run_of_an_unchecked_map_gives_the_values_to_store():
    events = [
        {"k": "start", "macro": "industrial-ruins"},
        {"k": "fit", "dungeon": "Industrial Ruins", "map": 1, "title": "Industrial Ruins Area A", "party": [0.65, 0.62],
         "fit": [1.0, 0.01, 0.01]},
        {"k": "stop", "dungeon": "Industrial Ruins", "map": 1, "target": "chest 1", "opened": True, "party": [0.6, 0.4]},
        {"k": "exit_taken", "dungeon": "Industrial Ruins", "map": 1, "party": [0.35, 0.5]},
    ]
    [row] = trail_fix.learned(events)
    assert row["lined_up"] and row["values"]["arrival"] == [0.654, 0.62] and row["values"]["segs"][0] == [0.401, 0.422, 0.602]
    assert row["stops"][0]["opened"] and row["exit_taken"] == [0.35, 0.5]
    assert "walk_scale" not in row["values"]
    assert "unchecked" in trail_fix.render_learned([row])


def test_ways_found_through_doors_are_printed_as_to_values():
    events = [{"k": "start", "macro": "made-up"},
              {"k": "way_found", "dungeon": "Made Up", "map": "Gate Town", "door": [0.4, 0.5], "to": "Old Yard"},
              {"k": "way_found", "dungeon": "Made Up", "map": "Gate Town", "door": [0.4, 0.5], "to": "Stone Hall"}]
    out = trail_fix.render_ways(trail_fix.ways(events))
    assert 'door: {at: [0.4, 0.5], to: "Stone Hall"}' in out and "Old Yard" not in out
    assert trail_fix.render_ways([]) == ""
