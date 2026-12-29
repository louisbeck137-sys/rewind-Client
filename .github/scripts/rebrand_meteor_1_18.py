#!/usr/bin/env python3
from __future__ import annotations

import json
import re
import sys
from pathlib import Path

root = Path.cwd()
upstream_commit = sys.argv[1] if len(sys.argv) > 1 else "unknown"


def replace_once(path: Path, old: str, new: str) -> None:
    data = path.read_text(encoding="utf-8")
    if old not in data:
        raise RuntimeError(f"Expected text not found in {path}: {old[:100]!r}")
    path.write_text(data.replace(old, new, 1), encoding="utf-8")


def replace_property(path: Path, key: str, value: str) -> None:
    data = path.read_text(encoding="utf-8")
    data, count = re.subn(
        rf"(?m)^{re.escape(key)}\s*=\s*.*$",
        f"{key}={value}",
        data,
    )
    if count != 1:
        raise RuntimeError(f"Expected exactly one {key} property in {path}, got {count}")
    path.write_text(data, encoding="utf-8")


# Preserve the original Meteor internal mod ID and Java packages for compatibility.
properties = root / "gradle.properties"
replace_property(properties, "mod_version", "1.0")
replace_property(properties, "maven_group", "com.rewindclient")
replace_property(properties, "archives_base_name", "rewind-client")

fabric_path = root / "src/main/resources/fabric.mod.json"
mod = json.loads(fabric_path.read_text(encoding="utf-8"))
mod["name"] = "Rewind Client"
mod["description"] = "A Minecraft Fabric utility client based on Meteor Client."
mod["authors"] = ["rewind", "MineGame159", "squidoodly", "seasnail"]
contact = mod.setdefault("contact", {})
contact["homepage"] = "https://github.com/louisbeck137-sys/rewind-Client"
contact["issues"] = "https://github.com/louisbeck137-sys/rewind-Client/issues"
contact["sources"] = "https://github.com/louisbeck137-sys/rewind-Client"
custom = mod.setdefault("custom", {})
custom["rewind-client:upstream"] = "https://github.com/MeteorDevelopment/meteor-client"
custom["rewind-client:upstream_commit"] = upstream_commit
fabric_path.write_text(json.dumps(mod, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

replace_once(
    root / "src/main/java/meteordevelopment/meteorclient/gui/themes/meteor/MeteorGuiTheme.java",
    'super("Meteor");',
    'super("Rewind");',
)

# Keep addon credits, while changing the core-client title-screen credit.
title_path = root / "src/main/java/meteordevelopment/meteorclient/utils/player/TitleScreenCredits.java"
title = title_path.read_text(encoding="utf-8")
title, sort_count = re.subn(
    r'value\.sections\.get\(0\)\.text\.equals\("Meteor Client "\)',
    'value.sections.get(0).text.startsWith("Rewind Client")',
    title,
    count=1,
)
if sort_count != 1:
    raise RuntimeError("Could not locate the title-screen credit sorting expression")
old_credit = '''        credit.sections.add(new Section(addon.name, addon.color.getPacked()));
        credit.sections.add(new Section(" by ", GRAY));

        for (int i = 0; i < addon.authors.length; i++) {
            if (i > 0) {
                credit.sections.add(new Section(i == addon.authors.length - 1 ? " & " : ", ", GRAY));
            }

            credit.sections.add(new Section(addon.authors[i], WHITE));
        }'''
new_credit = '''        String displayName = addon == AddonManager.METEOR ? "Rewind Client" : addon.name;
        String[] displayAuthors = addon == AddonManager.METEOR
            ? new String[] {"rewind build on Meteor Client"}
            : addon.authors;

        credit.sections.add(new Section(displayName, addon.color.getPacked()));
        credit.sections.add(new Section(" by ", GRAY));

        for (int i = 0; i < displayAuthors.length; i++) {
            if (i > 0) {
                credit.sections.add(new Section(i == displayAuthors.length - 1 ? " & " : ", ", GRAY));
            }

            credit.sections.add(new Section(displayAuthors[i], WHITE));
        }'''
if old_credit not in title:
    raise RuntimeError("Could not locate the historical title-screen credit builder")
title = title.replace(old_credit, new_credit, 1)
title_path.write_text(title, encoding="utf-8")

config_path = root / "src/main/java/meteordevelopment/meteorclient/systems/config/Config.java"
replace_once(
    config_path,
    'Show Meteor credits on title screen',
    'Show addon credits on title screen',
)
replace_once(
    config_path,
    'Minecraft {mc_version} - Meteor Client {version}',
    'Minecraft {mc_version} - Rewind Client {version}',
)

main_path = root / "src/main/java/meteordevelopment/meteorclient/MeteorClient.java"
main_text = main_path.read_text(encoding="utf-8")
main_text = main_text.replace('LoggerFactory.getLogger("Meteor Client")', 'LoggerFactory.getLogger("Rewind Client")')
main_text = main_text.replace('Initializing Meteor Client', 'Initializing Rewind Client')
main_path.write_text(main_text, encoding="utf-8")

lang_dir = root / "src/main/resources/assets/meteor-client/lang"
if lang_dir.exists():
    for path in lang_dir.glob("*.json"):
        lang = json.loads(path.read_text(encoding="utf-8"))
        changed = False
        for key, value in list(lang.items()):
            if value == "Meteor Client":
                lang[key] = "Rewind Client"
                changed = True
        if changed:
            path.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

readme = (
    "# Rewind Client\n\n"
    "Rewind Client is a Minecraft Fabric utility client based on Meteor Client.\n\n"
    "## Minecraft version\n\n"
    "Minecraft Java Edition 1.18.2, Fabric Loader 0.14.7, Java 17.\n\n"
    "## Build\n\n"
    "Run `./gradlew build` with Java 17. The remapped JAR is written to `build/libs/`.\n\n"
    "## Upstream and licensing\n\n"
    f"This version is based on Meteor Client commit {upstream_commit}: "
    "https://github.com/MeteorDevelopment/meteor-client.\n\n"
    "Meteor Client is Copyright (c) Meteor Development and licensed under GNU GPL-3.0. "
    "Rewind Client remains licensed under GPL-3.0. The upstream LICENSE and source-file "
    "copyright headers are retained. The modified source is published in this repository.\n"
)
(root / "README.md").write_text(readme, encoding="utf-8")

notice = (
    "Rewind Client upstream attribution\n"
    "==================================\n\n"
    "Rewind Client is a modified version of Meteor Client.\n\n"
    "Upstream: https://github.com/MeteorDevelopment/meteor-client\n"
    f"Upstream commit: {upstream_commit}\n\n"
    "Original copyright: Copyright (c) Meteor Development.\n"
    "Individual source-file copyright notices are preserved.\n\n"
    "License: GNU General Public License version 3.0 (GPL-3.0). See LICENSE.\n\n"
    "Rewind modifications: product metadata, Gradle artifact name, GUI theme label, "
    "logger/window branding, language labels, and title-screen credit display.\n"
)
(root / "NOTICE").write_text(notice, encoding="utf-8")

print(f"Rebranded upstream Meteor Client commit {upstream_commit} as Rewind Client for Minecraft 1.18.2.")
