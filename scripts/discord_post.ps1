# Post markdown/text to any channel in the Galacticube Discord via the bot.
# Usage:
#   .\scripts\discord_post.ps1 -ChannelId 1463... -Content "Hello"
#   .\scripts\discord_post.ps1 -ChannelId 1463... -File .\notes.md
#
# Needs DISCORD_BOT_TOKEN in scripts/.secrets.ps1
# Bot must have Send Messages in that channel (Administrator invite recommended).

param(
	[Parameter(Mandatory = $true)]
	[string]$ChannelId,
	[string]$Content = "",
	[string]$File = ""
)

$ErrorActionPreference = "Stop"
$secrets = Join-Path $PSScriptRoot ".secrets.ps1"
if (Test-Path $secrets) { . $secrets }

if (-not $env:DISCORD_BOT_TOKEN) {
	Write-Error "DISCORD_BOT_TOKEN missing in scripts/.secrets.ps1"
}

$py = Join-Path $PSScriptRoot "discord_post.py"
$argsList = @($py, "--channel", $ChannelId)
if ($File) {
	$argsList += @("--file", $File)
} else {
	$argsList += @("--content", $Content)
}
python @argsList
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
