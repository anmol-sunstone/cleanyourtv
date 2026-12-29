# Cozy Christmas: a candle, a bell, snow, a tree, and a plough, Santa or a broom to clear it

This branch (`christmas-skin`) is a fork of [CleanYourTV](https://github.com/Gathin23/cleanyourtv) that adds a
Christmas skin to its launcher and a `christmas` theme that turns the skin on: seven Christmas pictures and
four New Year ones. The skin runs from the theme's first day to 6 January, has a scene of its own on
[Christmas Day](#christmas-day), and turns into a New Year look on the way. Everything else is
the main repo as of commit `ddc3b2cd`; its README, prompt and tools apply unchanged.

<img src="themes/christmas/screenshot.jpg" width="640" alt="Home with the Cozy Christmas skin">

It lives here rather than in the main repo because the main repo keeps seasonal skins out of its launcher, and
because this build is over its APK size limit (see [Cost](#cost)).

## What it adds

| Where | What you see |
|---|---|
| Network button | An Advent candle (from 30 December a sparkler, which follows the connection the same way). Its flame follows the connection: taller with a stronger Wi-Fi signal, steady on Ethernet, out with a wisp of smoke when the TV is offline. The wax is full height until 1 December and a little shorter each day until the 25th |
| Inputs button | A gold bell with holly that swings twice when focused; from 30 December two champagne glasses that clink |
| Settings button | A snowflake that turns when focused |
| Home | Snow falling for as long as Home is on screen; it stops when you leave Home |
| Dock | The snow that falls over the dock collects on its top edge. When enough has collected (about every four to five minutes) a small red plough drives along the dock and clears it, alternately from the left and from the right, throwing the snow off; a few clumps hit the inside of the screen and slide down |
| Tree | A Christmas tree at the right end of the dock. It gains lights and baubles as the 25th nears, its star is lit from Christmas Day, and presents lie under it from the 25th to the 29th. Snow settles on its branches and slides off when they are full |
| Greeting | "39 sleeps to Christmas" for the 60 days before the 25th, "Merry Christmas" from the 25th to the 29th, "2 days to 2027" on the 30th, "New Year's Eve" on the 31st, "5 h 12 min to 2027" from six that evening, "Happy New Year" in January (English only) |
| Focus glow | Candlelight (`#FFC46B`), champagne (`#F7E3A6`) in the New Year look |

### Plough, Santa or broom

Whoever applies the theme chooses who clears the snow, with one line in the theme's `config.json`:

| `snow_clearer` | What clears the snow |
|---|---|
| `"plough"` (the default) | The small red plough, as above |
| `"santa"` | The same plough with Santa at the wheel, his sack in the back (presents sticking out until Christmas Eve, empty from the 25th), antlers on the bonnet and a red nose for a headlight. It ploughs exactly as the plain one does. In the New Year look someone in a gold party hat drives instead, without the sack, antlers and nose |
| `"broom"` | A young wizard in round glasses, with untidy black hair, a scar on his forehead and a red and gold scarf, flying low over the snow on a racing broom after a small winged golden ball |

The broom never touches the snow. He crosses in six seconds; the air he drags along lifts about three quarters
of the snow into his wake as powder, which hangs for a moment and thins away, and the rest stays behind in
ripples. Nothing hits the inside of the screen, and the tree sheds its snow as he passes. Because some
snow is left, he comes back a little sooner than the plough would. From 30 December his broom trails gold
sparks, and he crosses the midnight fireworks twice.

<img src="docs/christmas-flyby.jpg" width="640" alt="The wizard on his broom crossing the screensaver, powder behind him">

The flyer is unofficial fan art: see [Licence](#licence).

### Christmas Day

On 25 December, by the TV's own date and on that day only:

| Where | What you see |
|---|---|
| Sky, on Home and the screensaver | Santa's sleigh crosses behind four reindeer, the leader with a red nose, trailing gold sparkles. The first crossing is about seven seconds after the snow starts, then one every three minutes, from alternate sides, below the clock |
| Dock | A string of coloured fairy lights along its top edge, behind the tiles, twinkling slowly |
| Home, once | "Merry Christmas" (or the theme's own `greeting`) large and gold in the middle for seven seconds, on the first Home of the day or at midnight if Home is on screen then |
| Tree | A wide, slowly breathing glow around the star, and more presents |
| Screensaver | Fairy lights across the top, a snowed-in cottage with lit windows and a smoking chimney, a snowman, and a larger greeting under the date |

<img src="docs/christmas-day.jpg" width="640" alt="The screensaver on Christmas Day: fairy lights, the sleigh, a cottage, a snowman and the tree">

At midnight it goes back to the look of the 26th to the 29th; a sleigh already in the sky finishes its crossing.

### The turn of the year

The skin goes by the TV's own date:

| When | What changes |
|---|---|
| Until 29 December | Christmas, as above, with the extra scene on the 25th |
| From 30 December | The New Year look: the theme's New Year pictures, a sparkler for the candle, two champagne glasses for the bell, a champagne glow, and a tree in gold and silver with no presents. The snow, the plough and the tree stay. Three to five rockets go up when Home or the screensaver appears (at most every three minutes), then two or three about once a minute |
| 31 December, from six in the evening | The greeting counts the hours and minutes, and fireworks go up every half a minute, down to every five seconds as the year ends |
| The last minute of the year | Counted down on screen, the last ten seconds larger |
| The first minute of 1 January | A finale of fireworks with "Happy New Year 2027", the year written in sparks three times, and gold confetti that settles on the dock's snow until the plough (or the broom) comes for it |
| 1 to 6 January | The New Year look goes on, with fireworks about once a minute on the 1st and every four minutes after it |
| From 7 January | The skin is off |

The skin is silent unless the theme sets `"midnight_sound": true`: then the fireworks of the first minute of the year are
heard as distant booms, at the TV's own volume, and not when something else is already playing.

### Screensaver

The launcher's Clock screensaver carries the skin too. Over the theme's pictures a heavier snowfall than Home's
collects along the bottom of the screen, edge to edge, with the tree (about a third of the screen's height) and
the plough or the broom, larger than on Home. With the heavier snow it is cleared about every two to three
minutes. The time and date keep to the upper left with the greeting under them, and the turn of the
year plays here as well, countdown and finale included.

<img src="docs/christmas-screensaver.jpg" width="640" alt="The Clock screensaver with the Christmas snow scene">

It is not turned on for you: see [Use it](#use-it).

The `christmas` theme adds seven pictures that change every 20 minutes, in order, each with its photographer's
name under the buttons: the main repo's own sleigh illustration first, then six photos from Wikimedia Commons.
Four more Commons photos of New Year fireworks (`wallpapers/ny-*.jpg`) take their place from 30 December; any
theme can do the same by starting a picture's file name with `ny-`.
Authors and licences are in [`themes/christmas/CREDITS.md`](themes/christmas/CREDITS.md).

No network access, no new permission, no new dependency, no background service. With `reduced_motion` on, the
snow does not fall, so there is no plough, tree, sleigh, large greeting, fireworks or screensaver scene either, and
the icons stay still. The dock's fairy lights still hang there on Christmas Day, without twinkling.

## Use it

1. Build and install the launcher from this branch, the same way as the main repo:
   `launcher/build-and-install.sh`, or `tools/docker-build.sh` then `SKIP_BUILD=1 launcher/build-and-install.sh`
   if you have no JDK.
2. Push the theme: `TV_HOST=<tv ip> tools/theme.sh themes/christmas`

3. To put Santa at the plough's wheel, or to have the wizard on his broom clear the snow instead, change
   `"snow_clearer": "plough"` to `"snow_clearer": "santa"` or `"snow_clearer": "broom"` in
   `themes/christmas/config.json` and push the theme again. Changing it back and pushing again brings the plain
   plough back; nothing needs rebuilding.
4. To hear the midnight fireworks, add `"midnight_sound": true` to the same file and push the theme again. The TV has
   to show Home or the Clock screensaver at midnight, with nothing else playing.
5. For the screensaver, pick "Clock" in the TV's screensaver settings, or over ADB:
   `tools/tv.py 'settings put secure screensaver_components com.gathin.tvhome/.ClockDream'`.
   Note the TV's current value first (`settings get secure screensaver_components`) so you can put it back.

The skin switches itself off after 6 January 2027 (`festival_until` in the theme's `config.json`); the pictures
stay until you run `tools/theme.sh --reset`. To get the skin with your own theme, add
`"seasonal_skin": "christmas"` to its `config.json`. The keys are described in
[`themes/README.md`](themes/README.md).

## Cost

- **Size:** the APK is 620,857 B (about 606 KB) as built for the test TV. The main repo's limit is 589,824 B,
  so this branch is about 30 KB over it and fails that repo's size check. The main repo's README on this branch
  still says "about 572 KB"; that figure describes the main repo's launcher, not this one.
- **CPU:** the snow redraws about 30 times a second. On the Sony BRAVIA 4K UR3 the launcher used about 12% of
  one of its four CPU cores while idle on Home, against about 0% without the snow. With the screensaver's
  heavier snowfall up, the launcher used about 13% of one of four cores on the Sony BRAVIA 4K VH22. On Home that stops when you leave Home; the screensaver keeps it up for as long as the TV
  sits idle, which on a TV that never sleeps is all night.
- **Memory:** 76 MB on Home on the UR3 and 66 MB with the screensaver up on the VH22; the skin's first version,
  with snow only, used 67 MB on Home.

## Tested on

- Sony BRAVIA 4K UR3, Android TV 10
- Sony BRAVIA 4K VH22, Google TV 12

Checked from screenshots taken over ADB:

- On the UR3: Home with the candle, the bell, the snowflake, the falling snow, the collected snow and the tree;
  plough passes on Home and on the screensaver; Santa's plough on the screensaver, one pass from the left,
  with its heavier snowfall; the broom's flyby on Home; and, with builds whose clock was
  shifted for the test, New Year's Eve, the countdown, the finale, the change to the New Year pictures and the
  skin ending on 7 January, on Home and on the screensaver (with the plough).
- On the VH22: Home, and the screensaver with the heavier snowfall and the broom: flybys in both directions,
  about two and a quarter minutes apart; and, with a build whose clock was shifted, the broom's gold sparks on
  New Year's Eve and his two passes through the finale's fireworks.
- On the VH22, on 25 December 2026: the screensaver's Christmas Day scene (the fairy lights, the cottage, the
  snowman, the star's glow, the larger greeting, the first sleigh from the left); on Home, the dock's fairy lights
  and the star's glow.
- On the UR3, on 30 December 2026: Home's New Year look, with the welcome rockets; and, with a build whose clock was
  shifted and whose sound was turned down to nothing, the last minute counted down, the finale with the year in sparks
  and the confetti, the plough with the party hat clearing it from the left, the booms' players starting with the
  bursts and let go afterwards, and the finale on the screensaver. Home kept to about 30 frames a second in the finale.
- On the VH22, on 30 December 2026: Home's New Year look, with the welcome rockets.

Not checked: how the midnight sound sounds on a TV; the last hours of the 31st with their greeting in hours; the
glasses' clink in motion; on Christmas Day, the sleigh and the large greeting on Home, the sleigh's later crossings and the
lights with `reduced_motion` on; the candle going out when the TV is offline; how the bell swing, the snowflake turn and the flame's
flicker look in motion; the tree shedding its snow, for the plough or the broom; the broom's New Year parts on
Home; the volleys from 31 December to 6 January other than the finale; Santa's plough on Home, driving from the right, and with its sack empty from Christmas Day;
and the screensaver's load over many hours.

## What changed in the code

All in `launcher/app/src/main/java/com/gathin/tvhome/` unless a path is given.

- New: `ChristmasDay` (the sleigh, the fairy lights, the cottage and the snowman), `CandleDrawable`, `ChristmasIconDrawable`, `SnowfallView` (the snow, the plough, the thrown snow, the
  screensaver's ground), `SnowDrift` (the collected snow and when the plough is due), `ChristmasTree`,
  `NewYear` (what happens on which date), `Fireworks`, `Confetti`, `Booms` (the midnight sound, worked out in code), `SparklerDrawable`; the broom's flyer, his wake and his
  New Year passes are in `SnowfallView` and `SnowDrift`, and Santa, his sack and the antlers in `SnowfallView`
- Changed: `Festival` (the `christmas` name, the greetings, the candle's height, the glow, `snow_clearer`, `midnight_sound`), `MainActivity` (applies the
  skin, starts and stops the snow, changes look when the date does), `DockDecoration` (the dock's snow and the
  tree), `Config` (leaves the `ny-` pictures out except in the New Year look), `ClockScene` (the screensaver's
  snow scene and greeting), `strings.xml` (English strings)
- Tests: `FestivalTest`, `SnowDriftTest`, `ChristmasTreeTest`, `ChristmasDayTest`, `NewYearTest`, `BoomsTest`
- Theme: `themes/christmas/` and its row in `themes/README.md`

## Licence

The code is MIT, like the main repo. The ten Commons photos keep their own licences (CC BY and CC BY-SA), listed
in `themes/christmas/CREDITS.md`.

The wizard on the broom is unofficial fan art, drawn from scratch in code for this skin. It is not affiliated
with, endorsed by or licensed from the owners of the Harry Potter books and films, whose names and characters
are their trademarks and copyright. It is off unless a theme asks for it.
