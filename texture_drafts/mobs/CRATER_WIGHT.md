# Crater Wight — Moon night hostile (replaces Lunar Shade)

## Why Lunar Shade failed
- Halo + cloak + visor knight = generic space-ghost, not Moon
- Tall biped reads as Enderman/Vex, not crater fauna
- Cyan flood lights and chest gem look like a lamp, not a predator

## Concept
**Crater Wight** is lunar regolith that learned to hunt. A low, wide cube-chassis with crater pits in the plates. Four thick legs, two pick-claws. Tiny cyan slit eyes only — ice in a visor, not a flashlight.

It sits in shadowed craters during the long lunar night, then rushes the player. Daylight on the surface burns it (same as old spawn rule).

## Read in-game
- Silhouette: squat spider-golem, ~1.4 blocks tall, ~1.8 wide
- Palette: ash / silver / cool slate; warm ochre only on top-left faces
- Identity: crater pockmarks on every large face, interlocking stone plates
- No halo, cape, horns, or chest gem

## Combat (keep simple)
- Night-only Moon spawn
- Melee rush + short slowness on hit (dust in the suit)
- No teleport blink (that was Enderman)
- Optional later: burrow into dust for 1s if hit in open light

## Ship next
1. User approves this sheet
2. Hand-grid model + 128² house skin in `texture_drafts/mobs/`
3. Replace `lunar_shade` entity id or migrate to `crater_wight` (spawn egg, biome modifier, lang)
