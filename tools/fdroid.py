"""Prepare the stable release marker or print a pinned fdroiddata recipe."""
import argparse
from pathlib import Path
import re
import subprocess

ROOT = Path(__file__).resolve().parents[1]
DIST = ROOT / "docs/distribution"
MARKER = DIST / "version-code.txt"
RECIPE = DIST / "pl.dakil.dakilio.yml"


def git(*args):
    return subprocess.check_output(["git", *args], cwd=ROOT, text=True).strip()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("action", choices=["prepare", "recipe"])
    parser.add_argument("version", help="Stable version, e.g. 1.3.2")
    args = parser.parse_args()
    version = args.version
    if not re.fullmatch(r"[0-9]+\.[0-9]+\.[0-9]+", version):
        parser.error("Use MAJOR.MINOR.PATCH without a tag prefix or preview suffix")
    # Keep in sync with versionCodeOf in app/build.gradle.kts.
    major, minor, patch = map(int, version.split("."))
    code = major * 1_000_000 + minor * 1_000 + patch
    if major > 2000 or minor >= 1000 or patch >= 1000 or not code:
        parser.error("Version outside the app's supported range")
    if args.action == "prepare":
        if code < int(MARKER.read_text()):
            parser.error("Refusing to lower the release version code")
        MARKER.write_text(f"{code}\n")
        print(f"Commit {MARKER.relative_to(ROOT)} with the release. Changelog filename: {code}.txt")
        return

    commit = git("rev-parse", "--verify", f"refs/tags/v{version}^{{commit}}")
    if git("show", f"{commit}:{MARKER.relative_to(ROOT)}") != str(code):
        parser.error("Release marker does not match the tag")
    for field in ("short_description", "full_description"):
        if not git("show", f"{commit}:fastlane/metadata/android/en-US/{field}.txt"):
            parser.error(f"Missing {field} in the release")
    recipe = RECIPE.read_text()
    for key, value in (("versionName", version), ("versionCode", code), ("commit", commit),
                       ("CurrentVersion", version), ("CurrentVersionCode", code)):
        recipe, count = re.subn(rf"(?m)^( *-? *{key}: ).+$", rf"\g<1>{value}", recipe)
        if count != 1:
            parser.error(f"Expected exactly one {key} in the recipe")
    print(recipe, end="")


if __name__ == "__main__":
    main()
