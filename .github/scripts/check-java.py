"""Validates that the Java version the jar needs is accepted by every Minecraft version listed as supported. For each
Minecraft version in supported-versions.json, of any platform, BuildTools publishes the Java versions it accepts, as class file versions
(61 = Java 17, 65 = Java 21). Prints a table of the results to the GitHub Actions summary.

Usage: python3 check-java.py <jar> <path of supported-versions.json>
"""

import json
import os
import sys
import urllib.request
import zipfile


def jar_class_version(path: str) -> int:
    """The highest class file version among the classes of the jar (own and shaded)."""
    with zipfile.ZipFile(path) as jar:
        # Classes under META-INF/versions/ are loaded only by newer Java versions (multi-release jars)
        return max(int.from_bytes(jar.read(name)[6:8], "big") for name in jar.namelist()
                   if name.endswith(".class") and not name.startswith("META-INF/versions/"))


def main() -> int:
    if len(sys.argv) != 3:
        print(__doc__.strip().splitlines()[-1], file=sys.stderr)
        return 2

    needed = jar_class_version(sys.argv[1])
    with open(sys.argv[2], encoding="utf-8") as file:
        platforms = json.load(file)
    # The Java a Minecraft version accepts is the same on every platform
    listed = sorted({version for versions in platforms.values() for version in versions},
                    key=lambda version: [int(part) for part in version.split(".")])

    rows = [f"| Minecraft | Java it accepts | Runs the jar (Java {needed - 44})? |", "|---|---|---|"]
    failed = False
    for version in listed:
        with urllib.request.urlopen(f"https://hub.spigotmc.org/versions/{version}.json", timeout=30) as response:
            low, high = json.load(response)["javaVersions"]
        runs = needed <= high
        if not runs:
            print(f"::error::Minecraft {version} accepts Java {low - 44} to {high - 44}: the jar needs Java {needed - 44}")
            failed = True
        rows.append(f"| {version} | {low - 44} to {high - 44} | {'yes' if runs else 'no'} |")

    summary = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary:
        with open(summary, "a", encoding="utf-8") as file:
            file.write("\n".join(rows) + "\n")
    print("\n".join(rows))
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
