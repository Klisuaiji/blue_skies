"""Launch the NeoForge 1.21.1 (2) test client and capture startup log.

Local-only helper; not part of the mod jar.
"""
import json
import os
import subprocess
import sys

GAME = r"D:\mc\.minecraft\versions\1.21.1-NeoForge_21.1.267 - 副本 (2)"
VERSION = "1.21.1-NeoForge_21.1.267 - 副本 (2)"
JSON_PATH = os.path.join(GAME, "1.21.1-NeoForge_21.1.267.json")
LIB_ROOT = r"D:\mc\.minecraft\libraries"
ASSETS = r"D:\mc\.minecraft\assets"
NATIVES = os.path.join(GAME, VERSION + "-natives")
JAVA = r"D:\Java\bin\java.exe"

data = json.load(open(JSON_PATH, encoding="utf-8"))


def allowed(entry):
    if isinstance(entry, str):
        return True
    rules = entry.get("rules")
    if not rules:
        return True
    ok = False
    for rule in rules:
        match = True
        os_rule = rule.get("os")
        if os_rule:
            if os_rule.get("name") not in (None, "windows"):
                match = False
            if os_rule.get("arch") not in (None, "x86_64"):
                match = False
        if rule.get("features"):
            match = False
        if match:
            ok = rule.get("action") == "allow"
    return ok


classpath = [os.path.join(GAME, VERSION + ".jar")]
for lib in data.get("libraries", []):
    if not allowed(lib):
        continue
    artifact = lib.get("downloads", {}).get("artifact")
    if artifact and artifact.get("path"):
        classpath.append(os.path.join(LIB_ROOT, artifact["path"]))
seen, cp = set(), []
for p in classpath:
    if p not in seen:
        seen.add(p)
        cp.append(p)

asset_index = data.get("assetIndex", {}).get("id", data.get("assets", "17"))
subs = {
    "natives_directory": NATIVES,
    "launcher_name": "PCL",
    "launcher_version": "1.0",
    "classpath": os.pathsep.join(cp),
    "classpath_separator": os.pathsep,
    "library_directory": LIB_ROOT,
    "version_name": VERSION,
    "game_directory": GAME,
    "assets_root": ASSETS,
    "assets_index_name": asset_index,
    "auth_player_name": "kulisaiji",
    "auth_uuid": "00000000000030099B3A9DB5BEBCF009",
    "auth_access_token": "offline",
    "auth_xuid": "",
    "clientid": "${clientid}",
    "user_type": "msa",
    "version_type": "PCL",
    "resolution_width": "854",
    "resolution_height": "480",
    "fml.neoForgeVersion": "21.1.267",
    "fml.fmlVersion": "4.0.45",
    "fml.mcVersion": "1.21.1",
}


def sub(s):
    if isinstance(s, str):
        for k, v in subs.items():
            s = s.replace("${" + k + "}", str(v))
        return s
    return s


def flatten(entries):
    out = []
    for e in entries:
        if isinstance(e, str):
            out.append(sub(e))
        elif isinstance(e, dict):
            if allowed(e):
                v = e.get("value")
                if isinstance(v, list):
                    out.extend(flatten(v))
                elif isinstance(v, str):
                    out.append(sub(v))
    return out


jvm = flatten(data.get("arguments", {}).get("jvm", []))
if not jvm:
    jvm = flatten(data.get("jvmArguments", []))
game_args = flatten(data.get("arguments", {}).get("game", []))
if not game_args:
    game_args = sub(data.get("minecraftArguments", "")).split()
# Optionally enter a world directly so command classes (and their mixins) initialize.
# --world=NAME selects a specific save; a non-existent name makes Minecraft create a fresh world.
if "--quickplay" in sys.argv:
    world = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--world=")), "新的世界")
    game_args = game_args + ["--quickPlaySingleplayer", world]
main = data["mainClass"]
cmd = [JAVA] + jvm + [main] + game_args
log_path = os.path.join(GAME, "logs", "workbuddy-launch-verify.log")
os.makedirs(os.path.dirname(log_path), exist_ok=True)
with open(log_path, "w", encoding="utf-8", errors="replace") as f:
    f.write("COMMAND: " + " ".join(cmd) + "\n\n")
    f.flush()
    p = subprocess.Popen(cmd, cwd=GAME, stdout=f, stderr=subprocess.STDOUT)
    print("started pid", p.pid, "log", log_path)
    sys.stdout.flush()
    p.wait()
    print("exit", p.returncode)
