<p align="center">
  <img src="banner.png">
</p>

# Oculus (unofficial 1.16.5 port fork)

Oculus brings [Iris](https://github.com/IrisShaders/Iris)-style shader pack support to Minecraft **1.16.5** on
**Forge**.

This repository is an **unofficial fork**:

* [Iris](https://github.com/IrisShaders/Iris) is the original shader mod (Fabric / Quilt).
* [Oculus](https://github.com/Asek3/Oculus) (1.16.5 branch) is an unofficial Forge port of Iris.
* This repository is a further unofficial fork of that 1.16.5 port.

It is not affiliated with, or supported by, the Iris team.

## Disclaimer

Oculus is not and never will be compatible with OptiFine!

## Requirements

* Minecraft 1.16.5
* Forge 36 or newer
* [Rubidium](https://www.curseforge.com/minecraft/mc-mods/rubidium) 0.2.13 or newer. This is declared in
  `mods.toml`, so Forge will tell you if it is missing or too old.

## Features

* Performance. Oculus should fully utilize your graphics card when paired with optimization mods like Rubidium.
* Mod compatibility. Oculus should make a best effort to be compatible with modded environments.
* Backwards compatibility. All existing ShadersMod / OptiFine shader packs should just work on Oculus, without any
  modifications required.
* A well-organized codebase. Working with Oculus code should be a pleasant experience overall.

## Building

```
./gradlew build
```

The mod jar is written to `build/libs/` (use the jar without a `-dev`, `-shadow` or `-sources` suffix).
The CI workflows in `.github/workflows` use JDK 17; the code itself targets Java 8.

## Credits and support

* The upstream Oculus README states that the 1.16.5 port was developed with the help of ChatGPT.
* Upstream Oculus community Discord: https://discord.gg/UCsyn5RS4s
* If you want to financially support the people whose work this builds on, see the upstream author's
  [Patreon](https://patreon.com/asek3). This fork has no funding links of its own.

## License

[LGPL-3.0](LICENSE). Third-party components bundled with or vendored into Oculus are listed in
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
