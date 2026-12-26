"""Command line: `another-macro <command>`.

Offline tools for the repo's data (they never touch a phone): planning the fixed walking
routes that the app's dungeon and Cat Scratchbook macros follow. Run `another-macro -h`.
"""
from __future__ import annotations

import argparse
import sys


def cmd_cat_routes(args) -> int:
    from . import cat_routes

    return cat_routes.main(write=args.write, check=args.check, todo=args.todo, import_from=args.import_from, force=args.force)


def cmd_dungeon_routes(args) -> int:
    from . import dungeon_routes

    return dungeon_routes.main(write=args.write, check=args.check)


def cmd_dungeon_from_recording(args) -> int:
    from . import recording_convert

    return recording_convert.main(args)


def cmd_dungeon_draft(args) -> int:
    from . import dungeon_draft

    if getattr(args, "questions", False):
        return dungeon_draft.print_questions(args.dungeon)
    return dungeon_draft.main(args.dungeon, tested=args.command == "dungeon-tested")


def cmd_chest_loot(args) -> int:
    from . import chest_loot

    return chest_loot.main(write=args.write)


def cmd_progress(args) -> int:
    from . import progress

    return progress.main(write=args.write)


def cmd_fix_from_trail(args) -> int:
    from . import trail_fix

    return trail_fix.main(args)


def cmd_walk_scales(args) -> int:
    from . import walk_scales

    return walk_scales.main(args)


def build_parser() -> argparse.ArgumentParser:
    p = argparse.ArgumentParser(prog="another-macro", description="Another Macro data tools")
    sub = p.add_subparsers(dest="command", required=True)

    s = sub.add_parser("dungeon-routes", help="plan the fixed walking routes of the Another Dungeons (chests, exit) from their layouts")
    s.add_argument("--write", action="store_true", help="write them into each dungeon macro file as each map's path")
    s.add_argument("--check", action="store_true", help="fail if the paths in the dungeon macro files are out of date")
    s.set_defaults(fn=cmd_dungeon_routes)

    s = sub.add_parser("chest-loot", help="write what each stored chest holds, from the dungeon pages (told when a run misses it)")
    s.add_argument("--write", action="store_true", help="write macros/pictures/another_dungeon/chest_loot.yaml (else check it)")
    s.set_defaults(fn=cmd_chest_loot)

    s = sub.add_parser("dungeon-from-recording", help="draft a dungeon map's layout from a recording of a run played by hand (read_recording JSON)")
    s.add_argument("recording", help="the recording.json saved from read_recording (keep it outside the repository)")
    s.add_argument("--arrival", nargs=2, type=float, required=True, metavar=("X", "Y"), help="where the party arrives on the area map (fractions)")
    s.add_argument("--exit", nargs=2, type=float, metavar=("X", "Y"), help="the way on (default: where the recording ended)")
    s.add_argument("--name", default="Map name", help="the map's area name for names:")
    s.add_argument("--walk-scale", type=float, default=1.0, help="the area map's zoom against walk.yaml (default 1)")
    s.add_argument("--row-step", type=float, default=0.12, help="y distance between streets on the area map (default 0.12)")
    s.set_defaults(fn=cmd_dungeon_from_recording)

    s = sub.add_parser("dungeon-draft", help="write a new dungeon macro, marked not tested, from the dungeon's knowledge base page")
    s.add_argument("dungeon", help="the page's name, e.g. industrial-ruins")
    s.add_argument("--questions", action="store_true", help="list everything still open, by interview question, and write nothing")
    s.set_defaults(fn=cmd_dungeon_draft)

    s = sub.add_parser("dungeon-tested", help="remove a dungeon macro's not-tested marks after its runs confirmed it")
    s.add_argument("dungeon")
    s.set_defaults(fn=cmd_dungeon_draft)

    s = sub.add_parser("fix-from-trail", help="draft the spots to fix from the fallbacks in saved run trails (read_trail JSON lines)")
    s.add_argument("trails", nargs="+", help="trail files saved from read_trail (keep them outside the repository)")
    s.add_argument("--macro", help="name the macro when the trail has no start line")
    s.set_defaults(fn=cmd_fix_from_trail)

    s = sub.add_parser("walk-scales", help="the walk scale each map was measured to have, from run trails")
    s.add_argument("trails", nargs="+", help="trail files saved from the phone (keep them outside the repository)")
    s.add_argument("--macro", help="the macro the trails ran (default: named in the trail)")
    s.set_defaults(fn=cmd_walk_scales)

    s = sub.add_parser("progress", help="check the generated tables of docs/progress.md")
    s.add_argument("--write", action="store_true", help="fill them in again")
    s.set_defaults(fn=cmd_progress)

    s = sub.add_parser("cat-routes", help="plan the fixed walking routes to the Cat Scratchbook cats from cat_spots.yaml")
    s.add_argument("--write", action="store_true", help="write them into cat_spots.yaml as each spot's path")
    s.add_argument("--check", action="store_true", help="fail if the paths in cat_spots.yaml are out of date")
    s.add_argument("--todo", action="store_true", help="list what each spot still needs measured on the phone")
    s.add_argument("--import", dest="import_from", metavar="LOG",
                   help="add the spots the app measured ('MEASURED cat spot:' lines in a saved log) and write their paths")
    s.add_argument("--force", action="store_true", help="with --import: replace areas that are already in cat_spots.yaml")
    s.set_defaults(fn=cmd_cat_routes)
    return p


def main(argv: list[str] | None = None) -> int:
    args = build_parser().parse_args(argv)
    return args.fn(args) or 0


if __name__ == "__main__":
    sys.exit(main())
