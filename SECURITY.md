# Security Policy

## Supported versions

This is an unofficial fork of Oculus for Minecraft 1.16.5 (Forge). Only the latest release of this fork is
supported; fixes are not backported to older builds.

## Reporting a vulnerability

Please do not open a public issue containing exploit details.

- If private vulnerability reporting is enabled for this repository, use **Security -> Report a vulnerability**.
- Otherwise, open an issue that only says you have a security report (no technical details) and a maintainer will
  arrange a private channel.

This mod is a client-side renderer; the most relevant classes of problem are unsafe handling of untrusted shader
packs / resource packs (for example path handling when loading or copying packs) and crashes triggered by
crafted pack contents.
