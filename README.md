# Proximity Chat

Chat only reaches players close by (text chat, not voice).

Server-side Fabric mod: it goes on the server only, players join with a normal game.

Minecraft 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3 and 26.4. Requires Fabric API.

- Chat and `/me` reach players within 100 blocks in the same dimension. So do death messages and
  "left the game" messages.
- `/msg` and `/teammsg` are limited too. `/msg` tells you if someone is too far away.
- "Joined the game" messages, `/say` and the server console still reach everyone.

## Settings

Operators can change these while playing. They're saved in `config/proximity-chat.json`.

| Command | |
| --- | --- |
| `/proximitychat` | Show the settings |
| `/proximitychat distance <blocks>` | How far chat reaches (default 100) |
| `/proximitychat privatemessages <nearby\|everyone>` | Who `/msg` and `/teammsg` can reach (default nearby) |
| `/proximitychat joinmessages <nearby\|everyone>` | Who sees join messages (default everyone) |

## Building

`./gradlew build` builds a jar for every Minecraft version into `versions/<mc>/build/libs` (JDK 25).
`./smoketest.sh 26.3 1.21.11` starts a real server for each version and checks the mod in it.
Every merge to `main` publishes a release with all jars and `builds.json`.

## License

GPL-3.0-or-later
