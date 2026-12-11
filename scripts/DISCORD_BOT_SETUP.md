# Galacticube Discord bot — post anywhere

The **Galacticube** bot can announce releases and send markdown to **any channel** on the server once it has access.

## 1. Invite with Administrator (one-time)

Open this while logged in as server owner/admin:

```
https://discord.com/api/oauth2/authorize?client_id=1580644543961894934&permissions=8&scope=bot
```

`permissions=8` = **Administrator**. That lets the bot write in `#📢︱mod-announcements` and every other channel (overrides @everyone deny on announcement channels).

If you already invited the bot with weak perms: open the link again → pick the same server → authorize (updates permissions).

## 2. Secrets (`scripts/.secrets.ps1`, gitignored)

```powershell
$env:DISCORD_BOT_TOKEN = "..."   # Developer Portal → Bot → Token
$env:DISCORD_RELEASE_CHANNEL_ID = "1463422892132925516"  # #mod-announcements
```

## 3. Post anywhere

```powershell
# Release notes → default announcements channel
.\scripts\announce_discord_release.ps1 -Version 2.1.3.1

# Release notes → another channel
.\scripts\announce_discord_release.ps1 -Version 2.1.3.1 -ChannelId 1563801079089467433

# Arbitrary markdown / text → any channel
.\scripts\discord_post.ps1 -ChannelId 1563801079089467433 -Content "**Hello** from Galacticube"
.\scripts\discord_post.ps1 -ChannelId 1563801079089467433 -File .\notes.md
```

Copy a channel ID: Discord Settings → Advanced → Developer Mode → right-click channel → Copy Channel ID.

## 4. Known channel IDs (Galacticube 2)

| Channel | ID |
|---------|-----|
| `#📢︱mod-announcements` | `1463422892132925516` |
| `#📜︱space-rules` | `1463421140033605663` |
| `#🚀︱download-links` | `1563800854857908364` |
| `#🌌︱general-chat` | `1563801079089467433` |
| `#📸︱media-and-screenshots` | `1563801134400012388` |
| `#🤖︱bot-commands` | `1563801201668259892` |

Player invite: https://discord.gg/tHMnpWE8QU

Do **not** put GitHub repo links in player-facing posts.
