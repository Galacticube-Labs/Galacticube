"""Synthesize unique Mars-dust block SFX (not sand/gravel clones) → OGG."""
from __future__ import annotations

import math
import struct
import subprocess
import wave
from pathlib import Path

import numpy as np

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "src/main/resources/assets/galacticube/sounds/block/mars_dust"
TMP = ROOT / "scripts/_tmp_mars_dust_wav"
SR = 44100


def env(n: int, a: float, d: float, s: float, r: float) -> np.ndarray:
	att = max(1, int(a * SR))
	dec = max(1, int(d * SR))
	rel = max(1, int(r * SR))
	sus = max(0, n - att - dec - rel)
	e = np.concatenate([
		np.linspace(0, 1, att, endpoint=False),
		np.linspace(1, s, dec, endpoint=False),
		np.full(sus, s),
		np.linspace(s, 0, rel),
	])
	if len(e) < n:
		e = np.pad(e, (0, n - len(e)))
	return e[:n]


def band_noise(n: int, rng: np.random.Generator, lo: float, hi: float) -> np.ndarray:
	x = rng.standard_normal(n).astype(np.float64)
	# One-pole HP then LP (vectorized recursive via lfilter-like scan)
	alpha_hp = math.exp(-2 * math.pi * lo / SR)
	dx = np.diff(x, prepend=x[0])
	y = np.empty(n)
	acc = 0.0
	for i, v in enumerate(dx):
		acc = alpha_hp * (acc + v)
		y[i] = acc
	alpha_lp = math.exp(-2 * math.pi * hi / SR)
	z = np.empty(n)
	acc = 0.0
	keep = 1.0 - alpha_lp
	for i, v in enumerate(y):
		acc = keep * v + alpha_lp * acc
		z[i] = acc
	peak = np.max(np.abs(z)) + 1e-9
	return z / peak


def grit_bursts(n: int, rng: np.random.Generator, count: int, bright: float) -> np.ndarray:
	out = np.zeros(n)
	for _ in range(count):
		pos = int(rng.uniform(0.02, 0.55) * n)
		dur = int(rng.uniform(0.008, 0.045) * SR)
		seg = band_noise(dur, rng, 900 + bright * 400, 6500 + bright * 2000)
		seg *= env(dur, 0.001, 0.01, 0.35, 0.02) * rng.uniform(0.35, 1.0)
		end = min(n, pos + dur)
		out[pos:end] += seg[: end - pos]
	return out


def body_thump(n: int, rng: np.random.Generator, pitch: float) -> np.ndarray:
	t = np.arange(n) / SR
	f0 = pitch * rng.uniform(0.92, 1.08)
	sig = np.sin(2 * math.pi * f0 * t) * 0.55
	sig += 0.35 * np.sin(2 * math.pi * f0 * 1.7 * t)
	sig += 0.2 * band_noise(n, rng, 120, 900)
	sig *= env(n, 0.002, 0.04, 0.25, 0.12)
	return sig


def mars_dust_break(rng: np.random.Generator) -> np.ndarray:
	"""Dry oxidised fines: soft body + sharp ceramic grit — not sand hiss, not gravel chunks."""
	n = int(0.28 * SR)
	body = body_thump(n, rng, pitch=95)
	mid = band_noise(n, rng, 400, 2800) * env(n, 0.005, 0.05, 0.4, 0.15) * 0.55
	grit = grit_bursts(n, rng, count=7, bright=0.8) * 0.85
	# Warm dusty tail (finer than gravel)
	tail = band_noise(n, rng, 1500, 5000) * env(n, 0.02, 0.08, 0.2, 0.18) * 0.35
	mix = body * 0.55 + mid + grit + tail
	return soft_limit(mix * 0.9)


def mars_dust_step(rng: np.random.Generator) -> np.ndarray:
	n = int(0.14 * SR)
	body = body_thump(n, rng, pitch=130) * 0.45
	grit = grit_bursts(n, rng, count=4, bright=0.55) * 0.7
	dust = band_noise(n, rng, 800, 4200) * env(n, 0.002, 0.03, 0.25, 0.08) * 0.5
	return soft_limit(body + grit + dust)


def mars_dust_place(rng: np.random.Generator) -> np.ndarray:
	n = int(0.22 * SR)
	body = body_thump(n, rng, pitch=80) * 0.65
	grit = grit_bursts(n, rng, count=5, bright=0.45) * 0.55
	settle = band_noise(n, rng, 300, 2200) * env(n, 0.01, 0.06, 0.3, 0.12) * 0.45
	return soft_limit(body + grit + settle)


def mars_dust_hit(rng: np.random.Generator) -> np.ndarray:
	n = int(0.09 * SR)
	tick = grit_bursts(n, rng, count=3, bright=1.0) * 0.9
	body = body_thump(n, rng, pitch=160) * 0.35
	return soft_limit(tick + body)


def mars_dust_fall(rng: np.random.Generator) -> np.ndarray:
	n = int(0.32 * SR)
	body = body_thump(n, rng, pitch=70) * 0.8
	scatter = grit_bursts(n, rng, count=10, bright=0.7) * 0.75
	dust = band_noise(n, rng, 600, 4500) * env(n, 0.01, 0.1, 0.35, 0.2) * 0.4
	return soft_limit(body + scatter + dust)


def soft_limit(x: np.ndarray) -> np.ndarray:
	peak = np.max(np.abs(x)) + 1e-9
	x = x / peak
	return np.tanh(x * 1.35) * 0.92


def write_wav(path: Path, mono: np.ndarray) -> None:
	path.parent.mkdir(parents=True, exist_ok=True)
	pcm = np.clip(mono, -1, 1)
	pcm16 = (pcm * 32767.0).astype(np.int16)
	with wave.open(str(path), "wb") as w:
		w.setnchannels(1)
		w.setsampwidth(2)
		w.setframerate(SR)
		w.writeframes(pcm16.tobytes())


def to_ogg(wav: Path, ogg: Path) -> None:
	ogg.parent.mkdir(parents=True, exist_ok=True)
	subprocess.run(
		["ffmpeg", "-y", "-i", str(wav), "-c:a", "libvorbis", "-q:a", "5", str(ogg)],
		check=True,
		stdout=subprocess.DEVNULL,
		stderr=subprocess.DEVNULL,
	)


def main() -> None:
	TMP.mkdir(parents=True, exist_ok=True)
	OUT.mkdir(parents=True, exist_ok=True)
	jobs = [
		("break", mars_dust_break, 3),
		("step", mars_dust_step, 4),
		("place", mars_dust_place, 2),
		("hit", mars_dust_hit, 3),
		("fall", mars_dust_fall, 2),
	]
	for kind, fn, count in jobs:
		for i in range(1, count + 1):
			seed_base = {"break": 11, "step": 29, "place": 47, "hit": 67, "fall": 89}[kind]
			rng = np.random.default_rng(2100 + i * 17 + seed_base)
			audio = fn(rng)
			wav = TMP / f"{kind}{i}.wav"
			ogg = OUT / f"{kind}{i}.ogg"
			write_wav(wav, audio)
			to_ogg(wav, ogg)
			print("wrote", ogg.relative_to(ROOT))
	print("Done.")


if __name__ == "__main__":
	main()
