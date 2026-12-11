#!/usr/bin/env python3
"""Post a message to any Discord channel via the Galacticube bot token.

Env:
  DISCORD_BOT_TOKEN  (required)

Args:
  --channel CHANNEL_ID
  --content TEXT   or  --file path.md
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


def post(token: str, channel_id: str, content: str, embeds: list | None = None) -> dict:
	payload: dict = {"content": content[:2000], "allowed_mentions": {"parse": []}}
	if embeds:
		payload["embeds"] = embeds
	data = json.dumps(payload).encode("utf-8")
	req = urllib.request.Request(
		f"{DISCORD_API}/channels/{channel_id}/messages",
		data=data,
		method="POST",
		headers={
			"Authorization": f"Bot {token}",
			"Content-Type": "application/json",
			"User-Agent": "GalacticubeReleaseBot/1.0",
		},
	)
	try:
		with urllib.request.urlopen(req, timeout=60) as resp:
			return json.loads(resp.read().decode("utf-8"))
	except urllib.error.HTTPError as e:
		body = e.read().decode("utf-8", errors="replace")
		raise SystemExit(f"Discord API HTTP {e.code}: {body}") from e


def main() -> int:
	p = argparse.ArgumentParser()
	p.add_argument("--channel", required=True)
	p.add_argument("--content", default="")
	p.add_argument("--file", type=Path, default=None)
	args = p.parse_args()

	token = os.environ.get("DISCORD_BOT_TOKEN", "").strip()
	if not token:
		print("Set DISCORD_BOT_TOKEN", file=sys.stderr)
		return 1

	text = args.content
	if args.file:
		text = args.file.read_text(encoding="utf-8")
	if not text.strip():
		print("Empty content", file=sys.stderr)
		return 1

	# Split long markdown into content + overflow embed if needed
	if len(text) <= 2000:
		result = post(token, args.channel, text)
	else:
		result = post(
			token,
			args.channel,
			text[:1900] + "…",
			embeds=[{
				"description": text[1900:5900],
				"color": 0x3B82F6,
			}],
		)
	print(f"Posted id={result.get('id')} channel={args.channel}")
	return 0


if __name__ == "__main__":
	raise SystemExit(main())
