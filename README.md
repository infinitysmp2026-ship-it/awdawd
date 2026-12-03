# PIXY Respect Animations

Fabric 1.21.1 mod (Java 21) with exactly three player animations: **Bow Down**, **Salute**, **Kneel**.
Required on both the server and every client. Needs Fabric API.

## Commands
Animation commands need permission level 2 (operator / command block / console).

| Command | Effect |
|---|---|
| `/bowdown <targets>` or `/bowdown on <targets>` | Targets bow (upper body bends forward, head lowers) |
| `/bowdown off <targets>` | Ends Bow Down for targets (only if they are currently bowing) |
| `/salute <targets>` / `/salute on <targets>` | Right-arm military salute |
| `/salute off <targets>` | Ends Salute |
| `/kneel <targets>` / `/kneel on <targets>` | Drop to one knee, head lowered |
| `/kneel off <targets>` | Ends Kneel |
| `/respectreset` | Resets your own animation (any player may use this) |
| `/respectreset <targets>` | Resets all three animations for the targets (level 2) |

`<targets>`: `@a`, `@p`, `@s`, `@r` or a player name.

Behavior:
- An animation stays on until turned off or reset.
- Starting a different animation replaces the current one (fades out, then fades in).
- Death, respawn, disconnect and dimension change clear the state automatically.
- Turning off fades the pose out in ~0.25 s and returns to the exact vanilla pose.
- Movement is never restricted. Animations are not drawn while sneaking, swimming, flying with elytra, sleeping or riding.

## How it works
The server keeps one pose per player and broadcasts changes with a custom packet. Late joiners receive the
current states on join. Clients blend the vanilla player model toward the pose (Mixin on
`PlayerEntityModel.setAngles`, plus a small body drop for Kneel in `PlayerEntityRenderer.render`), so every
player sees every other player's animation, including armor and held items.

## Build
1. Install JDK 21 and Gradle 8.8+ (or open the folder in IntelliJ IDEA and import as a Gradle project).
2. `gradle build`
3. The mod is `build/libs/pixy-respect-animations-1.0.0.jar` (ignore the `-sources` jar).

(Optionally run `gradle wrapper` once to generate `gradlew`.)

## Install
1. Install Fabric Loader 0.16+ for Minecraft 1.21.1 and Fabric API 0.105.0+1.21.1 (or a newer 1.21.1 build).
2. Put the mod jar in `mods/` on the server **and** on every client.

## Tuning
All angles are constants at the top of `client/PoseApplier.java` (bow depth, salute arm angle, kneel leg
angle / drop). The permission level is `isOp` in `command/RespectCommands.java`.

## Known limitation
The vanilla player model has no elbow or knee joints, so the salute is a straight raised arm and the kneel is
approximated with straight legs and a lowered body.
