# Galacticube 2.1.4

Release for Minecraft **1.20.1** — Fabric, Forge, and NeoForge.

## Features

- **Rover Cargo Trailer** — towable 27-slot cart; hitch/unhitch with empty hand near a Planetary Rover; sneak to open inventory
- **Titan Methane Refinery** — Methane Bucket → Rocket Fuel on Titan (and anywhere you bring methane)
- **Iapetus Ridge Survey** — cross bright ice ↔ dark regolith for advancement *Crossing the Terminus* + survey log

## Fixes

- **Flight suit jetpack** — works in every dimension (including Overworld); sneak or look up to thrust from the ground; velocity syncs to the client; needs a charged battery
- **Solar panel ↔ energy cable** — panel collision no longer blocks cables beside the pole; cable arms connect to solar / generator / charger; generators no longer lose energy when the network is full
- **World rejoin (“No access to the world”)** — session.lock race after leaving multi-dimension worlds on Windows; deferred load + lock retry

## Creative / UI

- Galacticube tab icon = Earth desk globe; Rockets tab keeps the rocket
- Planet **globes** only in the Galacticube creative tab
- Solar panel model — thicker support pole

## Notes

- Install the jar that matches your loader — jars are **not** interchangeable
- Required on **both** client and dedicated server
