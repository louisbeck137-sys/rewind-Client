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
        raise RuntimeError(f"Expected text not found in {path}: {old[:80]!r}")
    path.write_text(data.replace(old, new, 1), encoding="utf-8")

# Rewind branding; retain the upstream package and internal mod ID for compatibility.
p = root / "gradle.properties"
s = p.read_text(encoding="utf-8")
s = re.sub(r"(?m)^maven_group=.*$", "maven_group=com.rewindclient", s)
s = re.sub(r"(?m)^archives_base_name=.*$", "archives_base_name=rewind-client", s)
p.write_text(s, encoding="utf-8")

replace_once(root / "settings.gradle.kts",
             'rootProject.name = "meteor-client"',
             'rootProject.name = "rewind-client"')

p = root / "build.gradle.kts"
s = p.read_text(encoding="utf-8")
s = s.replace('    id("maven-publish")\n', "")
s = re.sub(r"\npublishing\s*\{[\s\S]*\Z", "\n", s)
p.write_text(s, encoding="utf-8")

p = root / "src/main/resources/fabric.mod.json"
mod = json.loads(p.read_text(encoding="utf-8"))
mod["name"] = "Rewind Client"
mod["description"] = "A Minecraft Fabric utility client based on Meteor Client."
mod["authors"] = ["Rewind Client contributors", "MineGame159", "squidoodly", "seasnail"]
contact = mod.setdefault("contact", {})
contact["homepage"] = "https://github.com/louisbeck137-sys/rewind-Client"
contact["issues"] = "https://github.com/louisbeck137-sys/rewind-Client/issues"
contact["sources"] = "https://github.com/louisbeck137-sys/rewind-Client"
custom = mod.setdefault("custom", {})
custom["rewind-client:upstream"] = "https://github.com/MeteorDevelopment/meteor-client"
custom["rewind-client:upstream_commit"] = upstream_commit
p.write_text(json.dumps(mod, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

replace_once(
    root / "src/main/java/meteordevelopment/meteorclient/gui/themes/meteor/MeteorGuiTheme.java",
    'super("Meteor");', 'super("Rewind");'
)

# Hide the upstream core-client credit line on Minecraft's title screen.
p = root / "src/main/java/meteordevelopment/meteorclient/utils/player/TitleScreenCredits.java"
s = p.read_text(encoding="utf-8")
s = s.replace(
    "    private static final List<Credit> credits = new ArrayList<>();\n",
    "    private static final List<Credit> credits = new ArrayList<>();\n    private static boolean initialized;\n",
    1
)
s = s.replace(
    "    private static void init() {\n        // Add addons\n        for (MeteorAddon addon : AddonManager.ADDONS) add(addon);",
    "    private static void init() {\n        initialized = true;\n"
    "        // Keep addon credits, but omit the upstream core-client credit from the title screen.\n"
    "        for (MeteorAddon addon : AddonManager.ADDONS) {\n"
    "            if (addon != MeteorClient.ADDON) add(addon);\n"
    "        }",
    1
)
s = s.replace("        if (credits.isEmpty()) init();", "        if (!initialized) init();", 1)
s = s.replace(
    "    public static boolean onClicked(double mouseX, double mouseY) {\n        int y = 3;",
    "    public static boolean onClicked(double mouseX, double mouseY) {\n        if (!initialized) init();\n        int y = 3;",
    1
)
p.write_text(s, encoding="utf-8")

replace_once(
    root / "src/main/java/meteordevelopment/meteorclient/systems/config/Config.java",
    '.description("Show Meteor credits on title screen")',
    '.description("Show addon credits on title screen")'
)

# Display Rewind Client in language files while retaining stable translation keys.
lang_dir = root / "src/main/resources/assets/meteor-client/lang"
if lang_dir.exists():
    for p in lang_dir.glob("*.json"):
        lang = json.loads(p.read_text(encoding="utf-8"))
        changed = False
        for key, value in list(lang.items()):
            if value == "Meteor Client":
                lang[key] = "Rewind Client"
                changed = True
        if changed:
            p.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

readme = (
    "# Rewind Client\n\n"
    "Rewind Client is a Minecraft Fabric utility client based on Meteor Client.\n\n"
    "## Upstream and licensing\n\n"
    "This is a modified version of Meteor Client (https://github.com/MeteorDevelopment/meteor-client), "
    f"upstream commit {upstream_commit}.\n\n"
    "Meteor Client is Copyright (c) Meteor Development and licensed under GNU GPL-3.0. "
    "Rewind Client remains licensed under GPL-3.0. The upstream LICENSE and source-file "
    "copyright headers are retained. The source of this modified version is this repository: "
    "https://github.com/louisbeck137-sys/rewind-Client\n\n"
    "Changes include Rewind product metadata, Gradle artifact naming, GUI theme branding, "
    "and the Minecraft title-screen credit display. See NOTICE and LICENSE. "
    "This software is distributed without warranty.\n\n"
    "## Build\n\n"
    "Requirements: Java 25.\n\n"
    "Run ./gradlew build. The JAR is written to build/libs/ as "
    "rewind-client-<minecraft-version>-<build>.jar.\n"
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
    "Rewind modifications: product metadata, build artifact name, GUI theme label, "
    "and removal of the upstream core-client credit line from the Minecraft title screen.\n"
)
(root / "NOTICE").write_text(notice, encoding="utf-8")

# Adapt existing CI to Meteor's version-catalog Gradle configuration.
p = root / ".github/workflows/build.yml"
s = p.read_text(encoding="utf-8")
old = (
    '          ./gradlew --no-daemon clean build\n'
    '          echo "MOD_VERSION=$(grep \'^version=\' gradle.properties | cut -d= -f2)" >> "$GITHUB_ENV"\n'
    '          echo "MC_VERSION=$(grep \'^minecraft_version=\' gradle.properties | cut -d= -f2)" >> "$GITHUB_ENV"\n'
)
new = (
    '          BUILD_NUMBER="$GITHUB_RUN_NUMBER"\n'
    '          ./gradlew --no-daemon -Pbuild_number="$BUILD_NUMBER" clean build\n'
    '          MC_VERSION="$(awk -F \'"\' \'/^minecraft = / {print $2; exit}\' gradle/libs.versions.toml)"\n'
    '          MOD_VERSION="$MC_VERSION-$BUILD_NUMBER"\n'
    '          echo "MOD_VERSION=$MOD_VERSION" >> "$GITHUB_ENV"\n'
    '          echo "MC_VERSION=$MC_VERSION" >> "$GITHUB_ENV"\n'
)
if old not in s:
    raise RuntimeError("Could not locate current build command block in build.yml")
p.write_text(s.replace(old, new, 1), encoding="utf-8")

print(f"Rebranded upstream Meteor Client commit {upstream_commit} as Rewind Client.")
