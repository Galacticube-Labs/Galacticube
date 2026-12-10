# Galacticube Discord release bot

Posts markdown release notes to your Discord server after every Modrinth/CurseForge publish.

## 1. Create the application

1. Open [Discord Developer Portal](https://discord.com/developers/applications) → **New Application** → name `Galacticube Releases`.
2. **Bot** → **Add Bot** → **Reset Token** → copy token into `scripts/.secrets.ps1` as `DISCORD_BOT_TOKEN`.
3. Disable **Public Bot** if you only need your own server (optional).
4. Under **Privileged Gateway Intents** leave everything off (this bot only posts; no gateway needed).

## 2. Invite the bot

Replace `CLIENT_ID` with the Application ID (General Information):

```
https://discord.com/api/oauth2/authorize?client_id=CLIENT_ID&permissions=117760&scope=bot
```

Permissions: View Channel, Send Messages, Embed Links, Attach Files, Read Message History.

Open the link while logged in as a server admin and add the bot to **Galacticube**.

Invite for players: https://discord.gg/tHMnpWE8QU

## 3. Channel ID

1. Discord → User Settings → Advanced → enable **Developer Mode**.
2. Right-click `#releases` (or `#announcements`) → **Copy Channel ID**.
3. Put it in `scripts/.secrets.ps1` as `DISCORD_RELEASE_CHANNEL_ID`.

## 4. Test

```powershell
Copy-Item scripts\.secrets.ps1.example scripts\.secrets.ps1
# edit secrets…
.\scripts\announce_discord_release.ps1 -Version 2.1.3.1 -DryRun
.\scripts\announce_discord_release.ps1 -Version 2.1.3.1
```

## 5. Release ritual

After Modrinth + CurseForge upload, the agent runs:

```powershell
.\scripts\announce_discord_release.ps1 -Version <mod_version>
```

Changelog is taken from `scripts/modrinth_changelog_<version>.md` (English markdown).
