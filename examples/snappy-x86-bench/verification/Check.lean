import Lean
import SnappyWord
import EvidencePath

open Lean Elab Command

run_cmd do
  let env ← getEnv
  let allowed := [``propext, ``Classical.choice, ``Quot.sound]
  for mod in [`SnappyWord, `EvidencePath] do
    let mut proofs := 0
    for (name, info) in env.constants.map₁.toList do
      let some idx := env.getModuleIdxFor? name | continue
      unless env.header.moduleNames[idx.toNat]? == some mod do continue
      if info matches .axiomInfo _ then throwError "axiom declaration {name}"
      let extra := (← liftCoreM (collectAxioms name)).filter (!allowed.contains ·)
      unless extra.isEmpty do throwError "{name} depends on {extra.toList}"
      if info matches .thmInfo _ then proofs := proofs+1
    if proofs == 0 then throwError "no theorems in {mod}"
    logInfo m!"{mod}: {proofs} theorem declarations; all dependencies passed the standard axiom gate"
