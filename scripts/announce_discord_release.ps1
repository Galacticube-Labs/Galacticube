# Announce a Galacticube release in Discord (#releases / configured channel).
# Usage:
#   . .\scripts\.secrets.ps1   # sets DISCORD_BOT_TOKEN, DISCORD_RELEASE_CHANNEL_ID
#   .\scripts\announce_discord_release.ps1 -Version 2.1.3.1
#
# Or with env vars already set:
#   $env:DISCORD_BOT_TOKEN = "..."
#   $env:DISCORD_RELEASE_CHANNEL_ID = "..."

param(
	[Parameter(Mandatory = $true)]
	[string]$Version,
	[string]$ChangelogPath = "",
	[switch]$DryRun
)

$ErrorActionPreference = "Stop"
$secrets = Join-Path $PSScriptRoot ".secrets.ps1"
if (Test-Path $secrets) {
	. $secrets
}

if (-not $env:DISCORD_BOT_TOKEN -and -not $DryRun) {
	Write-Error "DISCORD_BOT_TOKEN missing. Copy scripts/.secrets.ps1.example → scripts/.secrets.ps1 and fill values."
}
if (-not $env:DISCORD_RELEASE_CHANNEL_ID) {
	Write-Error "DISCORD_RELEASE_CHANNEL_ID missing."
}

if (-not $ChangelogPath) {
	$candidate = Join-Path $PSScriptRoot "modrinth_changelog_$Version.md"
	if (Test-Path $candidate) { $ChangelogPath = $candidate }
}

$py = Join-Path $PSScriptRoot "discord_announce_release.py"
$argsList = @($py, "--version", $Version, "--channel", $env:DISCORD_RELEASE_CHANNEL_ID)
if ($ChangelogPath) { $argsList += @("--changelog", $ChangelogPath) }
if ($DryRun) { $argsList += "--dry-run" }

Write-Host "Announcing Galacticube $Version on Discord..."
python @argsList
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
Write-Host "Discord announce OK"
