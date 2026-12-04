import Std

namespace RawSnappy

abbrev Bytes := Array UInt8

structure Token where
  ip : Nat
  op : Nat
  dataStart : Nat
  next : Nat
  kind : Nat
  n : Nat
  dist : Nat
  shortLiteral : Bool
deriving Inhabited

def little (a : Bytes) (i n : Nat) : Option Nat := do
  guard (i+n ≤ a.size)
  let mut acc := 0
  for j in [:n] do acc := acc + a[i+j]!.toNat * 256^j
  return acc

def header (a : Bytes) : Option (Nat × Nat) := do
  let mut size := 0
  for j in [:5] do
    let b ← a[j]?
    size := size + b.toNat % 128 * 128^j
    if b.toNat < 128 then return (j+1,size)
  none

def token (a : Bytes) (i op : Nat) : Option Token := do
  let b ← a[i]?
  let kind := b.toNat % 4
  let code := b.toNat / 4
  if kind = 0 then
    let extra := code-59
    let n ← if code < 60 then pure (code+1) else (·+1) <$> little a (i+1) extra
    let dataStart := i+1+extra
    guard (dataStart+n ≤ a.size)
    return ⟨i,op,dataStart,dataStart+n,kind,n,0,code<60⟩
  let bytes := if kind=3 then 4 else kind
  let lo ← little a (i+1) bytes
  let dist := if kind=1 then 256*(code/8)+lo else lo
  let n := if kind=1 then 4+code%8 else code+1
  guard (dist>0 && dist≤op)
  return ⟨i,op,i+1,i+1+bytes,kind,n,dist,false⟩

def parse (a : Bytes) (limit : Nat) : Option (Nat × List Token × Bytes) := do
  let (start,n) ← header a
  guard (n=limit)
  let mut ip := start
  let mut out : Bytes := #[]
  let mut tags := []
  for _ in [:a.size] do
    if ip=a.size then break
    let t ← token a ip out.size
    guard (out.size+t.n ≤ limit)
    for j in [:t.n] do
      let b ← if t.kind=0 then a[t.dataStart+j]? else out[out.size-t.dist]?
      out := out.push b
    tags := t::tags
    ip := t.next
  guard (ip=a.size && out.size=limit)
  return (start,tags.reverse,out)

def pair (a b : Token) : Bool :=
  a.shortLiteral && (a.n=1 || a.n=2) && (b.kind=1 || b.kind=2) && a.n+b.n=8

structure Sample where
  count : Nat := 0
  paired : Nat := 0
  previous : Option (Nat × Nat) := none
  run : Nat := 0
  best : Nat := 0

def sample (stop : Nat) (s : Sample) : List Token → Sample
  | [] => s
  | a::as =>
    if s.count≥128 || a.ip+8>stop then s else
    match as with
    | b::bs =>
      if pair a b then
        let key := some (a.n,b.kind)
        let run := if key=s.previous then s.run+1 else 1
        sample stop ⟨s.count+2,s.paired+2,key,run,max s.best run⟩ bs
      else sample stop {s with count:=s.count+1, previous:=none, run:=0} (b::bs)
    | [] => {s with count:=s.count+1, previous:=none, run:=0}

/-- Work on the decoded tag list. An eighth ordinary tag is returned to the caller. -/
def cursor (stop limit misses : Nat) : List Token → Nat × Nat
  | [] => (stop,limit)
  | a::as =>
    if a.ip+8>stop || a.op+8>limit then (a.ip,a.op) else
    match as with
    | b::bs =>
      if pair a b && 8≤b.dist && b.dist≤a.op then cursor stop limit 0 bs
      else if misses=7 then (a.ip,a.op) else cursor stop limit (misses+1) (b::bs)
    | [] => if misses=7 then (a.ip,a.op) else (stop,limit)

def nibble (c : Char) : Option Nat :=
  if '0'≤c && c≤'9' then some (c.toNat-48)
  else if 'a'≤c && c≤'f' then some (c.toNat-87) else none

def unhex (cs : Array Char) : Option Bytes := do
  guard (cs.size%2=0)
  let mut out := #[]
  for i in [:cs.size/2] do
    let hi ← nibble cs[2*i]!
    let lo ← nibble cs[2*i+1]!
    out := out.push (hi*16+lo).toUInt8
  return out

def hex (bytes : Bytes) : String := Id.run do
  let digits := "0123456789abcdef".toList.toArray
  let mut s := ""
  for b in bytes do s := (s.push digits[b.toNat/16]!).push digits[b.toNat%16]!
  return s

def answer (line : String) : Option String := do
  let [sizeField, data] := line.splitOn ":" | none
  let limit ← sizeField.toNat?
  let a ← unhex data.toList.toArray
  let some (start,tags,out) := parse a limit | return "reject"
  let s := sample a.size {} tags
  let choose := a.size-start≥192 && s.paired*100≥s.count*80 && s.best≥24
  let (ip,op) := cursor a.size limit 0 tags
  return s!"ok:{start}:{choose}:{ip}:{op}:{hex out}"

end RawSnappy

def main : IO Unit := do
  let input ← IO.getStdin
  let output ← IO.getStdout
  repeat
    let line ← input.getLine
    if line.isEmpty then break
    let some result := RawSnappy.answer line.trimAscii.toString
      | throw (IO.userError "invalid corpus record")
    output.putStrLn result
