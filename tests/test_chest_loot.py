"""The rewards file a missed chest is told from (the stored counts are checked in test_dungeon_first_run.py)."""
from another_macro import chest_loot


def test_the_loot_file_is_up_to_date():
    assert chest_loot.main(write=False) == 0


def test_a_reward_is_told_only_when_certain():
    one = {"Spot": "Chest 1", "Where": "left", "Hard": "Life x3 (59%), Script (41%)", "Very Hard": "-"}
    two = {"Spot": "Chest 2", "Where": "right", "Hard": "Claw x2", "Very Hard": "-"}
    assert chest_loot._rewards([one], [[0.4, 0.5]], 1) == [{"hard": "Life x3, Script"}]
    # two different chests: told apart by the side the page names, else not at all
    assert chest_loot._rewards([one, two], [[0.6, 0.5], [0.4, 0.5]], 2) == [{"hard": "Claw x2"}, {"hard": "Life x3, Script"}]
    assert chest_loot._rewards([{**one, "Where": "-"}, {**two, "Where": "-"}], [[0.6, 0.5], [0.4, 0.5]], 2) is None
    assert chest_loot._rewards([one], [[0.4, 0.5], [0.6, 0.5]], 2) is None
