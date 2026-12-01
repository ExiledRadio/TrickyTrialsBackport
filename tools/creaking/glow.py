"""The glowing awake creaking heart (not vanilla, paleGarden.creakingHeartGlow): animated strips made from 1.21.11's awake
textures, the orange core slowly brightening and dimming, a slow eerie ebb with a long dim rest.

    python -I tools/creaking/glow.py            # writes the two strips and their .mcmeta
    python -I tools/creaking/glow.py --preview  # also writes build/heartglow/ previews (frames sheet, a GIF)

Only the bright core moves: a pixel counts as core by its saturation and brightness (the grey bark and the dark red
wood around the veins stay as they are), and the glow fades out over the 3 pixels next to each edge, so a block's
edge matches its neighbor's at every frame. Frame 0 is the vanilla texture exactly. With
the switch off the game loads vanilla's still texture instead (palegarden/client/HeartGlowSprites).
"""
import colorsys
import json
import math
import os
import sys

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
import assets  # noqa: E402

# The ebb: one cycle of PERIOD ticks, FRAMES frames of PERIOD / FRAMES ticks each, blended by the game (interpolate).
PERIOD = 120         # 6 s
FRAMES = 40
SHAPE = 1.6          # above 1: a longer dim rest, a shorter swell
EDGE = 3             # pixels over which the glow fades out at each edge

# How far a core pixel moves toward its hot color at the top of a beat.
HOT = (1.30, 1.55, 1.25)   # r, g, b multipliers: orange toward yellow
HOT_ADD = (28, 30, 6)


def beat(t):
    """The glow at t (0..1 of a cycle): 0 at rest (t 0), 1 at the swell's top (t 0.5)."""
    return ((1.0 - math.cos(2.0 * math.pi * t)) / 2.0) ** SHAPE


def core_weight(rgb):
    """0 for bark and the dark wood around the veins, up to 1 for the hottest core pixels."""
    r, g, b = (c / 255.0 for c in rgb)
    h, s, v = colorsys.rgb_to_hsv(r, g, b)
    if s < 0.6 or v < 0.62:
        return 0.0
    return min(1.0, (v - 0.62) / 0.3) * 0.6 + 0.4


def edge_weight(x, y, w, h):
    """1 inside, falling to 0 at the texture's edges."""
    d = min(x, y, w - 1 - x, h - 1 - y)
    return min(1.0, d / float(EDGE))


def hot(rgb, k):
    out = []
    for c, m, a in zip(rgb, HOT, HOT_ADD):
        target = min(255.0, c * m + a)
        out.append(int(round(c + (target - c) * k)))
    return tuple(out)


def frames_of(img):
    img = img.convert("RGBA")
    w, h = img.size
    frames = []
    for f in range(FRAMES):
        p = beat(f / float(FRAMES))
        out = img.copy()
        px = out.load()
        src = img.load()
        for y in range(h):
            for x in range(w):
                r, g, b, a = src[x, y]
                k = core_weight((r, g, b)) * edge_weight(x, y, w, h) * p
                if k > 0:
                    px[x, y] = hot((r, g, b), k) + (a,)
        frames.append(out)
    return frames


def strip(frames):
    w, h = frames[0].size
    out = Image.new("RGBA", (w, h * len(frames)))
    for i, f in enumerate(frames):
        out.paste(f, (0, i * h))
    return out


def main():
    preview = "--preview" in sys.argv
    # Frame 0 is vanilla's texture, at rest: the beats start after it.
    names = {"creaking_heart_awake": "creaking_heart_awake_glow", "creaking_heart_top_awake": "creaking_heart_top_awake_glow"}
    sheets = []
    for src, dst in names.items():
        img = Image.open(__import__("io").BytesIO(assets.jar_bytes("assets/minecraft/textures/block/%s.png" % src)))
        frames = frames_of(img)
        out = os.path.join(assets.ASSETS, "textures", "block", dst + ".png")
        strip(frames).save(out)
        with open(out + ".mcmeta", "w", newline="\n") as f:
            json.dump({"animation": {"frametime": PERIOD // FRAMES, "interpolate": True}}, f, indent=2)
            f.write("\n")
        print("%s: %d frames of %d ticks" % (dst, FRAMES, PERIOD // FRAMES))
        sheets.append(frames)
    if preview:
        d = os.path.join(assets.ROOT, "build", "heartglow")
        os.makedirs(d, exist_ok=True)
        scale = 16
        side = sheets[0]
        sheet = Image.new("RGBA", (len(side) * 17 * 4, 17 * 4 * 2), (40, 40, 40, 255))
        for row, fr in enumerate(sheets):
            for i, f in enumerate(fr):
                sheet.paste(f.resize((64, 64), Image.NEAREST), (i * 68, row * 68))
        sheet.save(os.path.join(d, "frames.png"))
        # A GIF at the game's pace: 20 ticks a second, frames blended as interpolate does.
        gif = []
        for tick in range(PERIOD):
            i = tick // (PERIOD // FRAMES)
            frac = (tick % (PERIOD // FRAMES)) / float(PERIOD // FRAMES)
            a = side[i].convert("RGB")
            b = side[(i + 1) % FRAMES].convert("RGB")
            gif.append(Image.blend(a, b, frac).resize((16 * scale, 16 * scale), Image.NEAREST))
        gif[0].save(os.path.join(d, "throb.gif"), save_all=True, append_images=gif[1:], duration=50, loop=0)
        print("previews in", d)


if __name__ == "__main__":
    main()
