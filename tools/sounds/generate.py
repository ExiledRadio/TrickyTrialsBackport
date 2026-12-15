"""New recordings of vanilla's own sounds that 1.12.2 does not have (Core's sound.ModernSounds plays the rest from
the game's files).

    python tools/sounds/generate.py

The files are 26.4's, by their hash in Mojang's object store: the same recordings as in the release that brought
them, about half the size.
"""
import hashlib
import os
import sys
import urllib.request

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
import assets  # noqa: E402

# Our path under sounds/ -> hash.
FILES = {
    "entity/leashknot/unleash1": "8021a5503ec3e492aac6fc5da859091cf905d4cd",
    "entity/leashknot/unleash2": "3e1c63a265eb5d14c4b76e342455370cd4b428a3",
    "entity/leashknot/unleash3": "40791b42d490bbf7aba949dbccdc29cf2389922b",
    "mob/horse/zombie/angry": "e884435a863e8d24f03509f0c70d107b651ba4ce",
}

# Events of ours, by 26.4's names; "name" without a namespace is a file above.
EVENTS = {
    "item.lead.untied": ("item.lead.untied", [
        {"name": "entity/leashknot/unleash1"},
        {"name": "entity/leashknot/unleash2"},
        {"name": "entity/leashknot/unleash3"},
    ]),
    "entity.zombie_horse.angry": ("entity.zombie_horse.angry", [
        {"name": "mob/horse/zombie/angry"},
    ]),
}


def fetch(sha1):
    data = urllib.request.urlopen("https://resources.download.minecraft.net/%s/%s" % (sha1[:2], sha1)).read()
    if hashlib.sha1(data).hexdigest() != sha1:
        raise IOError("hash mismatch for " + sha1)
    return data


for path, sha1 in FILES.items():
    assets.write("sounds/%s.ogg" % path, fetch(sha1))

events = {}
for name, (subtitle, sounds) in EVENTS.items():
    events[name] = {"sounds": [dict(s, name="%s:%s" % (assets.MODID, s["name"])) for s in sounds],
                    "subtitle": "subtitles.%s.%s" % (assets.MODID, subtitle)}
if events:
    assets.merge_sounds("sounds", events)
    assets.merge_lang("sounds", sorted({"subtitles.%s.%s=%s" % (assets.MODID, sub, assets.VANILLA_LANG["subtitles." + sub])
                                        for sub, _ in EVENTS.values()}))
print("sounds: %d files, %d events" % (len(FILES), len(events)))
