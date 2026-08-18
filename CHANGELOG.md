# Remote Controlled 1.0.0 — Minecraft 1.21.1 (Fabric + NeoForge)

Remote Controlled now runs on **both Fabric and NeoForge**, restructured as an Architectury
multiloader project (see `docs/MULTILOADER_MIGRATION.md` for the technical writeup).

## New
- **NeoForge support.** The energy remote charges through Forge Energy (FE) machines on
  NeoForge, and through Team Reborn Energy chargers on Fabric.
- **Remote Controlled creative tab** with all the remotes, so they're easy to find and spawn.
- **Bound-block icon overlay**: a remote that is bound to a block shows a mini icon of that
  block in the bottom-right corner of its item icon, in the hotbar and any inventory.
- Everything from the 1.20.1 update below.

## Notes
- Fabric requires Fabric API, Architectury API and Forge Config API Port (v21.1+).
- NeoForge requires Architectury API.
- Bindings and stored energy survive world upgrades from 1.20.1 (item NBT migrates into the
  new data components automatically).

---

# Remote Controlled 1.0.0 — Minecraft 1.20.1

Updated the mod to Minecraft 1.20.1 (Fabric).

## New
- The Universal Energy Remote is now craftable: surround a Universal Remote with copper ingots and redstone.
- The Universal Energy Remote has its own green texture.
- A Remote Controlled creative tab with all the remotes.
- Bound remotes show a mini icon of the controlled block on the item icon.
- Binding a block now shows a "Bound to ..." confirmation message.
- New config option `energyMaxIO` to control how fast the energy remote charges.
- `xpPerUse` can now be set to `-1` to disable the XP cost entirely.
- All messages and tooltips can now be translated into other languages.

## Fixed
- Two remotes could interfere with each other — bindings could get wiped or the wrong block could open when holding one remote and using another.
- Holding a remote no longer keeps *every* screen open at any distance — only screens the remote itself opened stay open.
- Remotes now work from the off hand.
- Unbound remotes no longer show "Controlling: Air" in their tooltip.
- A remote bound to a double chest now opens the full double chest instead of one half.
- The range option now locks the remote to the block's dimension, as the config always claimed.
- The XP cost now reads your real XP total — it previously broke after using an enchanting table or anvil.
- Remotes renamed on an anvil no longer act as if they were bound.
- Cleared remotes ("Block cannot be found") now properly reset to an unbound state.

## Notes
- Requires Fabric API and [Forge Config API Port](https://modrinth.com/mod/forge-config-api-port) (v8+).
- The config file moved to `config/remote_controlled-common.toml` (the old AutoConfig `furc.json5` is no longer used).
