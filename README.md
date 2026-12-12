# SN-Christmas

SN-Christmas is a Java plugin for Minecraft servers. Players open an Advent Calendar, unwrap gifts with weighted rewards, and visit worlds decorated with animated lights. Server owners configure the event in YAML or edit gifts in-game. [SpigotMC listing and released JAR](https://www.spigotmc.org/resources/sn-christmas-advent-calendar-custom-gifts-lights-admin-gui.121114/)

## Features

- **Advent Calendar** — Daily command rewards, configurable event dates and timezone, a catch-up window for missed days, and optional streak bonuses. Multiple claims on the same local date advance a streak once.
- **Gifts** — Create gifts from held items. Edit icons, reward commands, weights, and cooldowns through the management menu. The distribution includes a working Christmas Crate example.
- **Lights** — Mark blocks with the editor tool, cycle their materials, and teleport to saved lights.
- **Administration** — Preview menus, toggle systems, reset claims or cooldowns, and reload configuration. GUI items support resource-pack model data and hex colors.

## How it works

The entry point, `SNChristmas`, loads configuration, initializes SQLite, and registers Bukkit commands, event listeners, and scheduled tasks. The source lives under `src/main/java/me/sendisz/snchristmas/`.

| Package | Responsibility |
| --- | --- |
| `Calendar` | Date eligibility, inventory layout, and reward claims |
| `Gifts` and `Management` | Gift identity, weighted draws, player menus, and the admin editor |
| `Lights` | Block selection, animation, and teleportation |
| `Files` and `Files/SQL` | YAML configuration and JDBC persistence for claims, cooldowns, and locations |
| `Update` | Asynchronous version checks and cached admin notifications |

A calendar click resolves to a configured day. SQLite records the claim and streak together before the server runs the reward commands. This prevents a second click from earning the same reward. Command execution happens outside the database transaction.

## Build and run

Use JDK 17 or newer and Maven 3.9. The project targets Java 17 and compiles against the Spigot 1.20.4 API. Run the server with the Java version required by your chosen Minecraft build.

```sh
mvn clean verify
```

1. Copy `target/SN-Christmas-2.0.2.jar` into the `plugins/` directory of a Spigot or Paper test server and start it.
2. As an operator, run `/christmas manage` to open the management menu. Use `/christmas calendar` and `/christmas gifts` for the player menus.
3. Edit the generated files in `plugins/SN-Christmas/`. Use `config.yml` for the schedule and feature switches, `calendar.yml` for daily rewards, `gifts/*.yml` for gift definitions, and `lang.yml` for messages. Apply edits with `/christmas reload`.

The default calendar opens rewards in December. To try it outside the season, set `calendar-settings.allow-early-claims: true` on your test server. Keep `sn-christmas.admin` and write access to the reward files restricted to trusted administrators: configured commands execute as the server console.

## Verification

`mvn verify` runs the update-version regression tests and builds the plugin JAR. The released 2.0.2 build also passed automated player workflows on Spigot 1.21.4 and Paper 1.21.11 and 26.1.2. Server-side checks covered Paper 1.19.4, 1.20.4, 1.21.11, 26.1.1, 26.1.2, 26.2, and 26.3.
