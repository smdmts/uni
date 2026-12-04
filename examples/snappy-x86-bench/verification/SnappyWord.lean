import Std

namespace SnappyWord

abbrev W := BitVec 64

def lit (two : Bool) : Nat := if two then 2 else 1
def byteAt (w : W) (i : Nat) : W := (w >>> (8*i)) &&& 255

def mask (l o : Bool) : W :=
  255 ||| ((if o then 255 else 31) <<< (8 * (1 + lit l)))
def signature (l o : Bool) : W :=
  BitVec.ofNat 64 ((lit l - 1) * 4) |||
    (BitVec.ofNat 64 (if o then (8-lit l-1)*4+2 else (8-lit l-4)*4+1) <<< (8*(1+lit l)))

def refTags (l o : Bool) (w : W) : Prop :=
  let t := byteAt w 0
  let c := byteAt w (1+lit l)
  (t &&& 3) = 0 ∧ ((t >>> 2) + 1) = BitVec.ofNat 64 (lit l) ∧
    (c &&& 3) = (if o then 2 else 1) ∧
    (if o then (c >>> 2)+1 else ((c >>> 2) &&& 7)+4) = BitVec.ofNat 64 (8-lit l)

theorem shiftedMask (x k n : Nat) :
    x &&& ((2^n-1) <<< k) = ((x >>> k) % 2^n) <<< k := by
  apply Nat.eq_of_testBit_eq; intro i
  by_cases h : k ≤ i
  · simp [Nat.testBit_shiftLeft, h, show k+(i-k)=i by omega, Bool.and_comm]
  · simp [Nat.testBit_shiftLeft, h]

theorem masked (x k n : Nat) (fit : 256 ≤ 2^k) :
    x &&& (255 ||| ((2^n-1) <<< k)) = (((x / 2^k) % 2^n) <<< k) + x%256 := by
  rw [Nat.and_or_distrib_left, shiftedMask, Nat.shiftRight_eq_div_pow]
  rw [show x &&& 255 = x%256 from Nat.and_two_pow_sub_one_eq_mod x 8, Nat.or_comm]
  exact (Nat.shiftLeft_add_eq_or_of_lt (by have := Nat.mod_lt x (by decide : 0<256); omega) _).symm


theorem byteMask (x : Nat) : x &&& 255 = x%256 := Nat.and_two_pow_sub_one_eq_mod x 8
theorem lowTwo (x : Nat) : x &&& 3 = x%4 := Nat.and_two_pow_sub_one_eq_mod x 2
theorem lowThree (x : Nat) : x &&& 7 = x%8 := Nat.and_two_pow_sub_one_eq_mod x 3

theorem tag_test (l o : Bool) (w : W) :
    (w &&& mask l o = signature l o) ↔ refTags l o w := by
  cases l <;> cases o <;> simp [mask, signature, refTags, lit, byteAt, BitVec.toNat_eq, Nat.shiftRight_eq_div_pow]
  all_goals first
    | rw [show BitVec.toNat w &&& 2031871 = _ from masked w.toNat 16 5 (by decide)]
    | rw [show BitVec.toNat w &&& 16711935 = _ from masked w.toNat 16 8 (by decide)]
    | rw [show BitVec.toNat w &&& 520093951 = _ from masked w.toNat 24 5 (by decide)]
    | rw [show BitVec.toNat w &&& 4278190335 = _ from masked w.toNat 24 8 (by decide)]
  all_goals simp +decide only [byteMask, lowTwo, lowThree, Nat.shiftLeft_eq, Nat.reducePow]
  all_goals omega
def distance (l o : Bool) (w : W) : W :=
  let t := w >>> (8*(1+lit l))
  if o then (t >>> 8) &&& 65535 else ((t &&& 224) <<< 3) ||| ((t >>> 8) &&& 255)

def refDistance (l o : Bool) (w : W) : W :=
  let i := 1+lit l
  if o then byteAt w (i+1) + 256 * byteAt w (i+2)
  else 256 * (byteAt w i >>> 5) + byteAt w (i+1)

theorem lowSixteen (x : Nat) : x &&& 65535 = x%65536 := Nat.and_two_pow_sub_one_eq_mod x 16

theorem offsetHigh (x b : Nat) :
    ((x &&& 224)*8 % 18446744073709551616 ||| (b%256)) = 256*(x%256/32) + b%256 := by
  have bits : x &&& 224 = x/32%8 * 32 := by
    simpa [Nat.shiftRight_eq_div_pow, Nat.shiftLeft_eq] using shiftedMask x 5 3
  have h : (x/32%8 * 32 * 8) % 18446744073709551616 = 256*(x%256/32) := by omega
  rw [bits,h]
  exact (Nat.two_pow_add_eq_or_of_lt (i:=8) (Nat.mod_lt b (by decide)) _).symm

theorem offset_test (l o : Bool) (w : W) : distance l o w = refDistance l o w := by
  cases l <;> cases o <;> simp [distance, refDistance, lit, byteAt, BitVec.toNat_eq, Nat.shiftRight_eq_div_pow, Nat.shiftLeft_eq, byteMask]
  all_goals first | rw [offsetHigh] | rw [lowSixteen]
  all_goals omega
def patch (l : Bool) (h w : W) : W :=
  let m : W := (1 <<< (8 * lit l)) - 1
  (h &&& (~~~m)) ||| ((w >>> 8) &&& m)

theorem patch_bytes (l : Bool) (h w : W) (i : Fin 8) :
    byteAt (patch l h w) i = (if i.val < lit l then byteAt w (1+i) else byteAt h i) := by
  match i with
  | ⟨0,_⟩ | ⟨1,_⟩ | ⟨2,_⟩ | ⟨3,_⟩ | ⟨4,_⟩ | ⟨5,_⟩ | ⟨6,_⟩ | ⟨7,_⟩ =>
    cases l <;> simp [patch, byteAt, lit, BitVec.ushiftRight_and_distrib,
      BitVec.ushiftRight_or_distrib, BitVec.and_or_distrib_right, BitVec.and_assoc]

theorem xorMasked (a s m : BitVec 64) :
    (a ^^^ s) &&& m = (a &&& m) ^^^ (s &&& m) := by
  apply BitVec.eq_of_getLsbD_eq_iff.mpr; intro i _
  simp only [BitVec.getLsbD_and, BitVec.getLsbD_xor]
  cases m.getLsbD i <;> simp

theorem four_signatures (a b c d m s : W) (canonical : s &&& m = s) :
    ((((a ^^^ s) ||| (b ^^^ s) ||| (c ^^^ s) ||| (d ^^^ s)) &&& m) = 0) ↔
    a &&& m = s ∧ b &&& m = s ∧ c &&& m = s ∧ d &&& m = s := by
  simp [BitVec.and_or_distrib_right, BitVec.or_eq_zero_iff, xorMasked, canonical,
    BitVec.xor_eq_zero_iff, and_assoc]

theorem signature_canonical (l o : Bool) : signature l o &&& mask l o = signature l o := by
  cases l <;> cases o <;> decide

theorem signed_guard (a b c d u v w x : BitVec 32) :
    (a ||| b ||| c ||| d ||| u ||| v ||| w ||| x).msb = false ↔
    a.msb = false ∧ b.msb = false ∧ c.msb = false ∧ d.msb = false ∧
    u.msb = false ∧ v.msb = false ∧ w.msb = false ∧ x.msb = false := by simp [and_assoc]

theorem lane_arithmetic (op k dist : Int)
    (p : 0 ≤ op ∧ op ≤ 2147483647 - 32)
    (lane : 0 ≤ k ∧ k ≤ 3) (distanceOK : 0 ≤ dist ∧ dist ≤ 65535) :
    let h := op + 8*k - dist
    let slack := op - 8 - h
    (-2147483648 ≤ h ∧ h ≤ 2147483647) ∧ (-2147483648 ≤ slack ∧ slack ≤ 2147483647) ∧
    ((0 ≤ h ∧ 0 ≤ slack) ↔ (0 ≤ h ∧ h + 8 ≤ op)) := by dsimp; omega

theorem batch_extent (ip stop op limit stride k : Int)
    (hs : 4 ≤ stride ∧ stride ≤ 6) (hk : 0 ≤ k ∧ k ≤ 3)
    (hi : 0 ≤ ip ∧ ip ≤ stop - 8 - 3*stride) (ho : 0 ≤ op ∧ op ≤ limit - 32) :
    ip + k*stride + 8 ≤ stop ∧ ip + 4*stride ≤ stop ∧
    op + k*8 + 8 ≤ limit ∧ op+32 ≤ limit := by
  have h : k=0 ∨ k=1 ∨ k=2 ∨ k=3 := by omega
  rcases h with h|h|h|h <;> subst k <;> omega

theorem scalar_extent (ip stop op limit stride : Int) (hk : 4 ≤ stride ∧ stride ≤ 6)
    (hi : 0 ≤ ip ∧ ip ≤ stop-8) (ho : 0 ≤ op ∧ op ≤ limit-8) :
    ip+8 ≤ stop ∧ ip < ip+stride ∧ ip+stride ≤ stop ∧ op+8 ≤ limit := by omega

theorem sample_literal_extent (ip stop extra n : Int) (h : 0 ≤ ip ∧ ip ≤ stop-8)
    (e : 0 ≤ extra ∧ extra ≤ 4) (size : 1 ≤ n ∧ n ≤ stop-ip-1-extra)
    (fitsInt : stop ≤ 2147483647) :
    ip < ip+1+extra+n ∧ ip+1+extra+n ≤ stop ∧ 1+extra+n ≤ 2147483647 := by omega

theorem packed_cursor (ip op : Nat) (input : ip < 2^31) (output : op < 2^31) :
    let packed := ((ip <<< 32) ||| op) % 2^64
    packed / 2^32 = ip ∧ packed % 2^32 = op := by
  dsimp only
  rw [← Nat.shiftLeft_add_eq_or_of_lt (by omega : op < 2^32) ip, Nat.shiftLeft_eq]
  omega

abbrev Mem := Nat → UInt8

structure Pair where
  pos : Nat
  len : Nat
  dist : Nat
  literal : Nat → UInt8

def put (s : Mem) (p : Nat) (b : UInt8) : Mem := fun q => if q=p then b else s q

/-- Each reference byte sees all preceding writes, including overlapping copies. -/
def scalar (c : Pair) (s : Mem) : Nat → Mem
  | 0 => s
  | j+1 =>
    let prior := scalar c s j
    put prior (c.pos+j) (if j<c.len then c.literal j else prior (c.pos+j-c.dist))

theorem before (c : Pair) (s : Mem) (n q : Nat) (hq : q < c.pos) : scalar c s n q = s q := by
  induction n with
  | zero => rfl
  | succ j ih => simp [scalar, put, show q ≠ c.pos+j by omega, ih]

def word (snap : Mem) (c : Pair) (j : Nat) : UInt8 :=
  if j<c.len then c.literal j else snap ((c.pos-c.dist)+j)

def storeWord (snap s : Mem) (c : Pair) : Mem := fun q =>
  if c.pos ≤ q ∧ q < c.pos+8 then word snap c (q-c.pos) else s q

theorem scalar_prefix (c : Pair) (s : Mem) (n : Nat) (hn : n ≤ 8)
    (hd : 8 ≤ c.dist ∧ c.dist ≤ c.pos) (q : Nat) :
    scalar c s n q =
    (if c.pos ≤ q ∧ q < c.pos+n then word s c (q-c.pos) else s q) := by
  induction n with
  | zero => rw [ite_eq_right (show ¬(c.pos ≤ q ∧ q < c.pos+0) by omega)]; rfl
  | succ j ih =>
    by_cases atEnd : q = c.pos+j
    · subst q
      have past : c.pos+j-c.dist < c.pos := by omega
      have align : c.pos+j-c.dist = c.pos-c.dist+j := by omega
      have readOld := before c s j _ past
      rw [align] at readOld
      simp [scalar, put, word, align, readOld]
    · have keep : (c.pos ≤ q ∧ q < c.pos+(j+1)) ↔ (c.pos ≤ q ∧ q < c.pos+j) := by omega
      simp only [scalar, put, ite_eq_right atEnd, keep]
      exact ih (by omega)

theorem one_word (c : Pair) (s : Mem) (hd : 8 ≤ c.dist ∧ c.dist ≤ c.pos) :
    scalar c s 8 = storeWord s s c := by
  funext q; exact scalar_prefix c s 8 (by decide) hd q

def sequential (s : Mem) : List Pair → Mem
  | [] => s
  | c::cs => sequential (scalar c s 8) cs

def batched (snap s : Mem) : List Pair → Mem
  | [] => s
  | c::cs => batched snap (storeWord snap s c) cs

/-- The common historical snapshot is valid for every lane, including four pending stores. -/
theorem snapshot_sound (start : Nat) (cs : List Pair) (snap s : Mem)
    (unchanged : ∀ q < start, s q = snap q)
    (safe : ∀ c ∈ cs, start ≤ c.pos ∧ c.dist ≤ c.pos ∧ c.pos-c.dist+8 ≤ start) :
    sequential s cs = batched snap s cs := by
  induction cs generalizing s with
  | nil => rfl
  | cons c cs ih =>
    obtain ⟨hp, hd, he⟩ := safe c (.head _)
    have steps : scalar c s 8 = storeWord snap s c := by
      rw [one_word c s (by omega)]
      funext q
      by_cases inside : c.pos ≤ q ∧ q < c.pos+8
      · simp only [storeWord, ite_eq_left inside, word]
        rw [unchanged _ (by omega)]
      · simp [storeWord, inside]
    simp only [sequential, batched, steps]
    apply ih
    · intro q hq; simp [storeWord, show ¬(c.pos ≤ q ∧ q<c.pos+8) by omega, unchanged q hq]
    · intro a ha; exact safe a (.tail _ ha)

inductive Attempt | hit | miss deriving DecidableEq, Repr

/-- The eighth miss belongs to the general decoder. A hit may represent several whole pairs. -/
def splitBy {α : Type} (kind : α → Attempt) (misses : Nat) : List α → List α × List α
  | [] => ([], [])
  | e::es =>
    if kind e = .miss ∧ misses+1=8 then ([],e::es)
    else
      let (used,rest) := splitBy kind (if kind e = .hit then 0 else misses+1) es
      (e::used,rest)

abbrev splitRun := splitBy (id : Attempt → Attempt)

theorem split_exact {α : Type} (kind : α → Attempt) (n : Nat) (es : List α) :
    (splitBy kind n es).1 ++ (splitBy kind n es).2 = es := by
  induction es generalizing n with
  | nil => rfl
  | cons e es ih =>
    simp only [splitBy]
    split
    · rfl
    · simp [ih]

/-- The state can include both cursors, output bytes or a sticky error. A hit's payload
    can describe all the pairs it consumed. -/
theorem resume_exact {α β : Type} (kind : α → Attempt) (step : β → α → β)
    (s : β) (n : Nat) (es : List α) :
    (splitBy kind n es).2.foldl step ((splitBy kind n es).1.foldl step s) = es.foldl step s := by
  rw [← List.foldl_append, split_exact]

theorem eighth_unconsumed (es : List Attempt) : splitRun 7 (.miss::es) = ([],.miss::es) := rfl

def period : List Attempt := List.replicate 7 .miss ++ [.hit]

theorem intermittent (es : List Attempt) :
    splitRun 0 (period ++ es) = (period ++ (splitRun 0 es).1, (splitRun 0 es).2) := by
  rfl

theorem no_period_bound (n : Nat) :
    (splitRun 0 ((List.replicate n period).flatten)).2 = [] := by
  induction n with
  | zero => rfl
  | succ n ih => simpa [List.replicate_succ, List.flatten_cons, intermittent] using ih

end SnappyWord
