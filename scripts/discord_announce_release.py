#!/usr/bin/env python3
"""Post a Galacticube release announcement to Discord.

Preferred: DISCORD_BOT_TOKEN + channel (works in any channel if bot has access /
Administrator). Optional DISCORD_WEBHOOK_URL as fallback for one fixed channel.
"""

from __future__ import annotations

import argparse
import json
import os
import sys
import urllib.error
import urllib.request
from pathlib import Path

DISCORD_API = "https://discord.com/api/v10"
MODRINTH = "https://modrinth.com/mod/galacticube/versions"
CURSEFORGE = "https://www.curseforge.com/minecraft/mc-mods/galacticube/files"
INVITE = "https://discord.gg/tHMnpWE8QU"
EMBED_COLOR = 0x3B82F6


def truncate(text: str, limit: int) -> str:
	text = text.strip()
	if len(text) <= limit:
		return text
	return text[: max(0, limit - 1)].rstrip() + "…"


def load_changelog(path: Path | None, version: str) -> str:
	if path and path.is_file():
		return path.read_text(encoding="utf-8")
	here = Path(__file__).resolve().parent
	candidates = [
		here / f"modrinth_changelog_{version}.md",
		here.parent / "CHANGELOG.md",
	]
	for c in candidates:
		if c.is_file():
			raw = c.read_text(encoding="utf-8")
			if c.name == "CHANGELOG.md":
				chunks = raw.split("\n## ")
				for chunk in chunks:
					if version in chunk.split("\n", 1)[0]:
						body = chunk if chunk.startswith("#") else "## " + chunk
						return truncate(body, 3500)
				return truncate(raw, 3500)
			return raw
	return f"Galacticube **{version}** is out for Minecraft 1.20.1 (Fabric / Forge / NeoForge)."


def build_payload(version: str, changelog: str) -> dict:
	md = truncate(changelog, 3800)
	content = (
		f"**Galacticube `{version}` is live!**\n"
		f"Minecraft **1.20.1** · Fabric · Forge · NeoForge\n\n"
		f"{md}\n\n"
		f"📥 [Modrinth]({MODRINTH}) · [CurseForge]({CURSEFORGE})\n"
		f"💬 Invite friends: {INVITE}"
	)
	if len(content) <= 2000:
		return {"content": content, "allowed_mentions": {"parse": []}}

	return {
		"content": (
			f"**Galacticube `{version}` is live!** · MC **1.20.1** · "
			f"[Modrinth]({MODRINTH}) · [CurseForge]({CURSEFORGE})"
		),
		"embeds": [
			{
				"title": f"Galacticube {version}",
				"description": truncate(changelog, 4000),
				"url": MODRINTH,
				"color": EMBED_COLOR,
				"footer": {"text": "Required on client and dedicated server · matching loader jar"},
			}
		],
		"allowed_mentions": {"parse": []},
	}


def post_json(url: str, payload: dict, headers: dict) -> dict:
	data = json.dumps(payload).encode("utf-8")
	req = urllib.request.Request(url, data=data, method="POST", headers=headers)
	try:
		with urllib.request.urlopen(req, timeout=60) as resp:
			raw = resp.read().decode("utf-8")
			return json.loads(raw) if raw else {}
	except urllib.error.HTTPError as e:
		body = e.read().decode("utf-8", errors="replace")
		raise SystemExit(f"Discord API HTTP {e.code}: {body}") from e


def main() -> int:
	parser = argparse.ArgumentParser(description="Announce a Galacticube release on Discord")
	parser.add_argument("--version", required=True)
	parser.add_argument("--changelog", type=Path, default=None)
	parser.add_argument("--channel", default=os.environ.get("DISCORD_RELEASE_CHANNEL_ID", ""))
	parser.add_argument("--webhook", default=os.environ.get("DISCORD_WEBHOOK_URL", ""))
	parser.add_argument("--dry-run", action="store_true")
	args = parser.parse_args()

	webhook = (args.webhook or "").strip()
	token = os.environ.get("DISCORD_BOT_TOKEN", "").strip()
	channel = (args.channel or "").strip()

	changelog = load_changelog(args.changelog, args.version)
	payload = build_payload(args.version, changelog)

	if args.dry_run:
		print(json.dumps(payload, indent=2, ensure_ascii=False))
		return 0

	ua = "GalacticubeReleaseBot/1.0"

	# Prefer bot → any channel. Webhook only if bot path unavailable.
	if token and channel:
		result = post_json(
			f"{DISCORD_API}/channels/{channel}/messages",
			payload,
			{
				"Authorization": f"Bot {token}",
				"Content-Type": "application/json",
				"User-Agent": ua,
			},
		)
		print(f"Posted via bot id={result.get('id')} channel={channel}")
		return 0

	if webhook:
		url = webhook if "wait=" in webhook else (
			webhook + ("&" if "?" in webhook else "?") + "wait=true"
		)
		result = post_json(
			url,
			payload,
			{"Content-Type": "application/json", "User-Agent": ua},
		)
		print(f"Posted via webhook id={result.get('id')}")
		return 0

	print(
		"Set DISCORD_BOT_TOKEN + DISCORD_RELEASE_CHANNEL_ID (any channel) "
		"or DISCORD_WEBHOOK_URL",
		file=sys.stderr,
	)
	return 1


if __name__ == "__main__":
	raise SystemExit(main())
