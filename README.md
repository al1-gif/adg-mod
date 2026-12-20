# ADG Mod

<p align="center">
  <img src="src/main/resources/assets/adgmod/icon.png" alt="ADG Mod icon" width="128">
</p>

**ADG Mod** is a QoL mod that makes mining **andesite, diorite and granite** less tedious.

It works with its default settings. Get **Cloth Config** and **Mod Menu** if u want to change them in game.

## Requires
[![Requires Fabric API](https://img.shields.io/badge/Requires-Fabric%20API-blue)](https://modrinth.com/mod/fabric-api)

## Optional

[![Optional Cloth Config](https://img.shields.io/badge/Optional-ClothConfig-yellow)](https://modrinth.com/mod/cloth-config)

[![Optional Mod Menu](https://img.shields.io/badge/Optional-ModMenu-purple)](https://modrinth.com/mod/modmenu)

## Default behavior

```
{
"breakMode": "INSTANTANEOUS",
"maxSizeAction": "ABORT",
"adjacentStopMode": "STOP_ALL",
"adjacentBlocksAllowed": [],
"sneakMode": "SNEAK_ENABLE",
"breakInCreative": false,
"lootInCreative": true,
"maxScanSize": 500,
"minSize": 0,
"maxSize": 100,
"extraVeinBlocks": [],
"durabilityPerBlock": 1.0,
"preserveToolFromBreaking": true
}

```

## Config Screen

![General tab of the config screen](images/config-general.png)

![ADG Blocks tab of the config screen](images/config-adg-blocks.png)

The settings are saved here the first time u save from that screen:

```
config/adg-mod.json
```