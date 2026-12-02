# Shadow Donkey Kong: Class Diagram

The diagram below shows the classes in `src/main/java/game` and how they relate.
It is written in [Mermaid](https://mermaid.js.org/), which GitHub draws automatically
when you view this file.

Only the most important fields and methods are listed. Getters, setters and private
helpers are left out.

## Overview

```mermaid
classDiagram
    direction TB

    %% ---------- Framework ----------
    class AbstractGame {
        <<bagel>>
        #update(Input)
        +run()
    }

    %% ---------- Game loop ----------
    class ShadowDonkeyKong {
        -GameState currentState
        -int currentLevel
        -int totalScore
        -int currentFrame
        -initializeGame()
        -loadPlatforms()
        -loadLadders()
        -loadBarrels()
        #update(Input)
        -updateGamePlay(Input)
        -checkBulletHit(Bullet, GameObject, double) bool
        -renderGameEntities()
        -renderHUD()
    }
    class GameState {
        <<enumeration>>
        TITLE
        PLAYING
        GAME_OVER
        WIN
    }
    class IOUtils {
        <<utility>>
        +readPropertiesFile(String)$ Properties
    }

    %% ---------- Core ----------
    class Config {
        <<utility>>
        +getApp(String)$ String
        +getAppInt(String)$ int
        +getAppDouble(String)$ double
        +getAppBoolean(String)$ boolean
        +getMsg(String)$ String
    }
    class GameObject {
        <<abstract>>
        #Point position
        #Image image
        +render()
        +update(Input)
        +intersects(GameObject, double, double) bool
        +getBoundsArray() double[]
        +getCollisionSide(GameObject) int
        +snapToPlatform(List~Platform~)
        #handleNoPlatformBelow(List~Platform~)
    }

    %% ---------- Entities ----------
    class Mario {
        -Bullet firedBullet
        +update(Input)
        +pollFiredBullet() Bullet
        +collectHammer()
        +collectBlaster(int)
        +hasHammer() bool
        +getFinalScore() int
    }
    class DonkeyKong {
        -int health
        +reduceHealth()
        +isDead() bool
    }
    class Platform
    class Ladder {
        +connectToPlatformAbove(List~Platform~)
    }
    class Barrel {
        -double velocityY
        -boolean destroyed
        +update()
        +trySnapToPlatform(List~Platform~) bool
        +destroy()
    }
    class Hammer {
        -boolean collected
        +update(Mario)
    }
    class Blaster {
        -boolean collected
        +update(Mario)
    }
    class Bullet {
        -double velocity
        +updateAndShouldDespawn() bool
    }
    class Banana {
        -double velocity
        +updateAndShouldDespawn() bool
    }
    class NormalMonkey {
        #List~Integer~ route
        #boolean facingRight
        #boolean destroyed
        +update()
        +destroy()
        #updateImage()
        #handleNoPlatformBelow(List~Platform~)
    }
    class IntelligentMonkey {
        -int fireCooldown
        +update()
        +shouldFireBanana() bool
        #updateImage()
    }

    %% ---------- Mario's components ----------
    class PhysicsComponent {
        -double velocityX
        -double velocityY
        -boolean onGround
        +applyGravity()
        +moveVertically()
        +moveHorizontally()
        +jump() bool
        +checkPlatformCollision()
        +isStandingOn(Platform) bool
    }
    class InputController {
        +handleInput(Input) bool
    }
    class LadderManager {
        -boolean isClimbing
        -Ladder lastUsedLadder
        +update(Input)
        +isClimbing() bool
        +isNearAnyLadder() bool
    }
    class ScoreComponent {
        -int finalScore
        -Set~Barrel~ jumpedThisJump
        -int jumpCooldownCounter
        +awardJumpPoints(List~Barrel~)
        +incrementDestroyedBarrels()
        +getFinalScore() int
    }
    class PowerUpManager {
        -boolean hasHammer
        -boolean hasBlaster
        -int bulletCount
        +collectHammer()
        +collectBlaster(int)
        +useBullet() bool
    }
    class VisualComponent {
        +updateSprite()
    }

    %% ---------- Inheritance ----------
    AbstractGame <|-- ShadowDonkeyKong
    GameObject <|-- Mario
    GameObject <|-- DonkeyKong
    GameObject <|-- Platform
    GameObject <|-- Ladder
    GameObject <|-- Barrel
    GameObject <|-- Hammer
    GameObject <|-- Blaster
    GameObject <|-- Bullet
    GameObject <|-- Banana
    GameObject <|-- NormalMonkey
    NormalMonkey <|-- IntelligentMonkey

    %% ---------- Game owns the level ----------
    ShadowDonkeyKong *-- GameState
    ShadowDonkeyKong *-- "1" Mario
    ShadowDonkeyKong *-- "1" DonkeyKong
    ShadowDonkeyKong *-- "1" Hammer
    ShadowDonkeyKong *-- "*" Platform
    ShadowDonkeyKong *-- "*" Ladder
    ShadowDonkeyKong *-- "*" Barrel
    ShadowDonkeyKong *-- "*" Blaster
    ShadowDonkeyKong *-- "*" Bullet
    ShadowDonkeyKong *-- "*" NormalMonkey
    ShadowDonkeyKong *-- "*" IntelligentMonkey
    ShadowDonkeyKong *-- "*" Banana
    ShadowDonkeyKong ..> Config : reads level data
    ShadowDonkeyKong ..> IOUtils

    %% ---------- Mario is built from components ----------
    Mario *-- PhysicsComponent
    Mario *-- InputController
    Mario *-- LadderManager
    Mario *-- ScoreComponent
    Mario *-- PowerUpManager
    Mario *-- VisualComponent
    Mario ..> Bullet : creates

    InputController --> PhysicsComponent
    InputController --> PowerUpManager
    LadderManager --> PhysicsComponent
    LadderManager --> "*" Ladder
    ScoreComponent --> PhysicsComponent
    ScoreComponent --> LadderManager
    ScoreComponent ..> Barrel
    VisualComponent --> PhysicsComponent
    VisualComponent --> PowerUpManager
    PhysicsComponent --> "*" Platform

    %% ---------- Other dependencies ----------
    Hammer ..> Mario : collected by
    Blaster ..> Mario : collected by
    IntelligentMonkey ..> Banana : spawn point
    Ladder ..> Platform : aligns to
```

## How to read it

| Symbol | Meaning |
|---|---|
| `<\|--` | Inheritance ("is a") |
| `*--` | Composition: the owner creates the part and controls its lifetime |
| `-->` | Association: holds a reference to |
| `..>` | Dependency: uses temporarily, or reads from |

## Design notes

- **One base class for every entity.** `GameObject` holds position and sprite, and the
  collision code (`intersects`, `getBoundsArray`, `getCollisionSide`) that all 11 entity
  classes share.
- **Hook methods (Template Method).** `GameObject.snapToPlatform` calls
  `handleNoPlatformBelow`, which `NormalMonkey` overrides to turn around at a platform edge.
  `NormalMonkey.update` calls `updateImage`, which `IntelligentMonkey` overrides to use
  its own sprites.
- **Mario is built from components.** Physics, input, ladders, scoring, power-ups and
  sprite selection each live in their own class under `game.components`. `Mario.update` is
  the single per-frame entry point that runs them in order.
- **Levels come from data.** Every position, count and patrol route is read from
  `res/app.properties` through `Config`, so levels change without recompiling.
- **Game flow is an enum.** `ShadowDonkeyKong` switches on `GameState`
  (TITLE → PLAYING → WIN or GAME_OVER).

## Known limitations

- `ShadowDonkeyKong` does many jobs: game state, level loading, collision rules and HUD
  drawing.
- There are no interfaces. Components are concrete classes that Mario creates itself, so
  they cannot be swapped out.
- `checkBulletHit` uses `instanceof` checks instead of polymorphism.
- `core.GameObject` depends on `entities.Platform`, so those two packages depend on each other.
