import Std

namespace EvidencePath

abbrev Files (α : Type) := List (String × α)

def find (q : List String) : List (List String × α) → Option α
  | [] => none
  | (p,v)::xs => if p=q then some v else find q xs

def layout (dir : List String) (xs : Files α) : List (List String × α) :=
  xs.map fun (name, v) => (dir ++ [name], v)

/-- Under a single source directory, moving all direct file entries preserves lookups.
    The value can include file mode as well as the blob. A content edit is explicit in f. -/
theorem relocate (oldDir newDir : List String) (xs : Files α) (name : String) (f : String → α → α) :
    find (newDir ++ [name]) (layout newDir (xs.map fun (n,v) => (n,f n v))) =
    (find (oldDir ++ [name]) (layout oldDir xs)).map (f name) := by
  induction xs with
  | nil => rfl
  | cons row xs ih =>
    obtain ⟨n,v⟩ := row
    by_cases h : n=name
    · subst n; simp [layout, find]
    · simpa [layout, find, h] using ih

theorem compare_target (root : List String) :
    (((root ++ ["results","pr3"]).dropLast.dropLast) ++ ["Compare.java"]) =
    ((root ++ ["results"]).dropLast ++ ["Compare.java"]) := by simp

end EvidencePath
