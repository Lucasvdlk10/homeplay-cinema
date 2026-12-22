from pathlib import Path
import json,hashlib
from settings import MEDIA as root, PRIVATE
PRIVATE.mkdir(exist_ok=True)
rows=[];seen=set()
for p in sorted(root.rglob('*.mp4')):
 if not p.is_file() or not p.resolve().is_relative_to(root):continue
 st=p.stat()
 if st.st_size in seen:raise ValueError('MP4 sizes must be unique')
 seen.add(st.st_size)
 item=hashlib.sha1(p.relative_to(root).as_posix().encode()).hexdigest()
 rows.append('files.put("%d",new String[]{"%s",%s,"%d"});'%(st.st_size,item,json.dumps(p.stem,ensure_ascii=False),st.st_mtime*1000))
(PRIVATE/'Library.java').write_text('package org.example.homeplay.cinema.dlna;import java.util.*;final class Library{static final Map<String,String[]> files=new HashMap<>();static {\n'+'\n'.join(rows)+'\n}}',encoding='utf8');print('Metadados:',len(rows))