import os, re
root = 'src/main/java'
inc = set(re.findall(r"include '(hellfirepvp/[^']*\.java)'", open('build.gradle').read()))
allj = []
for dp, _, fns in os.walk(os.path.join(root, 'hellfirepvp')):
    for fn in fns:
        if fn.endswith('.java'):
            allj.append(os.path.relpath(os.path.join(dp, fn), root).replace(os.sep, '/'))
allset = set(allj)
notinc = [f for f in allj if f not in inc]
imp_re = re.compile(r'import\s+(hellfirepvp\.astralsorcery\.[A-Za-z0-9_.]*)\s*;')
simpleinc = {p.rsplit('/',1)[1][:-5] for p in inc}  # simple names included
# map simple name -> set of pkg paths for all files (to detect same-pkg unmet)
RISKY = ['BlocksAS','ItemsAS','FluidsAS','EntityTypesAS','TileEntityTypesAS','SoundsAS',
         'ContainerTypesAS','EffectsAS','common.tile.','common.block.tile.','CommonProxy',
         'getProxy','common.integration.','DamageSource','net.minecraft.block.material','ItemGroup','ToolType',
         'mezz.jei','IDataProvider','LootTableProvider','JsonReloadListener']
results=[]
for f in notinc:
    txt = open(os.path.join(root,f),encoding='utf-8',errors='ignore').read()
    unmet=[m.replace('.','/')+'.java' for m in imp_re.findall(txt)
           if m.replace('.','/')+'.java' in allset and m.replace('.','/')+'.java' not in inc]
    if unmet: continue
    risk=[r for r in RISKY if r in txt]
    if risk: continue
    pkg=f.rsplit('/',1)[0]
    # same-package siblings referenced by extends/implements or static import
    m=re.search(r'\b(?:class|interface|enum)\s+\w+(?:<[^>]*>)?\s+(?:extends|implements)\s+([^\{]+)',txt)
    ext=m.group(1).strip().replace('\n',' ') if m else ''
    # same-package unmet: any sibling file not included whose simple name appears as a word
    sib_unmet=[]
    for p in allj:
        if p.rsplit('/',1)[0]==pkg and p not in inc and p!=f:
            nm=p.rsplit('/',1)[1][:-5]
            if re.search(r'\b'+re.escape(nm)+r'\b',txt):
                sib_unmet.append(nm)
    stat=re.findall(r'import\s+static\s+(hellfirepvp\.astralsorcery\.[\w.]+)',txt)
    stat_unmet=[s for s in stat if any((s.replace('.','/').rsplit('/',k)[0]+'.java') in allset and (s.replace('.','/').rsplit('/',k)[0]+'.java') not in inc for k in (1,2))]
    results.append((f,ext,sib_unmet,stat_unmet))
print("candidates after RISKY/import filter:",len(results))
print("=== TRULY CLEAN (no same-pkg unmet, no static unmet) ===")
for f,ext,sib,st in results:
    if not sib and not st:
        print(f"  {f}   [ext: {ext[:60]}]")
print("=== HAS same-pkg/static unmet (blocked) ===")
for f,ext,sib,st in results:
    if sib or st:
        print(f"  {f}  sibUnmet={sib} statUnmet={[s.split('.')[-2] for s in st]}")
