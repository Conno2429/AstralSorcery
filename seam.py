import re, os, sys

ROOT = 'src/main/java'
PKGROOT = 'hellfirepvp/astralsorcery'

included = set()
with open('build.gradle') as f:
    for line in f:
        m = re.search(r"include '([^']+\.java)'", line)
        if m:
            included.add(m.group(1))

all_files = []
for dirpath, _, files in os.walk(os.path.join(ROOT, PKGROOT)):
    for fn in files:
        if fn.endswith('.java'):
            full = os.path.join(dirpath, fn)
            rel = os.path.relpath(full, ROOT).replace(os.sep, '/')
            all_files.append(rel)

included_classes = set()
for rel in all_files:
    if rel in included:
        included_classes.add(rel[:-5].replace('/', '.'))

candidates = []
for rel in all_files:
    if rel in included:
        continue
    path = os.path.join(ROOT, rel)
    with open(path, encoding='utf-8', errors='replace') as f:
        src = f.read()
    imports = re.findall(r'^import(?:\s+static)?\s+(hellfirepvp\.astralsorcery\.[\w.]+)', src, re.M)
    unresolved = []
    for imp in imports:
        parts = imp.split('.')
        resolved = False
        for cut in range(len(parts), 3, -1):
            if '.'.join(parts[:cut]) in included_classes:
                resolved = True
                break
        if not resolved:
            unresolved.append(imp)
    if not unresolved:
        candidates.append(rel)

print("Included: %d, total: %d, candidates: %d" % (len(included), len(all_files), len(candidates)))
for c in sorted(candidates):
    print(c)
