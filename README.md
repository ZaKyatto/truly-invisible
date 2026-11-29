# Truly Invisible

Server-side Fabric mod for Minecraft 26.3 that makes invisibility actually hide players:

- No effect particles visible to other players while invisible.
- Optional anonymized (or hidden) death, kill and advancement messages.
- Optional complete invisibility to mobs until the player attacks them.

Everything is configurable, and vanilla behavior is always available through the config.
Vanilla clients can join; nothing needs to be installed client-side.

## Development

- Run a dev server: `./gradlew runServer`
- Build the jar: `./gradlew build` (output in `build/libs`)
