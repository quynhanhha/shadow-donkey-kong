# Shadow Donkey Kong

A two-level Donkey Kong-style platformer written in Java 17, built on the
[Bagel](https://github.com/eleanor-em/bagel) game library (LWJGL).

Guide Mario past barrels, monkeys and bananas, pick up a hammer or a blaster, and defeat
Donkey Kong before time runs out.

## Running

Requires **JDK 17+** and **Maven**.

```sh
cd DonkeyKong_Skeleton
mvn compile exec:java   # play
mvn test                # run the unit tests
```

## Controls

| Key | Action |
|---|---|
| `ENTER` / `2` | Start level 1 / level 2 |
| `←` `→` | Move |
| `SPACE` | Jump |
| `↑` `↓` | Climb ladders |
| `S` | Shoot (with blaster) |
| `ESC` | Quit |

## Gameplay

- **Level 1:** reach Donkey Kong while holding the hammer.
- **Level 2:** adds patrolling monkeys, banana-throwing monkeys and blasters. Win with the
  hammer, or by shooting Donkey Kong 5 times.
- **Scoring:** jump a barrel +30, smash a barrel or monkey +100, plus 3 points per second
  left when you win. Your score carries over from level 1 to level 2.
- **You lose** if a barrel, monkey or banana touches you without the hammer, or the timer
  runs out.

## Design

```
game/
├── ShadowDonkeyKong   game loop and state machine (TITLE → PLAYING → WIN / GAME_OVER)
├── core/              GameObject (abstract base: collision, rendering), Config
├── entities/          Mario, DonkeyKong, Barrel, Ladder, Platform, monkeys, projectiles…
└── components/        Mario's behaviour: physics, input, ladders, scoring, power-ups, visuals
```

- **Entity hierarchy:** all 11 entities extend `GameObject`, which provides shared
  collision detection and platform snapping.
- **Mario is built from components:** six single-purpose classes, coordinated by
  `Mario.update()`.
- **Levels come from data:** positions, enemy routes and HUD layout are read from
  `res/app.properties`, so levels change without recompiling.
- **Tests:** 41 JUnit 5 tests. Mockito stands in for Bagel images, so the tests run
  without a game window.

See the full [class diagram](DonkeyKong_Skeleton/docs/class-diagram.md).

## Credits

Built for SWEN20003 Object Oriented Software Development, University of Melbourne (2025).
The Bagel library and game assets were provided by the course.
