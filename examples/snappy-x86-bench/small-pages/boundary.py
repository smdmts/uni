"""Generate independent raw Snappy encodings across the 4 KiB dispatch boundary."""
from pathlib import Path
import random
import sys
sys.path.insert(0, str(Path(__file__).resolve().parents[1]/'verification'))
from cases import Page, emit

r = random.Random(20261206)
for size in (4095,4096,4097):
    for index in range(256):
        page = Page()
        page.literal(r.randbytes(r.randint(32,128)))
        if index%2:
            for _ in range(72):
                page.pair(r, 2, 2, 32)
        while size-page.size >= 64:
            if r.randrange(5):
                kind=r.randrange(1,4)
                length=r.randint(4,11) if kind==1 else r.randint(1,64)
                distance=min(page.size, r.choice((1,7,8,9,16,255,1024,2047)))
                page.copy(kind,length,distance)
            else:
                page.literal(r.randbytes(r.randint(1,64)))
        if page.size<size:
            page.literal(r.randbytes(size-page.size))
        wire=page.wire()
        emit(size,wire)
        emit(size,wire[:-1])
        emit(size,wire+b'\x02\x00\x00')
