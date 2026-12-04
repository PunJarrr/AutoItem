#!/usr/bin/env python3
"""Uploads a release jar to Modrinth and Hangar. Run by .github/workflows/build.yml on a v* tag.

    publish.py changelog <version> <out file>        write that version's CHANGELOG.md section
    publish.py upload <jar> <version> [--dry-run]    upload to every site that has a token

Tokens come from the environment: MODRINTH_TOKEN (scopes: Read projects, Read versions, Create versions)
and HANGAR_API_KEY (permissions: View public info, Is subject member, Create version). The read scopes
let the lookups see a project that is still a draft or in review. A site without a token is skipped with a warning, so a tag still makes
the GitHub release. A version that already exists on a site is skipped, so re-running a tag's workflow
is safe. --dry-run reads the public APIs and prints what would be sent, without uploading anything.

Standard library only.
"""
import json
import os
import re
import sys
import urllib.error
import urllib.request
import uuid

MODRINTH_PROJECT = 'autoitem'      # Modrinth slug
HANGAR_PROJECT = 'AutoItem'        # Hangar project name
MC_MIN, MC_MAX = '1.21', '26.3'    # Supported Minecraft versions (keep in step with README "Supported servers")
MODRINTH_LOADERS = ['paper', 'purpur', 'folia']
USER_AGENT = 'PunJarrr/AutoItem-release (github.com/PunJarrr/AutoItem)'
ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))


def parse(version):
    return tuple(int(p) for p in version.split('.'))


def supported(version):
    """Release versions from MC_MIN to MC_MAX, inclusive. Snapshots and pre-releases are never matched."""
    if not re.fullmatch(r'\d+(\.\d+)*', version):
        return False
    return parse(MC_MIN) <= parse(version) <= parse(MC_MAX)


def changelog(version):
    text = open(os.path.join(ROOT, 'CHANGELOG.md'), encoding='utf-8').read()
    match = re.search(r'^## \[' + re.escape(version) + r'\][^\n]*\n(.*?)(?=^## \[|^\[[^\]]+\]: |\Z)',
                      text, re.S | re.M)
    if not match:
        sys.exit(f'CHANGELOG.md has no "## [{version}]" section')
    return match.group(1).strip() + '\n'


def request(method, url, headers=None, body=None):
    req = urllib.request.Request(url, data=body, method=method, headers={'User-Agent': USER_AGENT, **(headers or {})})
    try:
        with urllib.request.urlopen(req, timeout=60) as resp:
            raw = resp.read()
            return resp.status, (json.loads(raw) if raw else None)
    except urllib.error.HTTPError as e:
        raw = e.read().decode('utf-8', 'replace')
        return e.code, raw
    except urllib.error.URLError as e:
        return 0, str(e.reason)


def multipart(fields):
    """fields: list of (name, filename or None, content type, bytes)."""
    boundary = uuid.uuid4().hex
    out = b''
    for name, filename, ctype, data in fields:
        disp = f'form-data; name="{name}"' + (f'; filename="{filename}"' if filename else '')
        out += (f'--{boundary}\r\nContent-Disposition: {disp}\r\nContent-Type: {ctype}\r\n\r\n').encode() + data + b'\r\n'
    out += f'--{boundary}--\r\n'.encode()
    return {'Content-Type': f'multipart/form-data; boundary={boundary}'}, out


# ---- Modrinth ----

def modrinth(jar, version, notes, dry_run):
    token = os.environ.get('MODRINTH_TOKEN', '')
    if not token and not dry_run:
        print('::warning::MODRINTH_TOKEN is not set; skipping Modrinth')
        return True
    api = 'https://api.modrinth.com/v2'
    auth = {'Authorization': token} if token else {}  # lets lookups see a project that is still a draft or in review
    status, project = request('GET', f'{api}/project/{MODRINTH_PROJECT}', auth)
    if status != 200:
        print(f'::error::Modrinth project "{MODRINTH_PROJECT}" not found ({status}). Create it on modrinth.com first.')
        if not dry_run:
            return False
        project = {'id': 'PROJECT-NOT-CREATED-YET'}
    status, versions = request('GET', f'{api}/project/{project["id"]}/version', auth)
    if status == 200 and any(v['version_number'] == version for v in versions):
        print(f'Modrinth already has {version}; skipping')
        return True
    _, tags = request('GET', f'{api}/tag/game_version')
    games = [t['version'] for t in tags if t['version_type'] == 'release' and supported(t['version'])]
    data = {
        'name': f'AutoItem {version}', 'version_number': version, 'changelog': notes,
        'dependencies': [], 'game_versions': games, 'version_type': 'release',
        'loaders': MODRINTH_LOADERS, 'featured': True, 'project_id': project['id'],
        'file_parts': ['file'], 'primary_file': 'file',
    }
    if dry_run:
        print('Modrinth would get:', json.dumps({**data, 'changelog': f'<{len(notes)} chars>'}, indent=1))
        return True
    headers, body = multipart([
        ('data', None, 'application/json', json.dumps(data).encode()),
        ('file', os.path.basename(jar), 'application/java-archive', open(jar, 'rb').read()),
    ])
    status, resp = request('POST', f'{api}/version', {**auth, **headers}, body)
    if status != 200:
        print(f'::error::Modrinth upload failed ({status}): {resp}')
        return False
    print(f'Modrinth: published {version} (https://modrinth.com/plugin/{MODRINTH_PROJECT}/version/{resp["id"]})')
    return True


# ---- Hangar ----

def hangar(jar, version, notes, dry_run):
    key = os.environ.get('HANGAR_API_KEY', '')
    if not key and not dry_run:
        print('::warning::HANGAR_API_KEY is not set; skipping Hangar')
        return True
    api = 'https://hangar.papermc.io/api/v1'
    auth = {}
    if key:
        status, session = request('POST', f'{api}/authenticate?apiKey={key}')
        if status != 200:
            print(f'::error::Hangar authentication failed ({status}); check HANGAR_API_KEY')
            return False
        auth = {'Authorization': f'Bearer {session["token"]}'}  # lets lookups see an unpublished project
    status, _ = request('GET', f'{api}/projects/{HANGAR_PROJECT}', auth)
    if status != 200:
        print(f'::error::Hangar project "{HANGAR_PROJECT}" not found ({status}). Create it on hangar.papermc.io first.')
        if not dry_run:
            return False
    status, _ = request('GET', f'{api}/projects/{HANGAR_PROJECT}/versions/{version}', auth)
    if status == 200:
        print(f'Hangar already has {version}; skipping')
        return True
    _, groups = request('GET', f'{api}/platforms/PAPER/versions')
    games = [v for g in groups for v in (g['subVersions'] or [g['version']]) if supported(v)]
    upload = {
        'version': version, 'channel': 'Release', 'description': notes,
        'files': [{'platforms': ['PAPER']}],
        'platformDependencies': {'PAPER': sorted(games, key=parse)},
        'pluginDependencies': {},
    }
    if dry_run:
        print('Hangar would get:', json.dumps({**upload, 'description': f'<{len(notes)} chars>'}, indent=1))
        return True
    headers, body = multipart([
        ('versionUpload', None, 'application/json', json.dumps(upload).encode()),
        ('files', os.path.basename(jar), 'application/java-archive', open(jar, 'rb').read()),
    ])
    status, resp = request('POST', f'{api}/projects/{HANGAR_PROJECT}/upload',
                           {**auth, **headers}, body)
    if status != 200:
        print(f'::error::Hangar upload failed ({status}): {resp}')
        return False
    print(f'Hangar: published {version} (https://hangar.papermc.io/PunJarrr/{HANGAR_PROJECT})')
    return True


def main(argv):
    if len(argv) == 3 and argv[0] == 'changelog':
        open(argv[2], 'w', encoding='utf-8').write(changelog(argv[1]))
        return 0
    if len(argv) >= 3 and argv[0] == 'upload':
        jar, version, dry_run = argv[1], argv[2], '--dry-run' in argv
        notes = changelog(version)
        ok = modrinth(jar, version, notes, dry_run)
        ok = hangar(jar, version, notes, dry_run) and ok
        return 0 if ok else 1
    print(__doc__)
    return 2


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
