# Publish a Galacticube jar to Modrinth.
# Usage:
#   $env:MODRINTH_TOKEN = "mrp_..."
#   .\scripts\publish_modrinth.ps1 -Version 2.1.3 -Loader fabric -VersionType beta
#   .\scripts\publish_modrinth.ps1 -Version 2.1.3 -Loader forge -VersionType beta
#   .\scripts\publish_modrinth.ps1 -Version 2.1.3 -Loader neoforge -VersionType beta

param(
	[string]$Version = "2.1.3",
	[ValidateSet("fabric", "forge", "neoforge")]
	[string]$Loader = "fabric",
	[string]$JarPath = "",
	[string]$DisplayName = "",
	[ValidateSet("release", "beta", "alpha")]
	[string]$VersionType = "release",
	[string]$ProjectId = "uMlTdqmk",
	[string]$Environment = "client_and_server"
)

$ErrorActionPreference = "Stop"

if (-not $DisplayName) {
	$loaderTitle = $Loader.Substring(0,1).ToUpper() + $Loader.Substring(1)
	$DisplayName = "Galacticube $Version ($loaderTitle) - Planetary Rover"
	if ($VersionType -ne "release") {
		$DisplayName = "Galacticube $Version $VersionType ($loaderTitle) - Planetary Rover"
	}
}

$token = $env:MODRINTH_TOKEN
if (-not $token) {
	Write-Error "Set MODRINTH_TOKEN (create at https://modrinth.com/settings/account)."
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
$changelog = Get-Content -Raw -Encoding UTF8 $changelogPath

$fileName = [IO.Path]::GetFileName($JarPath)
# Unique version_number per loader (Modrinth uniqueness)
$versionNumber = if ($Loader -eq "fabric") { $Version } else { "$Version+$Loader" }

function Escape-Json([string]$s) {
	if ($null -eq $s) { return "" }
	$s = $s.Replace("\", "\\").Replace('"', '\"').Replace("`r", "\r").Replace("`n", "\n").Replace("`t", "\t")
	return $s
}

$deps = "[]"
if ($Loader -eq "fabric") {
	$deps = @"
[
    {
      "project_id": "P7dR8mSH",
      "dependency_type": "required"
    }
  ]
"@
}

$changelogEsc = Escape-Json $changelog
$data = @"
{
  "name": "$(Escape-Json $DisplayName)",
  "version_number": "$versionNumber",
  "changelog": "$changelogEsc",
  "dependencies": $deps,
  "game_versions": ["1.20.1"],
  "version_type": "$VersionType",
  "loaders": ["$Loader"],
  "environment": "$Environment",
  "featured": true,
  "status": "listed",
  "project_id": "$ProjectId",
  "file_parts": ["$fileName"],
  "primary_file": "$fileName"
}
"@

$tmpJson = Join-Path $env:TEMP "modrinth-version-$versionNumber.json"
[IO.File]::WriteAllText($tmpJson, $data, [Text.UTF8Encoding]::new($false))

Write-Host "Uploading $fileName as $versionNumber ($VersionType, $Loader)..."
$respFile = Join-Path $env:TEMP "modrinth-version-$versionNumber-resp.json"
$httpCode = & curl.exe -sS -o $respFile -w "%{http_code}" -X POST "https://api.modrinth.com/v2/version" `
	-H "Authorization: $token" `
	-H "User-Agent: GalacticubePublisher/1.0 (contact: glukhov)" `
	-F "data=@$tmpJson;type=application/json;filename=data.json" `
	-F "$fileName=@$JarPath;type=application/java-archive"

Write-Host "HTTP $httpCode"
Get-Content -Raw $respFile
Remove-Item $tmpJson, $respFile -Force -ErrorAction SilentlyContinue

if ([int]$httpCode -lt 200 -or [int]$httpCode -ge 300) {
	Write-Error "Modrinth upload failed (HTTP $httpCode)"
}

Write-Host "Done. Check https://modrinth.com/mod/galacticube/versions"
