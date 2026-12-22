"""Build a local Android TV APK on Windows. See NOTES.md."""
from pathlib import Path as P
import os, subprocess as sp, sys, tempfile, zipfile
from settings import HERE, PRIVATE, SERVER, MEDIA

os.chdir(HERE)
PRIVATE.mkdir(exist_ok=True)
sdk = P(os.environ['ANDROID_HOME'])
b = sdk / 'build-tools' / '35.0.0'
j = P(os.environ['JAVA_HOME']) / 'bin'
jar = P(os.environ.get('ANDROID_JAR', sdk / 'platforms' / 'android-35' / 'android.jar'))
keystore = PRIVATE / 'dev.p12'
if not keystore.is_file():
    raise SystemExit('Create private/dev.p12 first (NOTES.md)')

def run(*args):
    sp.run(list(map(str, args)), check=True)

run(sys.executable, 'library.py')
output = PRIVATE / 'Cinema-dlna.apk'
with tempfile.TemporaryDirectory(dir=PRIVATE) as tmp:
 t=P(tmp);c=t/'classes';c.mkdir(); a=t/'app.apk';dex=t/'classes.dex'
 source = 'Dlna.java'
 (t/source).write_text(P(source).read_text(encoding='utf8').replace('192.0.2.10',SERVER),encoding='utf8')
 run(j/'javac.exe','-J-Xmx256m','-encoding','UTF-8','-source','8','-target','8','-bootclasspath',str(jar)+os.pathsep+str(b/'core-lambda-stubs.jar'),'-d',c,'MainActivity.java','PlayerControls.java','VideoSizing.java','SeekAccumulator.java','CinemaTheme.java',t/source,PRIVATE/'Library.java')
 run(j/'java.exe','-Xmx384m','-cp',b/'lib/d8.jar','com.android.tools.r8.D8','--min-api','26','--lib',jar,'--output',t,*c.rglob('*.class'))
 run(b/'aapt2.exe','compile','--dir','res','-o',t/'res.zip')
 run(b/'aapt2.exe','link','-I',jar,'--manifest','AndroidManifest.xml','-o',a,t/'res.zip')
 with zipfile.ZipFile(a,'a') as z:
  z.write(dex,'classes.dex')
  import hashlib
  media=MEDIA
  for s in media.rglob('*.srt'):
   if not s.resolve().is_relative_to(media.resolve()) or s.stat().st_size>2097152:continue
   matches=[v for v in s.parent.glob('*.mp4') if s.stem.startswith(v.stem)]
   if len(matches)!=1:continue
   name='assets/cc/'+hashlib.sha1(matches[0].relative_to(media).as_posix().encode()).hexdigest()+s.stem[len(matches[0].stem):]+'.srt'
   if name in z.namelist():continue
   try:text=s.read_text(encoding='utf-8-sig')
   except UnicodeDecodeError:text=s.read_text(encoding='cp1252')
   z.writestr(name,text.encode('utf8'),compress_type=zipfile.ZIP_DEFLATED)
 run(b/'zipalign.exe','-f','4',a,t/'aligned.apk')
 signer = b/'lib/apksigner.jar'
 args = ['--ks-pass','env:HOMEPLAY_STORE_PASS'] if os.environ.get('HOMEPLAY_STORE_PASS') else []
 run(j/'java.exe','-Xmx192m','-jar',signer,'sign','--ks',keystore,*args,'--out',output,t/'aligned.apk')
 run(j/'java.exe','-Xmx192m','-jar',signer,'verify',output)
 print('APK OK:',output.name)
