# Announce a Galacticube release in Discord.
# Default channel: #📢︱mod-announcements (DISCORD_RELEASE_CHANNEL_ID).
# Override: -ChannelId <snowflake> to post anywhere the bot can access.
#
#   .\scripts\announce_discord_release.ps1 -Version 2.1.3.1
#   .\scripts\announce_discord_release.ps1 -Version 2.1.3.1 -ChannelId 1563801079089467433

param(
	[Parameter(Mandatory = $true)]
	[string]$Version,
	[string]$ChangelogPath = "",
	[string]$ChannelId = "",
	[switch]$DryRun
)

$ErrorActionPreference = "Stop"
$secrets = Join-Path $PSScriptRoot ".secrets.ps1"
if (Test-Path $secrets) {
	. $secrets
}

if (-not $ChannelId) {
	$ChannelId = $env:DISCORD_RELEASE_CHANNEL_ID
}

$hasBot = (-not [string]::IsNullOrWhiteSpace($env:DISCORD_BOT_TOKEN)) -and `
	(-not [string]::IsNullOrWhiteSpace($ChannelId))
$hasWebhook = -not [string]::IsNullOrWhiteSpace($env:DISCORD_WEBHOOK_URL)

if (-not $DryRun -and -not $hasBot -and -not $hasWebhook) {
	Write-Error "Set DISCORD_BOT_TOKEN + channel id (recommended) or DISCORD_WEBHOOK_URL in scripts/.secrets.ps1"
}

if (-not $ChangelogPath) {
	$candidate = Join-Path $PSScriptRoot "modrinth_changelog_$Version.md"
	if (Test-Path $candidate) { $ChangelogPath = $candidate }
}

$py = Join-Path $PSScriptRoot "discord_announce_release.py"
$argsList = @($py, "--version", $Version)
if ($ChannelId) { $argsList += @("--channel", $ChannelId) }
if ($env:DISCORD_WEBHOOK_URL -and -not $hasBot) {
	$argsList += @("--webhook", $env:DISCORD_WEBHOOK_URL)
}
if ($ChangelogPath) { $argsList += @("--changelog", $ChangelogPath) }
if ($DryRun) { $argsList += "--dry-run" }

Write-Host "Announcing Galacticube $Version on Discord..."
python @argsList
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
Write-Host "Discord announce OK"
