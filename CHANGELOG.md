# Changelog

## 0.2.0-beta.1

### Added
- Portable Radios now tune in to Analog Audio's FM network: Radio Transmitters, relays and datapack stations. Distance, weather and competing stations affect the sound the same way they do for a Radio Receiver.

### Changed
- Now requires Analog Audio 0.2.0-beta.1, which also needs LampLib. Update on the server and on every client.
- Portable Radios tune from 88.1 to 107.9 MHz instead of 1 to 255. Radios you already have are converted. There are fewer FM frequencies than old ones, so some neighbouring frequencies become the same.
- Two stations on one frequency now mix together, or the stronger one wins, instead of playing static.

### Removed
- **The Radio Broadcaster is gone.** Attach Analog Audio's Radio Transmitter to a Cassette Player instead. Placed Broadcasters disappear when their chunk loads, and Broadcaster items are removed from inventories.
- The `universalFrequencies` config option. FM stations only reach their own dimension.

## 0.1.2

### Changed
- Now requires Analog Audio 0.1.6 instead of 0.1.5-hotfix.1. Update both mods on the server and on every client.

### Fixed
- Analog Audio 0.1.6 patches a critical vulnerability in its client-side audio engine. Earlier versions of Analog Airwaves required an affected version, so updating is strongly recommended.

## 0.1.1

### Added
- Transmitters now render broadcast waves while they're on air, the same as the portable radio.
- **Create:** the Portable Radio is now made by sequenced assembly instead of a crafting table recipe. Start with a Copper Sheet and run it through:
  1. Deploy a Create Transmitter
  2. Deploy Redstone
  3. Deploy a Copper Sheet
  4. Press
  5. Deploy an Iron Nugget
- New Incomplete Portable Radio item. It only appears partway through the sequenced assembly and shows a progress bar.

- **Create:** new `recipes.portableRadioRecipe` config option picks which Portable Radio recipe is used when Create is installed:
  - `CREATE_SEQUENCED_ASSEMBLY` (default): the sequenced assembly above.
  - `CREATE_CRAFTING`: the crafting table recipe with a Create Transmitter, as in 0.1.0.
  - `VANILLA`: the vanilla crafting table recipe.

  Without Create, the vanilla recipe is always used. Changes take effect on server restart or `/reload`.

### Changed
- **Create:** the Portable Radio now defaults to sequenced assembly instead of the crafting table recipe. Set `portableRadioRecipe` to `CREATE_CRAFTING` to keep the 0.1.0 recipe. The Radio Broadcaster recipe is unchanged.

### Fixed
- The Portable Radio recipe now unlocks in the recipe book as soon as you pick up redstone. Before, the advancement needed redstone *and* the recipe already unlocked, so it never fired.

## 0.1.0
- Initial release.
