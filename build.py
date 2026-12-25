# -*- coding: utf-8 -*-
"""Build fuck fps (blockcull) without ForgeGradle.

Usage: python build.py
Output: D:\\minecraft\\fuck-fps\\build\\fuck fps-1.0.1.jar
"""
import glob
import os
import subprocess
import sys

ROOT = r'D:\minecraft\fuck-fps'
LIB = r'D:\MEAO\.minecraft\libraries'
SRG = os.path.join(
    LIB, r'net\minecraft\client\1.20.1-20230612.114412\client-1.20.1-20230612.114412-srg.jar')
FORGE = os.path.join(
    LIB, r'net\minecraftforge\forge\1.20.1-47.4.28\forge-1.20.1-47.4.28-universal.jar')
TACZ = r'D:\MEAO\.minecraft\versions\鱼潮暗涌\mods\tacz-forge-1.20.1-1.2.0-hotfix.jar'
JAVAC = r'D:\Java\jdk-21\jdk-21.0.6+7\bin\javac.exe'
JAR = r'D:\Java\jdk-21\jdk-21.0.6+7\bin\jar.exe'

OUT_CLASSES = os.path.join(ROOT, 'build', 'classes')
OUT_JAR = os.path.join(ROOT, 'build', 'fuck fps-1.0.12.jar')

SRC = [os.path.join(dp, f) for dp, _dn, fn in os.walk(os.path.join(ROOT, 'src', 'main', 'java'))
       for f in fn if f.endswith('.java')]
RES = os.path.join(ROOT, 'src', 'main', 'resources')

jars = [SRG, FORGE, TACZ] + glob.glob(os.path.join(LIB, '**', '*.jar'), recursive=True)
seen = set()
cp = []
for j in jars:
    if j in seen or not os.path.isfile(j):
        continue
    seen.add(j)
    cp.append(j)
print('classpath jars', len(cp))

os.makedirs(OUT_CLASSES, exist_ok=True)
args_file = os.path.join(ROOT, 'build', 'javac.args')


def fwd(p: str) -> str:
    return p.replace('\\', '/')


with open(args_file, 'w', encoding='utf-8') as f:
    f.write('-cp "{}"\n'.format(';'.join(fwd(c) for c in cp)))
    f.write('-d "{}"\n'.format(fwd(OUT_CLASSES)))
    for s in SRC:
        f.write('"{}"\n'.format(fwd(s)))

cmd = [JAVAC, '--release', '17', '-encoding', 'UTF-8', '-nowarn', '-proc:none', '@' + args_file]
print('javac', len(SRC), 'files')
r = subprocess.run(cmd, capture_output=True, text=True)
if r.stdout:
    print(r.stdout[-4000:])
if r.stderr:
    print(r.stderr[-4000:])
if r.returncode != 0:
    sys.exit(r.returncode)

for dp, _dn, fn in os.walk(RES):
    for f in fn:
        src = os.path.join(dp, f)
        rel = os.path.relpath(src, RES)
        dst = os.path.join(OUT_CLASSES, rel)
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        with open(src, 'rb') as a, open(dst, 'wb') as b:
            b.write(a.read())

if os.path.exists(OUT_JAR):
    os.remove(OUT_JAR)
manifest = os.path.join(RES, 'META-INF', 'MANIFEST.MF')
dup = os.path.join(OUT_CLASSES, 'META-INF', 'MANIFEST.MF')
if os.path.exists(dup):
    os.remove(dup)
r = subprocess.run([JAR, '--create', '--file', OUT_JAR, '--manifest', manifest, '-C', OUT_CLASSES, '.'],
                   capture_output=True, text=True)
print(r.stdout[-2000:], r.stderr[-2000:])
if r.returncode != 0:
    sys.exit(r.returncode)
print('built', OUT_JAR, os.path.getsize(OUT_JAR), 'bytes')
