from pathlib import Path
import subprocess as sp
import tempfile

with tempfile.TemporaryDirectory() as tmp:
    sources = [p for p in Path('.').glob('*.java') if p.name != 'MainActivity.java']
    # Ensure the parser test always uses an empty index, never the local catalog.
    stub = Path(tmp) / 'Library.java'
    stub.write_text('package org.example.homeplay.cinema.dlna; import java.util.*; '
                    'final class Library {static final Map<String,String[]> files=new HashMap<>();}', encoding='utf8')
    sources.append(stub)
    sp.run(['javac', '-J-Xmx192m', '-encoding', 'UTF-8', '-d', tmp, *sources], check=True)
    for test in sorted(Path('.').glob('*Test.java')):
        sp.run(['java', '-Xmx96m', '-ea', '-cp', tmp, 'org.example.homeplay.cinema.dlna.' + test.stem], check=True)
