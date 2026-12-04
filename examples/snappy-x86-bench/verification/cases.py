"""Write repeatable raw Snappy cases as expected size and compressed hex."""
import argparse
import random


def varint(n):
    head = []
    while n >= 128:
        head.append((n & 127) | 128)
        n >>= 7
    return bytes([*head, n])


class Page:
    def __init__(self):
        self.body = bytearray()
        self.size = 0

    def literal(self, data, width=0):
        count = len(data) - 1
        if width or count >= 60:
            width = max(width, (count.bit_length() + 7) // 8)
            self.body.append((59 + width) << 2)
            self.body.extend(count.to_bytes(width, "little"))
        else:
            self.body.append(count << 2)
        self.body.extend(data)
        self.size += len(data)

    def copy(self, kind, n, dist):
        if kind == 1:
            self.body.extend([1 | ((n - 4) << 2) | ((dist >> 8) << 5), dist & 255])
        else:
            self.body.append(((n - 1) << 2) | kind)
            self.body.extend(dist.to_bytes(2 if kind == 2 else 4, "little"))
        self.size += n

    def pair(self, r, literal, kind, distance):
        self.literal(r.randbytes(literal))
        self.copy(kind, 8 - literal, distance)

    def wire(self):
        return varint(self.size) + self.body


def generated(r, i):
    p = Page()
    p.literal(r.randbytes(r.choice([1, 8, 31, 59, 60, 61, 128, 256])))
    lit, kind = r.choice([1, 2]), r.choice([1, 2])
    for _ in range(r.choice([0, 22, 23, 24, 25, 60, 63, 64, 65, 80])):
        p.pair(r, lit, kind, min(p.size, 32))
    for _ in range(r.randrange(2, 12)):
        for _ in range(r.choice([0, 1, 6, 7, 8, 9])):
            k = r.choice([1, 2, 3])
            n = r.randint(4, 11) if k == 1 else r.randint(1, 64)
            dist = min(p.size, r.choice([1, 7, 8, 9, 15, 16, 23, 24, 31, 32, 255, 256, 2047]))
            p.copy(k, n, dist)
        for _ in range(r.randrange(1, 8)):
            p.pair(r, r.choice([1, 2]), r.choice([1, 2]), r.randint(1, min(p.size, 2047)))
        if r.randrange(4) == 0:
            p.literal(r.randbytes(r.choice([1, 2, 3, 59, 60, 61, 128])), r.randint(1, 4))
    if i % 5 == 0:
        p.literal(r.randbytes(1 + i % 33))
    return p


def emit(size, wire):
    print(f"{size}:{wire.hex()}")


def corpus(seed, count):
    r = random.Random(seed)
    emit(0, b"\x00")
    for body_len in [191, 192, 193]:
        for pairs in [23, 24, 25]:
            p = Page()
            p.literal(r.randbytes(body_len - (pairs * 4) - 2))
            for _ in range(pairs):
                p.pair(r, 1, 1, 8)
            assert len(p.body) == body_len
            emit(p.size, p.wire())
    for i in range(count):
        p = generated(r, i)
        wire = p.wire()
        emit(p.size, wire)
        # Redundant high groups encode the same size and move the first tag.
        prefix = bytearray(varint(p.size))
        prefix[-1] |= 128
        emit(p.size, prefix + b"\x00" + p.body)
        mode = i % 5
        if mode == 0:
            emit(p.size, wire[:r.randrange(len(wire))])
        elif mode == 1:
            pos = r.randrange(len(wire))
            emit(p.size, wire[:pos] + bytes([wire[pos] ^ (1 << r.randrange(8))]) + wire[pos+1:])
        elif mode == 2:
            emit(p.size + 1, wire)
        elif mode == 3:
            emit(p.size, wire + b"\x00")
        else:
            emit(p.size, wire[r.randrange(min(8, len(wire))):])


if __name__ == "__main__":
    args = argparse.ArgumentParser()
    args.add_argument("--seed", type=int, default=0x20261205)
    args.add_argument("--count", type=int, default=4096)
    settings = args.parse_args()
    corpus(settings.seed, settings.count)
