import zipfile,sys,hashlib
from pathlib import Path
from settings import MEDIA as root
with zipfile.ZipFile(sys.argv[1]) as z:
 n=0
 for s in root.rglob('*.srt'):
  v,=[p for p in s.parent.glob('*.mp4') if s.stem.startswith(p.stem)]
  name='assets/cc/'+hashlib.sha1(v.relative_to(root).as_posix().encode()).hexdigest()+'.srt'
  name=name[:-4]+s.stem[len(v.stem):]+".srt"
  assert name in z.namelist(), 'Legenda ausente'
  assert '-->' in z.read(name).decode('utf-8');n+=1
 print('SRT:',n)
