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

# map: package -> {classname -> rel}
pkg_classes = {}
for rel in all_files:
    pkg = os.path.dirname(rel)
    cls = os.path.basename(rel)[:-5]
    pkg_classes.setdefault(pkg, {})[cls] = rel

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
            unresolved.append(imp.split('.')[-1])
    # same-package sibling check: any sibling class name token used in body but not included
    pkg = os.path.dirname(rel)
    body = re.sub(r'^\s*(import|package)\b.*$', '', src, flags=re.M)
    sibling_block = []
    for cls, sib_rel in pkg_classes.get(pkg, {}).items():
        if sib_rel == rel or sib_rel in included:
            continue
        if re.search(r'\b' + re.escape(cls) + r'\b', body):
            sibling_block.append(cls)
    if not unresolved and not sibling_block:
        candidates.append(rel)

print("Included: %d, total: %d, clean candidates (no import+sibling blockers): %d" % (len(included), len(all_files), len(candidates)))
for c in sorted(candidates):
    print(c)
