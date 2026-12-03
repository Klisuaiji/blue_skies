# Self-test data pack

`blue_skies_selftest` is a throwaway data pack used to exercise the mod inside a real
client instead of only reading code. Drop it into `run/world/datapacks/` and run
`/reload`, then:

| function | what it does |
| --- | --- |
| `bs_test:setup` | builds a stone platform in the sky at y=299 and force-loads it |
| `bs_test:blocks` | places every registered block once in a 26-wide grid at y=301 |
| `bs_test:mobs` | summons every summonable entity in rows in front of the player |
| `bs_test:armor` | equips the charoite set and sword on the player |
| `bs_test:arena` | glass-walled arena on the platform, player inside |

Functions run from RCON have no player context, so `@s` inside them means the
command source; teleport with the player name instead.
