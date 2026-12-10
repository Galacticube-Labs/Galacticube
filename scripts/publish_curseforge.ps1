# Upload a Galacticube jar to CurseForge (Client + Server).
# Usage:
#   $env:CURSEFORGE_TOKEN = "uuid-token"
#   .\scripts\publish_curseforge.ps1 -ProjectId 1757320 -Version 2.1.3 -Loader fabric -ReleaseType beta

param(
	[Parameter(Mandatory = $true)]
	[string]$ProjectId,
	[string]$Version = "2.1.3",
	[ValidateSet("fabric", "forge", "neoforge")]
	[string]$Loader = "fabric",
	[string]$JarPath = "",
	[string]$DisplayName = "",
	[ValidateSet("release", "beta", "alpha")]
	[string]$ReleaseType = "release"
)

$ErrorActionPreference = "Stop"

$loaderTitle = $Loader.Substring(0,1).ToUpper() + $Loader.Substring(1)
if (-not $DisplayName) {
	$DisplayName = "Galacticube $Version ($loaderTitle) - Planetary Rover"
	if ($ReleaseType -ne "release") {
		$DisplayName = "Galacticube $Version $ReleaseType ($loaderTitle) - Planetary Rover"
	}
}

if (-not $env:CURSEFORGE_TOKEN) {
	Write-Error "Set CURSEFORGE_TOKEN (CurseForge Account → API Tokens)."
}

if (-not $JarPath) {
	switch ($Loader) {
		"fabric" { $JarPath = Join-Path $PSScriptRoot "..\build\libs\galacticube-fabric-$Version.jar" }
		"forge" { $JarPath = Join-Path $PSScriptRoot "..\forge\build\libs\galacticube-forge-$Version.jar" }
		"neoforge" { $JarPath = Join-Path $PSScriptRoot "..\neoforge\build\libs\galacticube-neoforge-$Version.jar" }
	}
}
$JarPath = (Resolve-Path $JarPath).Path
if (-not (Test-Path $JarPath)) {
	Write-Error "Jar not found: $JarPath"
}

$changelogPath = Join-Path $PSScriptRoot "modrinth_changelog_$Version.md"
if (-not (Test-Path $changelogPath)) {
	$changelogPath = Join-Path $PSScriptRoot "..\CHANGELOG.md"
}

# CurseForge game version tags
$cfLoader = switch ($Loader) {
	"fabric" { "Fabric" }
	"forge" { "Forge" }
	"neoforge" { "NeoForge" }
}

Write-Host "Uploading $(Split-Path $JarPath -Leaf) to CurseForge project $ProjectId ($cfLoader, $ReleaseType)..."

python -c @"
import json, pathlib, urllib.request, uuid, os, sys
token = os.environ['CURSEFORGE_TOKEN']
project_id = '''$ProjectId'''
jar = pathlib.Path(r'''$JarPath''')
changelog = pathlib.Path(r'''$changelogPath''').read_text(encoding='utf-8')
loader = '''$cfLoader'''
meta = {
  'changelog': changelog,
  'changelogType': 'markdown',
  'displayName': '''$DisplayName''',
  'releaseType': '''$ReleaseType''',
  'gameVersionNames': ['1.20.1', loader, 'Client', 'Server'],
}
if loader == 'Fabric':
  meta['relations'] = {'projects': [{'slug': 'fabric-api', 'type': 'requiredDependency'}]}
meta_json = json.dumps(meta, ensure_ascii=False)
boundary = '----GalacticubeBoundary' + uuid.uuid4().hex
parts = []
def add(name, filename, content_type, data):
    parts.append(f'--{boundary}\r\n'.encode())
    disp = f'Content-Disposition: form-data; name=\"{name}\"'
    if filename:
        disp += f'; filename=\"{filename}\"'
    parts.append((disp + '\r\n').encode())
    parts.append(f'Content-Type: {content_type}\r\n\r\n'.encode())
    parts.append(data if isinstance(data, (bytes, bytearray)) else data.encode('utf-8'))
    parts.append(b'\r\n')
add('metadata', None, 'application/json', meta_json)
add('file', jar.name, 'application/java-archive', jar.read_bytes())
parts.append(f'--{boundary}--\r\n'.encode())
req = urllib.request.Request(
    f'https://minecraft.curseforge.com/api/projects/{project_id}/upload-file',
    data=b''.join(parts),
    method='POST',
    headers={
        'X-Api-Token': token,
        'User-Agent': 'GalacticubePublisher/1.0 (contact: glukhov)',
        'Content-Type': f'multipart/form-data; boundary={boundary}',
    },
)
try:
    with urllib.request.urlopen(req, timeout=180) as resp:
        print('HTTP', resp.status)
        print(resp.read().decode('utf-8', errors='replace'))
except Exception as e:
    body = e.read().decode('utf-8', errors='replace') if hasattr(e, 'read') else str(e)
    print('HTTP', getattr(e, 'code', '?'))
    print(body)
    sys.exit(1)
"@

if ($LASTEXITCODE -ne 0) {
	Write-Error "CurseForge upload failed"
}

Write-Host "Done. https://www.curseforge.com/minecraft/mc-mods/galacticube/files"
