#!/usr/bin/env python3
"""Verify the dual-ARM standalone APK preserves the universal app's payload.

The app still supports ARM32 and ARM64 with every ARM native library intact.
Only x86/x86_64 native binaries are omitted from the smaller installer. Android Gradle Plugin builds and signs each APK; never rezip signed APKs.
"""
import argparse
import hashlib
import pathlib
import re
import shutil
import subprocess
import zipfile

ARM_ABIS = {"arm64-v8a", "armeabi-v7a"}
ABIS = ARM_ABIS | {"x86", "x86_64"}
APP_ID = "dk.valhallatv.mobile.debug"


def digest(apk, entry):
    with apk.open(entry) as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def inventory(path):
    with zipfile.ZipFile(path) as apk:
        native = {}
        common = {}
        names = apk.namelist()
        if len(set(names)) != len(names):
            raise ValueError(f"{path}: duplicate ZIP entries")
        for entry in apk.infolist():
            if entry.is_dir():
                continue
            name = entry.filename
            parts = name.split("/")
            if len(parts) == 3 and parts[0] == "lib" and name.endswith(".so"):
                native.setdefault(parts[1], {})[parts[2]] = digest(apk, entry)
            elif not re.fullmatch(
                r"META-INF/(?:MANIFEST\.MF|[^/]+\.(?:SF|RSA|DSA|EC))", name, flags=re.IGNORECASE
            ):
                # Includes all dex, assets, resources, Java service metadata and
                # any other shared content, not just the largest files.
                common[name] = digest(apk, entry)
        if "classes.dex" not in common or "AndroidManifest.xml" not in names:
            raise ValueError(f"{path}: missing standalone application code or manifest")
        return native, common


def attest(path, apksigner, aapt):
    signature = subprocess.check_output(
        [str(apksigner), "verify", "--print-certs", str(path)], text=True
    )
    certs = re.findall(r"certificate SHA-256 digest:\s*([0-9a-fA-F]+)", signature)
    if not certs:
        raise ValueError(f"{path}: no verified signer certificate")
    badging = subprocess.check_output([str(aapt), "dump", "badging", str(path)], text=True)
    package = re.search(
        r"^package: name='([^']+)' versionCode='([^']+)' versionName='([^']*)'",
        badging, flags=re.MULTILINE,
    )
    if not package or package.group(1) != APP_ID:
        raise ValueError(f"{path}: unexpected application identity")
    return (tuple(sorted(c.lower() for c in certs)), package.groups())


def verify(input_dir, output_dir, apksigner, aapt):
    base = input_dir / "universal.apk"
    arm = input_dir / "arm.apk"
    base_native, base_common = inventory(base)
    arm_native, arm_common = inventory(arm)
    if set(base_native) != ABIS:
        raise ValueError(f"universal APK is missing an architecture: {set(base_native)}")
    if set(arm_native) != ARM_ABIS:
        raise ValueError(f"smaller APK must support both ARM architectures: {set(arm_native)}")
    if arm_common != base_common:
        mismatch = set(arm_common) ^ set(base_common)
        mismatch |= {name for name in set(arm_common) & set(base_common)
                     if arm_common[name] != base_common[name]}
        raise ValueError(f"changed shared app payload: {sorted(mismatch)[:15]}")
    for abi in sorted(ARM_ABIS):
        if arm_native[abi] != base_native[abi]:
            raise ValueError(f"{abi}: missing or changed native library")
        print(f"{abi}: {len(arm_native[abi])} native libraries verified")
    if attest(arm, apksigner, aapt) != attest(base, apksigner, aapt):
        raise ValueError("version, application ID or signing key differs")
    if arm.stat().st_size >= base.stat().st_size:
        raise ValueError("ARM installer is not smaller")
    output_dir.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(base, output_dir / "Valhalla-IO-universal.apk")
    shutil.copyfile(arm, output_dir / "Valhalla-IO-ARM-mobile-TV.apk")
    saved = 100 * (1 - arm.stat().st_size / base.stat().st_size)
    print(f"universal: {base.stat().st_size:,} bytes")
    print(f"ARM mobile/TV: {arm.stat().st_size:,} bytes ({saved:.1f}% smaller); "
          f"{len(arm_common)} shared entries and signing identity verified")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--input", type=pathlib.Path, required=True)
    parser.add_argument("--output", type=pathlib.Path, required=True)
    parser.add_argument("--apksigner", type=pathlib.Path, required=True)
    parser.add_argument("--aapt", type=pathlib.Path, required=True)
    args = parser.parse_args()
    verify(args.input, args.output, args.apksigner, args.aapt)


if __name__ == "__main__":
    main()
