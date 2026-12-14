# Commercials: the "Google Play" chip and the end screen

Seen on the phone 2026-12-14 (daily-ads), told by the user:

- Some commercials (an AppLovin activity) show a small "Google Play" chip in the top-left corner
  for a few seconds. Back does nothing on them; tapping the chip is how they end.
- Tapping the chip opens Google Play: once as the Play app itself (the user had to go back to the
  game), once as a modal in the middle of the screen with the commercial visible behind it.
- Back from Play returns to the commercial, which then shows an end screen: an "Interested" and a
  "Not interested" button (bottom centre), a "GET" bubble in the middle, and a round X top right,
  about 96% across and 8% down the screen.
- Without the chip tap, the commercial stayed up until watch-ad left it (Home) and force-closed
  the game, and the group gave no chest.

Macro use: `macros/basic/watch-ad.yaml` (option `tap_chip`).
