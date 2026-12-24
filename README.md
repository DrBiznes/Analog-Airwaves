![banner](https://github.com/user-attachments/assets/f27eecd1-93c1-4e42-9874-91fd9a21e6ba)

A small addon for [Analog Audio](https://modrinth.com/mod/analog-audio) that adds a portable radio.

Analog Audio lets you build a radio station. This mod lets you walk around listening to it!!

## Starting a station

Stations are made with Analog Audio's own blocks:

1. Attach a Radio Transmitter to a Cassette Player.
2. Right-click the transmitter, set it to FM and pick a frequency.
3. Play a tape, then tune a portable radio to the same frequency.

Wire the transmitter to a radio tower to reach further.

## What's up

- **Portable radios** play music while held, or while placed and powered on.
- **They hear any FM station in range**: transmitters, relays and datapack stations. Reception works like Analog Audio's Radio Receiver with no tower, so distance, weather and competing stations all affect the sound.
- **Each portable radio has its own volume**, independent of the station. Sneak and scroll while holding one to set it from 0% to 150%; the level shows above the hotbar and in the tooltip.
- Volume is set on the radio in hand, not on a placed one. A placed radio keeps the volume it was placed with, so pick it up, adjust, and set it back down to change it.
- Portable radios are FM only. They don't pick up AM voice, and they can't tune to password-protected frequencies.
- **Create mod integration** When Create is installed, Create-specific recipes are used. The Portable Radio recipe can be set in the config to sequenced assembly (default), a crafting table recipe with Create items, or the vanilla recipe.

## Updating from 0.1.2

The Radio Broadcaster is gone. Placed ones disappear when their chunk loads, and ones in inventories are removed. Rebuild stations with a Radio Transmitter. Portable radios stay, and their old 1-255 frequency is converted to FM.

 Requires [Analog Audio 0.2.0-beta.1](https://modrinth.com/mod/analog-audio/version/9B8t0j0C) and [LampLib](https://modrinth.com/mod/lamplib).
