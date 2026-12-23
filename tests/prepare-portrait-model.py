"""Build the passive HUD bank from pinned public game art with Pillow >= 9.1.

Run python3 tests/prepare-portrait-model.py --fetch once to populate the cache.
Then run node tests/package-hud-icons.cjs with sharp to pack new HUD WebPs.
Use --check to compare an offline rebuild with the bundled vectors and labels.
The public source manifest excludes in-game captures and account information.
"""
import argparse
import hashlib
import json
import math
import re
import urllib.request
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "assets"
SOURCES = ROOT / "tests/fixtures/public-hud.json"
WINDOWS = {
    "active": [(5,0,175,56), (0,0,180,56), (10,0,170,56), (5,0,175,52), (5,2,175,58)],
    "reserve": [(25,-10,165,54), (20,-10,165,54), (30,-10,165,54), (25,-8,165,52), (25,-12,165,56)],
}


def load_source(path, entry, fetch, circle=False):
    if path.is_file():
        raw = path.read_bytes()
    elif fetch:
        url = entry["url"]
        if not url.startswith(("https://act-webstatic.hoyoverse.com/darkmatter/nap/",
                               "https://cdn.gachabase.net/zzz/assets/")):
            raise ValueError("Unexpected HUD source")
        with urllib.request.urlopen(url, timeout=30) as response:
            raw = response.read(200_000)
    else:
        raise FileNotFoundError(f"Missing {path.name}. Supply --fetch or --source.")
    if hashlib.sha256(raw).hexdigest() != entry["sha256"]:
        raise ValueError(f"Unexpected content for {path.name}")
    if not path.exists():
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(raw)
    with Image.open(path) as source:
        if circle:
            if source.size != (142, 142):
                raise ValueError(f"Unexpected form icon size for {path.name}")
            return source.convert("RGBA")
        if source.height != 64 or not 140 <= source.width <= 180:
            raise ValueError(f"Unexpected canvas for {path.name}")
        rgba = source.convert("RGBA")
    # The game's HUD composites transparency against a dark plate.
    bg = Image.new("RGBA", rgba.size, (0, 0, 0, 255))
    bg.alpha_composite(rgba)
    return bg.convert("RGB")


def windows(role, width):
    # The source atlas can trim empty columns on either side. Sample each
    # plausible registration without stretching the face to fill a wider box.
    margin = 180 - width
    if margin <= 4:
        offsets = [margin // 2]
        boxes = WINDOWS[role]
    else:
        steps = math.ceil(margin / 6)
        offsets = [round(i * margin / steps) for i in range(steps + 1)]
        boxes = WINDOWS[role][:2]
    for shift in offsets:
        for left, top, right, bottom in boxes:
            yield left - shift, top, right - shift, bottom


def features(agent_id, image):
    for role in WINDOWS:
        active = role == "active"
        for box in windows(role, image.width):
            pooled = image.crop(box).resize((24, 12), Image.Resampling.BOX)
            yield dict(id=agent_id, kind="combat", role=role, x=64 if active else 290,
                       y=26 if active else 24, w=62 if active else 38,
                       h=22 if active else 16, rgb=list(pooled.tobytes()))


def form_features(agent_id, form_id, image, settings):
    # Base Lindverne and Dracaene use square public icons. Compute feature
    # averages directly in icon coordinates. No captured pixels are saved.
    for role in WINDOWS:
        for x, y, width, height, neutral in settings[role]:
            rgb = []
            for row in range(12):
                # The top of the small reserve plate is dark behind the frame.
                gain = (0, 0, .2)[row] if role == "reserve" and row < 3 else 1
                for col in range(24):
                    sums, count = [0, 0, 0], 0
                    for py in range(y + row*height//12, y + (row+1)*height//12):
                        for px in range(x + col*width//24, x + (col+1)*width//24):
                            pixel = image.getpixel((px, py)) if 0 <= px < image.width and 0 <= py < image.height else (0, 0, 0, 0)
                            for channel in range(3):
                                sums[channel] += pixel[channel]*pixel[3] + neutral*(255-pixel[3])
                            count += 1
                    rgb.extend(round(v*gain/(255*count)) for v in sums)
            yield dict(id=agent_id, form=form_id, kind="combat", role=role, rgb=rgb)


def build(args):
    agents = json.loads(SOURCES.read_text())["agents"]
    catalog = json.loads((ASSETS / "combat-catalog.json").read_text())["agents"]
    if not agents or not all(str(a["id"]) in agents for a in catalog):
        raise ValueError("Incomplete HUD agent manifest")
    avatars = json.loads((ASSETS / "avatars.json").read_text())
    for agent_id, avatar in avatars.items():
        row = agents[agent_id]
        known = set(row["sprites"]) | {row.get("original", {}).get("sprite")}
        for form in [avatar, *avatar.get("Skins", {}).values()]:
            name = Path(form["CircleIcon"]).stem.replace("IconRoleCircle", "IconRoleGeneral")
            if name not in known:
                raise ValueError(f"Unregistered HUD sprite {name} for {agent_id}")
    legacy, supplemental, labels = [], [], {}
    for agent_id, row in sorted(agents.items()):
        if not re.fullmatch(r"[0-9]{4}", agent_id):
            raise ValueError("Invalid agent ID")
        if not row.get("original") and not row.get("sprites"):
            raise ValueError(f"No public image for {agent_id}")
        labels[agent_id] = dict(name=row["name"], image=f"hud/{agent_id}.webp")
        forms = row.get("forms", {})
        if forms:
            labels[agent_id]["forms"] = {}
        for form_id, form in forms.items():
            if not re.fullmatch(r"[0-9]{4}", form_id):
                raise ValueError("Invalid form ID")
            icon = labels[agent_id]["image"]
            if form_id != agent_id:
                source = args.source / f"IconRoleCircle{form_id}.png"
                image = load_source(source, form, args.fetch, circle=True)
                supplemental.extend(form_features(agent_id, form_id, image, form))
                icon = f"hud/{form_id}.png"
                target = ASSETS / icon
                if args.check:
                    if target.read_bytes() != source.read_bytes():
                        raise ValueError(f"Unexpected form art for {form_id}")
                else:
                    target.write_bytes(source.read_bytes())
            labels[agent_id]["forms"][form_id] = dict(name=form["name"], image=icon)
        if "original" in row:
            source = args.source / f"HoYo-{agent_id}.png"
            legacy.extend(features(agent_id, load_source(source, row["original"], args.fetch)))
        seen = set()
        for key, entry in sorted(row["sprites"].items()):
            if not re.fullmatch(r"IconRoleGeneral[0-9_]+", key):
                raise ValueError("Invalid HUD sprite")
            if entry["sha256"] in seen:
                continue
            seen.add(entry["sha256"])
            image = load_source(args.source / (key + ".png"), entry, args.fetch)
            form_id = key.split("_")[0].replace("IconRoleGeneral", "")
            for ref in features(agent_id, image):
                if form_id in forms:
                    ref["form"] = form_id
                supplemental.append(ref)
    models = legacy + supplemental
    if args.check:
        for label in labels.values():
            with Image.open(ASSETS / label["image"]) as card:
                if card.height != 64 or not 140 <= card.width <= 180:
                    raise ValueError(f"Invalid HUD image {label['image']}")
                card.verify()
    files = {
        ASSETS / "portraits.json": json.dumps(models, separators=(",", ":")),
        ASSETS / "hud-agents.js": "const HUD_AGENTS=" + json.dumps(labels, indent=2) + ";\n",
    }
    for path, content in files.items():
        if args.check:
            if path.read_text() != content:
                raise ValueError(f"{path.name} differs from the pinned public data")
        else:
            path.write_text(content)
    print(len(models), "public portrait vectors for", len(labels), "agents")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", type=Path, default=ROOT / "reference/hud-public")
    parser.add_argument("--fetch", action="store_true")
    parser.add_argument("--check", action="store_true")
    build(parser.parse_args())
