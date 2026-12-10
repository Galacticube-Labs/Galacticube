#!/usr/bin/env python3
"""Post a Galacticube release announcement to Discord (bot token).

Env / args:
  DISCORD_BOT_TOKEN          Bot token (required)
  DISCORD_RELEASE_CHANNEL_ID Channel snowflake (required)
  Version via --version, changelog via --changelog path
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
GITHUB = "https://github.com/Galacticube-Labs/Galacticube"
INVITE = "https://discord.gg/tHMnpWE8QU"
# Brand blue from banner / Discord accent
EMBED_COLOR = 0x3B82F6


def truncate(text: str, limit: int) -> str:
	text = text.strip()
	if len(text) <= limit:
		return text
	return text[: max(0, limit - 1)].rstrip() + "…"


def load_changelog(path: Path | None, version: str) -> str:
	if path and path.is_file():
		return path.read_text(encoding="utf-8")
	# Prefer versioned Modrinth changelog next to this script
	here = Path(__file__).resolve().parent
	candidates = [
		here / f"modrinth_changelog_{version}.md",
		here.parent / "CHANGELOG.md",
	]
	for c in candidates:
		if c.is_file():
			raw = c.read_text(encoding="utf-8")
			if c.name == "CHANGELOG.md":
				# Take the first ## section that mentions the version
				chunks = raw.split("\n## ")
				for chunk in chunks:
					if version in chunk.split("\n", 1)[0]:
						body = chunk if chunk.startswith("#") else "## " + chunk
						return truncate(body, 3500)
				return truncate(raw, 3500)
			return raw
	return f"Galacticube **{version}** is out for Minecraft 1.20.1 (Fabric / Forge / NeoForge)."


def build_payload(version: str, changelog: str, channel: str) -> dict:
	# Discord markdown in content + structured embed
	md = truncate(changelog, 3800)
	content = (
		f"**Galacticube `{version}` is live!**\n"
		f"Minecraft **1.20.1** · Fabric · Forge · NeoForge\n\n"
		f"{md}\n\n"
		f"📥 [Modrinth]({MODRINTH}) · [CurseForge]({CURSEFORGE}) · [GitHub]({GITHUB})\n"
		f"💬 Invite friends: {INVITE}"
	)
	# Keep content under Discord's 2000-char limit for messages;
	# put the long body in the embed description when needed.
	if len(content) <= 2000:
		return {
			"content": content,
			"allowed_mentions": {"parse": []},
		}

	embed_desc = truncate(changelog, 4000)
	return {
		"content": (
			f"**Galacticube `{version}` is live!** · MC **1.20.1** · "
			f"[Modrinth]({MODRINTH}) · [CurseForge]({CURSEFORGE}) · [GitHub]({GITHUB})"
		),
		"embeds": [
			{
				"title": f"Galacticube {version}",
				"description": embed_desc,
				"url": MODRINTH,
				"color": EMBED_COLOR,
				"footer": {"text": "Required on client and dedicated server · matching loader jar"},
			}
		],
		"allowed_mentions": {"parse": []},
	}


def post_message(token: str, channel_id: str, payload: dict) -> dict:
	url = f"{DISCORD_API}/channels/{channel_id}/messages"
	data = json.dumps(payload).encode("utf-8")
	req = urllib.request.Request(
		url,
		data=data,
		method="POST",
		headers={
			"Authorization": f"Bot {token}",
			"Content-Type": "application/json",
			"User-Agent": "GalacticubeReleaseBot/1.0 (https://github.com/Galacticube-Labs/Galacticube)",
		},
	)
	try:
		with urllib.request.urlopen(req, timeout=60) as resp:
			return json.loads(resp.read().decode("utf-8"))
	except urllib.error.HTTPError as e:
		body = e.read().decode("utf-8", errors="replace")
		raise SystemExit(f"Discord API HTTP {e.code}: {body}") from e


def main() -> int:
	parser = argparse.ArgumentParser(description="Announce a Galacticube release on Discord")
	parser.add_argument("--version", required=True, help="e. and 2.1.3.1")
	parser.add_argument("--changelog", type=Path, default=None, help="Markdown changelog file")
	parser.add_argument("--channel", default=os.environ.get("DISCORD_RELEASE_CHANNEL_ID", ""))
	parser.add_argument("--dry-run", action="store_true")
	args = parser.parse_args()

	token = os.environ.get("DISCORD_BOT_TOKEN", "").strip()
	channel = (args.channel or "").strip()
	if not args.dry_run and not token:
		print("Set DISCORD_BOT_TOKEN", file=sys.stderr)
		return 1
	if not channel:
		print("Set DISCORD_RELEASE_CHANNEL_ID or pass --channel", file=sys.stderr)
		return 1

	changelog = load_changelog(args.changelog, args.version)
	payload = build_payload(args.version, changelog, channel)
	if args.dry_run:
		print(json.dumps(payload, indent=2, ensure_ascii=False))
		return 0

	result = post_message(token, channel, payload)
	print(f"Posted message id={result.get('id')} channel={channel}")
	return 0


if __name__ == "__main__":
	raise SystemExit(main())
