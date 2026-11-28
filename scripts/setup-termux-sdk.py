#!/usr/bin/env python3
"""Install verified official SDK data/JARs; native aapt2 comes from Termux."""
from pathlib import Path
import hashlib
import re
import urllib.request
import zipfile

ROOT = Path(__file__).resolve().parents[1]
SDK = Path.home() / '.local/share/atmo-android-sdk'
CACHE = ROOT / '.build-cache'
REPOSITORY = 'https://dl.google.com/android/repository/'
PACKAGES = [
    ('platforms;android-37.0', 'platform-37.0_r02.zip',
     'ed8ebf7f8822a4de5686d427f237d2fa30ff7410', 'platforms/android-37.0'),
    ('build-tools;37.0.0', 'build-tools_r37_linux.zip',
     '70954e99f4c3d9d46ee70fa32624672fe7cd6ebe', 'build-tools/37.0.0'),
]

def fetch(name):
    dest = CACHE / name
    if not dest.exists():
        partial = dest.with_suffix(dest.suffix + '.part')
        with urllib.request.urlopen(REPOSITORY + name, timeout=60) as response, partial.open('wb') as out:
            while data := response.read(1024 * 1024):
                out.write(data)
        partial.rename(dest)
    return dest


def main():
    CACHE.mkdir(exist_ok=True)
    src = fetch('repository2-3.xml').read_text()
    namespaces = re.search(r'<sdk:sdk-repository (.*?)>', src)[1]
    license_text = re.search(r'<license .*?</license>', src, re.S)[0]
    for package, archive, expected, folder in PACKAGES:
        dest = SDK / folder
        if (dest / 'package.xml').exists():
            continue
        data = fetch(archive)
        if hashlib.sha1(data.read_bytes()).hexdigest() != expected:
            raise SystemExit(f'Checksum mismatch: {archive}; delete it and retry.')
        dest.parent.mkdir(parents=True, exist_ok=True)
        with zipfile.ZipFile(data) as zipped:
            # Archives are pinned official downloads, still reject unsafe paths.
            if any(Path(n).is_absolute() or '..' in Path(n).parts for n in zipped.namelist()):
                raise SystemExit('Unsafe archive path')
            top = zipped.namelist()[0].split('/')[0]
            zipped.extractall(dest.parent)
        extracted = dest.parent / top
        if extracted != dest:
            extracted.rename(dest)
        local = re.search(r'<remotePackage path="' + re.escape(package) + r'".*?</remotePackage>', src, re.S)[0]
        local = local.replace('remotePackage', 'localPackage')
        local = re.sub(r'<archives>.*?</archives>|<channelRef[^>]*/>', '', local, flags=re.S)
        (dest / 'package.xml').write_text('<?xml version="1.0" encoding="utf-8"?>\n'
            '<common:repository ' + namespaces + '>' + license_text + local + '</common:repository>')
        print('Installed', package)
    (ROOT / 'local.properties').write_text('sdk.dir=' + str(SDK) + '\n')
    print('SDK:', SDK)

if __name__ == '__main__':
    main()
