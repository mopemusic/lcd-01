#!/usr/bin/env python3
"""Generate update.json AFTER attaching the exact signed APK to public GitHub release vVERSION. No credentials needed."""
import argparse, hashlib, json, pathlib, re, subprocess
p=argparse.ArgumentParser();p.add_argument('repository',help='owner/repo');p.add_argument('apk',type=pathlib.Path);p.add_argument('--aapt2',required=True);p.add_argument('--out',type=pathlib.Path,default=pathlib.Path('update.json'));a=p.parse_args()
if not re.fullmatch(r'[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+',a.repository):raise SystemExit('Repository must be owner/repo')
meta=subprocess.check_output([a.aapt2,'dump','badging',str(a.apk)],text=True);m=re.search(r"package: name='br\.com\.pip\.lcdlauncher' versionCode='(\d+)' versionName='([0-9.]+)'",meta)
if not m:raise SystemExit('Not a valid LCD-01 package/version')
code,name=int(m[1]),m[2];filename=f'LCD-01-v{name}.apk';
if a.apk.name!=filename:raise SystemExit(f'Expected {filename}')
b=a.apk.read_bytes();manifest={'versionCode':code,'versionName':name,'size':len(b),'sha256':hashlib.sha256(b).hexdigest(),'apkUrl':f'https://github.com/{a.repository}/releases/download/v{name}/{filename}'}
a.out.write_text(json.dumps(manifest,indent=2)+'\n');notes=a.out.with_name('release-notes.txt');notes.write_text(f'LCD_VERSION_CODE={code}\nLCD_SHA256={manifest["sha256"]}\n');print(a.out);print(notes)
