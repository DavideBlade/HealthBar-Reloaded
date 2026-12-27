"""Prints, as a JSON list, the stable release of the Paper API for each Minecraft version in supported-versions.json.

The releases are read from PaperMC's Maven repository, in the maven-metadata.xml of paper-api (the list Maven itself
reads). Up to 1.21.11 a release is published as "<version>-R0.1-SNAPSHOT"; from 26.1 as "<version>.build.<n>-<channel>",
of which the latest stable build is taken. A listed version without a stable release is left out, with a notice in the
GitHub Actions log: Paper does not support it yet.

Each entry is {"version": <Minecraft version>, "artifact": <Maven version of paper-api>}.

Usage: python3 paper-api-versions.py <path of supported-versions.json>
"""

import json
import re
import sys
import urllib.request
import xml.etree.ElementTree as ElementTree

METADATA = "https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/maven-metadata.xml"


def main() -> int:
    if len(sys.argv) != 2:
        print(__doc__.strip().splitlines()[-1], file=sys.stderr)
        return 2

    with open(sys.argv[1], encoding="utf-8") as file:
        listed = json.load(file)
    with urllib.request.urlopen(METADATA, timeout=30) as response:
        published = [element.text or "" for element in ElementTree.parse(response).getroot().iter("version")]

    selected = []
    for version in listed:
        stable = re.compile(re.escape(version) + r"(?:-R0\.1-SNAPSHOT|\.build\.(\d+)-stable)")
        builds = [(int(match.group(1) or 0), text) for text in published if (match := stable.fullmatch(text))]
        if builds:
            selected.append({"version": version, "artifact": max(builds)[1]})
        else:
            print(f"::notice::Paper has no stable release of {version} yet: not compiled against", file=sys.stderr)

    print(json.dumps(selected))
    return 0


if __name__ == "__main__":
    sys.exit(main())
