import os
import pathlib
import shutil
import zipfile

SUBMIT_ID = "209135763"
ALL_IDS = [
    "209135763",
    "326541281",
    "326528130",
]

ex4 = pathlib.Path(__file__).resolve().parent
staging = ex4 / "submission_staging"
out = ex4 / f"{SUBMIT_ID}.zip"

if staging.exists():
    shutil.rmtree(staging)
staging.mkdir(parents=True)

(staging / "ids.txt").write_text("\n".join(ALL_IDS) + "\n", encoding="utf-8")
(ex4 / "ids.txt").write_text("\n".join(ALL_IDS) + "\n", encoding="utf-8")

for name in [
    "cup",
    "jflex",
    "external_jars",
    "manifest",
    "src",
]:
    shutil.copytree(ex4 / name, staging / "ex4" / name)

shutil.copy2(ex4 / "Makefile", staging / "ex4" / "Makefile")

staged_jflex = staging / "ex4" / "external_jars" / "jflex-1.9.1.jar"
if staged_jflex.exists():
    staged_jflex.unlink()

for gen in ["Lexer.java", "Parser.java", "TokenNames.java"]:
    p = staging / "ex4" / "src" / gen
    if p.exists():
        p.unlink()

if out.exists():
    out.unlink()

with zipfile.ZipFile(out, "w", compression=zipfile.ZIP_DEFLATED) as zf:
    for walk_root, dirs, files in os.walk(staging):
        dirs[:] = [d for d in dirs if d not in (".git", "__pycache__")]
        for f in files:
            if f == ".DS_Store":
                continue
            full = pathlib.Path(walk_root) / f
            rel = full.relative_to(staging).as_posix()
            zf.write(full, rel)

print(f"created: {out}")
