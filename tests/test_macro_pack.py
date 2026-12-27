"""The macro pack the app downloads: every macro loads and finds what it needs."""
import re
import zipfile

import yaml

from another_macro import macro_pack
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def test_macros_have_no_problems():
    assert macro_pack.check() == []


def test_pack_layout(tmp_path):
    out = tmp_path / "macros.zip"
    macro_pack.build(out, commit="abc1234", branch="main")
    names = set(zipfile.ZipFile(out).namelist())
    assert "macros/basic/watch-ad.yaml" in names
    assert "macros/basic/grind-battles.yaml" in names
    assert "templates/common/library.yaml" in names
    # the data the app's built-in steps read
    assert "macros/dungeon/dogma-tower.yaml" in names  # with its dungeon: block
    assert "templates/another_dungeon/walk.yaml" in names
    assert "templates/cat_scratchbook/riddles.yaml" in names
    # never Python code
    assert not any(n.endswith(".py") for n in names)


def test_ads_go_through_watch_ad():
    all_macros = macro_pack.macros()
    for name in ["start-game", "daily-ads", "shop-ad"]:
        _, spec = all_macros[name]
        runs = []
        for acts in spec["handlers"].values():
            runs += macro_pack._runs(acts)
        assert "watch-ad" in runs, name


def test_only_the_daily_routine_opens_the_game():
    # start-game is the one macro that launches it. Besides the routine, only the macros with
    # commercials run it, and only once a commercial of this run took the game away.
    all_macros = macro_pack.macros()
    runners, launchers = set(), set()
    for name, (f, spec) in all_macros.items():
        text = f.read_text(encoding="utf-8")
        if re.search(r"^\s*-\s*(run: start-game|start-game)\s*$|macro: start-game\b", text, re.M):
            runners.add(name)
        if re.search(r"^\s*-\s*launch:", text, re.M):
            launchers.add(name)
    assert launchers == {"start-game"}
    assert runners == {"daily-routine", "daily-ads", "shop-ad"}
    for name in ("daily-ads", "shop-ad"):
        assert "stats.ads_started == 0" in all_macros[name][0].read_text(encoding="utf-8"), name


def test_no_character_names():
    # macros stay generic: party slots and skill numbers, never who is in the party (a dungeon's
    # `requires:` is the game's own entry rule, which the run checks, not the user's party)
    for f, _ in macro_pack.macros().values():
        text = "\n".join(ln for ln in f.read_text(encoding="utf-8").lower().splitlines() if not ln.strip().startswith("requires:"))
        assert "verdanta" not in text and "poporo" not in text, f


def test_check_catches_unknown_macro(tmp_path):
    (tmp_path / "macros" / "daily").mkdir(parents=True)
    (tmp_path / "macros" / "daily" / "x.yaml").write_text(yaml.safe_dump({
        "name": "x", "group": "daily", "screens": [], "handlers": {"field": [{"run": "nope"}]},
    }))
    assert any("unknown macro 'nope'" in p for p in macro_pack.check(tmp_path))


def _flat(acts):
    for a in acts or []:
        yield a
        for k in ("then", "else", "do"):
            yield from _flat(a.get(k) if k != "do" else (a.get("repeat") or {}).get("do"))


def test_watch_ad_closes_google_play_sheet():
    # a commercial can open a Google Play app sheet by itself: watch-ad must not take that for the
    # end of the commercials, close it with Back only (never a tap while Play is in front); only
    # functions every app build has (the pack reaches older apps too)
    _, spec = macro_pack.macros()["watch-ad"]
    play = [a for a in spec["unknown"] if "install" in str(a.get("if", ""))]
    assert play, "watch-ad has no Google Play step"
    in_play = list(_flat(play[0]["then"]))
    assert any(a.get("back") for a in in_play)
    assert not any("tap" in a or "tap_exact" in a for a in in_play)
    assert "play_in_front" not in str(spec)
    after = list(_flat(play[0]["else"]))
    assert not any("tap" in a or "tap_exact" in a for a in after)
    assert any("commercials are over" in str(a.get("stop", "")) for a in after)


def test_check_catches_dotted_option_and_unknown_uses(tmp_path):
    (tmp_path / "macros" / "daily").mkdir(parents=True)
    (tmp_path / "macros" / "daily" / "x.yaml").write_text(yaml.safe_dump({
        "name": "x", "group": "daily", "screens": [], "uses": ["nope"],
        "params": {"battle.skill_1": {"default": "auto"}},
    }))
    problems = macro_pack.check(tmp_path)
    assert any("unknown macro 'nope'" in p for p in problems)
    assert any("'battle.skill_1'" in p for p in problems)


def test_dungeons_take_battle_options_from_the_battle_macro():
    # the dungeon macros don't declare the battle skills: the app adds battle.skill_1..4 to their
    # options from the basic macro battle (InnerParams); only the boss has its own
    for name, (_, spec) in macro_pack.macros().items():
        if spec.get("group") == "dungeon":
            assert not any(str(k).startswith("skill_") for k in spec.get("params") or {}), name


def test_every_dungeon_macro_goes_to_the_door_by_itself():
    # the user's rule: every dungeon macro gets to the Another Dungeon door from anywhere on the
    # field (DungeonDoor.kt), behind one switch that is on by default
    found = 0
    for name, (_, spec) in macro_pack.macros().items():
        handlers = yaml.safe_dump(spec.get("handlers") or {})
        if spec.get("group") != "dungeon" or not ("another_dungeon" in handlers or "phantom_crystal" in handlers):
            continue
        found += 1
        opt = (spec.get("params") or {}).get("go_to_door")
        assert opt, f"{name}: no go_to_door option"
        assert opt.get("type") == "bool" and opt.get("default") is True, f"{name}: go_to_door must be a switch, on by default"
    assert found >= 6


def test_every_dungeon_macro_offers_part_runs():
    # AGENTS.md 6.11a: from / to / dry_run (and repeat for the dungeons' maps) on every multi-part macro
    found = 0
    for name, (_, spec) in macro_pack.macros().items():
        handlers = yaml.safe_dump(spec.get("handlers") or {})
        if spec.get("group") != "dungeon" or not ("another_dungeon" in handlers or "phantom_crystal" in handlers):
            continue
        found += 1
        params = spec.get("params") or {}
        for opt in ("from", "to", "dry_run"):
            assert opt in params, f"{name}: no part run option {opt}"
        assert params["dry_run"].get("type") == "bool" and params["dry_run"].get("default") is False, name
        assert params["from"].get("default") == "" and params["to"].get("default") == "", name
        if "phantom_crystal" not in handlers:
            assert "repeat" in params, f"{name}: no repeat option"
    assert found >= 6


def test_party_is_picked_by_number_only():
    # every user names and fills their parties differently: the party option is a number
    all_macros = macro_pack.macros()
    _, spec = all_macros["pick-party"]
    assert spec["group"] == "basic"
    assert [str(c) for c in spec["params"]["party"]["choices"]] == [str(i) for i in range(1, 11)]
    for name, (f, spec) in all_macros.items():
        party = (spec.get("params") or {}).get("party")
        if party is None or name == "pick-party":
            continue
        choices = [str(c) for c in party["choices"]]
        assert choices == ["current"] + [str(i) for i in range(1, 11)], name
        # it follows the Global parameters' party: "global" unless the macro gives its own default
        assert party.get("global") == "party", name
        assert str(party.get("default", "global")) in choices + ["global"], name
        assert "with " not in party["help"].lower(), name


def test_party_and_skills_are_global_parameters():
    import yaml
    profile = yaml.safe_load(Path("game.yaml").read_text(encoding="utf-8"))
    g = profile["globals"]
    assert [str(c) for c in g["party"]["choices"]] == ["current"] + [str(i) for i in range(1, 11)]
    assert g["party"]["default"] == "current"
    _, battle = macro_pack.macros()["battle"]
    for i in range(1, 5):
        # generic defaults: auto, and the battle macro's skills follow them
        assert g[f"skill_{i}"]["default"] == "auto"
        assert battle["params"][f"skill_{i}"]["global"] == f"skill_{i}"
        assert "default" not in battle["params"][f"skill_{i}"]


def test_dungeons_follow_the_global_defeat_all():
    import yaml
    g = yaml.safe_load(Path("game.yaml").read_text(encoding="utf-8"))["globals"]["defeat_all"]
    assert g["default"] == "off" and g["choices"] == ["on", "off"]
    with_option = {n: spec["params"] for n, (_, spec) in macro_pack.macros().items() if "defeat_all" in (spec.get("params") or {})}
    assert "sea-of-ice" in with_option
    for name, params in with_option.items():
        assert params["defeat_all"]["global"] == "defeat_all", name
        assert "default" not in params["defeat_all"], name
        # the cap shows only while Defeat all is on (the app follows the choice and its global)
        assert params["clear_max_battles"]["show_if"] == "defeat_all", name


def test_option_help_stays_short():
    for name, (_, spec) in macro_pack.macros().items():
        for key, p in (spec.get("params") or {}).items():
            if isinstance(p, dict):
                assert len(p.get("help", "")) <= 100, (name, key)


def test_check_catches_empty_set_expression(tmp_path):
    (tmp_path / "macros" / "daily").mkdir(parents=True)
    (tmp_path / "macros" / "daily" / "x.yaml").write_text(yaml.safe_dump({
        "name": "x", "group": "daily", "screens": [], "setup": [{"set": {"picked": ""}}],
    }))
    assert any("empty expression" in p for p in macro_pack.check(tmp_path))


def test_watch_ad_leaves_commercials_that_wont_close():
    # a playable commercial can have no close X and ignore Back: watch-ad force-closes the
    # game over the app's ADB (force_close) instead of tapping it; the step is known
    # to the logic pack, and callers never tap while a commercial is still in front
    # (generic steps: FlowRun.STEPS, which Entry.ACTIONS includes)
    flow = (ROOT / "core/android/core/src/main/java/macroforge/logic/FlowRun.kt").read_text()
    steps = flow[flow.index("val STEPS = setOf("):]
    steps = steps[:steps.index(")")]
    assert '"leave_ad"' in steps and '"home"' in steps and '"force_close"' in steps
    all_macros = macro_pack.macros()
    _, spec = all_macros["watch-ad"]
    acts = list(_flat(spec["unknown"]))
    leave = [a for a in acts if "tries >= leave_after" in str(a.get("if", ""))]
    assert leave and not any(a.get("leave_ad") for a in _flat(leave[0]["then"]))
    assert any(a.get("force_close") for a in _flat(leave[0]["then"]))
    assert not any("tap" in a or "tap_exact" in a for a in _flat(leave[0]["then"]))
    for name in ("daily-ads", "start-game"):
        _, caller = all_macros[name]
        guards = [a for a in _flat(caller["unknown"]) if a.get("if") == "ad_in_front()"]
        assert guards, name
        assert any(a.get("force_close") for a in _flat(guards[0]["then"])), name
        assert not any(a.get("leave_ad") for a in _flat(guards[0]["then"])), name
        assert not any("tap" in a for a in _flat(guards[0]["then"])), name


def test_start_game_always_watches_the_login_ad():
    # Don't Watch is tapped only when watch_ad is off; with it on a commercial that won't close
    # is retried a limited number of times, then the run fails (never an unlimited wait)
    _, spec = macro_pack.macros()["start-game"]
    assert spec["params"]["watch_ad"]["default"] is True
    assert "skip_ad" not in yaml.safe_dump(spec)
    offer = spec["handlers"]["ad_offer"]
    off = [a for a in offer if a.get("if") == "not watch_ad"]
    assert off
    on_branch = off[0]["else"]
    assert not any(a.get("tap") == "ad_dont_watch_button" for a in _flat(on_branch))
    assert any(a.get("tap") == "ad_dont_watch_button" for a in _flat(off[0]["then"]))
    stops = [str(a["stop"]) for a in _flat(on_branch) if "stop" in a]
    assert stops and all(s.startswith("failed: login ad not watched") for s in stops)


def test_start_game_loading_taps_stay_at_the_screen_edge():
    # the field can come up between the look and the tap, so a loading tap must not be able to
    # hit what stands on the map
    _, spec = macro_pack.macros()["start-game"]
    taps = [a["tap"] for a in _flat(spec["unknown"]) if isinstance(a.get("tap"), list)]
    loading = [t for t in taps if t != [0.588, 0.638]]  # the update question's own Yes
    assert loading and all(x <= 0.05 for x, _ in loading)


def test_check_wants_how_steps(tmp_path):
    (tmp_path / "macros" / "daily").mkdir(parents=True)
    f = tmp_path / "macros" / "daily" / "x.yaml"
    f.write_text(yaml.safe_dump({"name": "x", "group": "daily", "screens": [], "handlers": {"field": [{"tap": [0.5, 0.5]}]}}))
    assert any("no how:" in p for p in macro_pack.check(tmp_path))
    f.write_text(yaml.safe_dump({"name": "x", "group": "daily", "params": {"n": 3}, "screens": [], "handlers": {},
                                 "how": ["Tap {n} times", "Then {m}", {"run": "nope"}, {"if": "n > 1", "then": ["{n}"]}]}))
    problems = macro_pack.check(tmp_path)
    assert any("{m} is not an option" in p for p in problems)
    assert any("how: runs unknown macro 'nope'" in p for p in problems)
    assert not any("{n}" in p for p in problems)
    # a step the app describes itself (game.yaml plugin_steps) needs no how:
    (tmp_path / "game.yaml").write_text((macro_pack.ROOT / "game.yaml").read_text(encoding="utf-8"))
    f.write_text(yaml.safe_dump({"name": "x", "group": "daily", "screens": [], "handlers": {"field": [{"another_dungeon": "dogma_tower"}]}}))
    assert not any("how" in p for p in macro_pack.check(tmp_path))


def test_watch_ad_stops_when_no_commercial_played():
    # no commercial (the game shows its chest straight away): watch-ad stops so the caller opens
    # the chest, instead of pressing Back on it after ad_wait_s
    flow = (ROOT / "core/android/core/src/main/java/macroforge/logic/FlowRun.kt").read_text()
    assert '"game_screen"' in flow
    _, spec = macro_pack.macros()["watch-ad"]
    acts = list(_flat(spec["unknown"]))
    no_ad = [a for a in acts if "not ad_seen and game_screen()" in str(a.get("if", ""))]
    assert no_ad and any("no commercial" in str(a.get("stop", "")) for a in no_ad[0]["then"])


def test_watch_ad_closes_commercials_once_they_are_over():
    # a commercial without "Reward granted" is closed once its own signs say it is over (its
    # progress bar, its countdown, its still end card), not after the fixed ad_wait_s; such an
    # early Back never counts toward leaving it (tries), and a "lose your reward" warning stops it
    flow = (ROOT / "core/android/core/src/main/java/macroforge/logic/FlowRun.kt").read_text()
    for fn in ('"ad_left"', '"screen_still"', '"ad_warning"'):
        assert fn in flow, fn
    _, spec = macro_pack.macros()["watch-ad"]
    assert spec["params"]["early_close"]["default"] is True
    acts = list(_flat(spec["unknown"]))
    early = [a for a in acts if "left == 0 or" in str(a.get("if", ""))]
    assert early and "not warned" in early[0]["if"]
    then = list(_flat(early[0]["then"]))
    assert any(a.get("back") for a in then)
    assert not any("tries" in a.get("set", {}) for a in then)
    assert not any("tap" in a or "tap_exact" in a for a in then)
    warn = [a for a in acts if a.get("if") == "ad_warning()"]
    assert warn and any("warned" in a.get("set", {}) for a in warn[0]["then"])


def test_teleport_is_the_basic_macro_for_every_trip():
    # one World Map trip for every macro (logic/Teleport.kt): its options are what callers pass
    _, spec = macro_pack.macros()["teleport"]
    assert spec["group"] == "basic"
    assert set(spec["params"]) == {"mode", "map_era", "era", "continent", "area", "place", "destination"}
    assert spec["params"]["era"]["choices"] == ["Antiquity", "Present", "Future", "???", "Hollow"]
    assert "teleport" in yaml.safe_dump(spec["handlers"])


def test_watch_ad_taps_only_the_chip_and_the_end_screen_x():
    # the only taps inside a commercial: its top-left "Google Play" chip (once per commercial) and
    # the round X of its "Interested / Not interested" end screen (a fixed point top right)
    _, spec = macro_pack.macros()["watch-ad"]
    taps = [a for a in _flat(spec["unknown"]) if "tap" in a or "tap_exact" in a]
    assert len(taps) == 2
    # the chip's place is read once (text_x/text_y into chip_x/chip_y), and that place is tapped
    chip = [a for a in taps if "chip_x" in str(a)]
    assert chip and "chip_y" in str(chip[0])
    assert "text_x" in str(spec["unknown"]) and "text_y" in str(spec["unknown"])
    x = [a for a in taps if "chip_x" not in str(a)][0]["tap"]
    assert x["x"] > 0.9 and x["y"] < 0.15
    guard = [a for a in spec["unknown"] if "chip_ad != ads" in str(a.get("if", ""))]
    assert guard and "tap_chip" in guard[0]["if"] and "ad_in_front()" in guard[0]["if"]
    xg = [a for a in spec["unknown"] if "'interested'" in str(a.get("if", ""))]
    assert xg and "ad_in_front()" in xg[0]["if"]


def test_a_dungeon_with_sparkles_can_be_told_to_look_again():
    """A run can remember that no sparkle showed: every macro that collects them offers the option that undoes it."""
    for file in sorted((ROOT / "macros" / "dungeon").glob("*.yaml")):
        options = yaml.safe_load(file.read_text(encoding="utf-8")).get("options") or []
        assert ("sparkles" in options) == ("sparkles_recheck" in options), file.name
