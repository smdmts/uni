import Std

namespace SnappyPrefix

-- For a valid JVM slice, the small-page prefix check reads its first 8-byte word
-- and at most four extra literal-length bytes within that slice.
theorem first_read (start stop extra : Int)
    (hs : 0 ≤ start) (hsize : 192 ≤ stop - start) (he : stop ≤ 2147483647)
    (h0 : 0 ≤ extra) (h4 : extra ≤ 4) :
    start + 8 ≤ stop ∧
    0 ≤ start + 1 + extra ∧ start + 1 + extra ≤ 2147483647 ∧
    0 ≤ stop - (start + 1 + extra) - 8 := by
  omega

-- literalLength returns a Long. The guard precedes its conversion to Int.
-- Where it succeeds, both that conversion and the addition in the second load fit.
theorem next_read (data stop len : Int)
    (hd : 0 ≤ data) (he : stop ≤ 2147483647) (hl : 0 ≤ len)
    (guard : len ≤ stop - data - 8) :
    len ≤ 2147483647 ∧ 0 ≤ data + len ∧ data + len ≤ 2147483647 ∧
    data + len + 8 ≤ stop := by
  omega

-- A single decoded pair earns no credit. Starting at -8 therefore permits
-- fifteen checked misses before the sixteenth miss returns the cursor.
theorem initial_misses (count : Nat) :
    ((-8 : Int) + count < 8 ↔ count < 16) ∧
    ((-8 : Int) + count = 8 ↔ count = 16) := by
  omega

-- The first run earning credit restores the ordinary nonnegative miss count.
theorem after_credit (misses credit : Int) :
    0 ≤ max 0 (misses + 1 - credit) := by omega

end SnappyPrefix
