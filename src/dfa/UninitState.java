package dfa;

import ir.IrCommand;
import ir.VarId;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class UninitState {
  private final Set<VarId> uninit;

  private UninitState(Set<VarId> uninit) {
    this.uninit = uninit;
  }

  public static UninitState allUninit(Set<VarId> universe) {
    return new UninitState(new HashSet<VarId>(universe));
  }

  public static UninitState empty() {
    return new UninitState(new HashSet<VarId>());
  }

  public UninitState union(UninitState other) {
    Set<VarId> next = new HashSet<VarId>(uninit);
    next.addAll(other.uninit);
    return new UninitState(next);
  }

  public boolean mayBeUninit(VarId v) {
    return uninit.contains(v);
  }

  public UninitState apply(IrCommand c) {
    Set<VarId> next = new HashSet<VarId>(uninit);
    Set<VarId> uses = safe(c.uses());
    Set<VarId> defs = safe(c.defs());

    // IrUninit(x): no uses, one source def. Re-taints loop locals.
    if (uses.isEmpty() && defs.size() == 1) {
      VarId d = defs.iterator().next();
      if (!d.isTemp()) {
        next.add(d);
        return new UninitState(next);
      }
    }

    // IrConstInt / IrLoad / IrStore / IrBinop: one def.
    if (defs.size() == 1) {
      VarId d = defs.iterator().next();
      boolean rhsUninit = false;
      for (VarId u : uses) {
        if (next.contains(u)) {
          rhsUninit = true;
          break;
        }
      }
      if (rhsUninit) next.add(d);
      else next.remove(d);
    }

    // PrintInt, labels, jumps: unchanged.
    return new UninitState(next);
  }

  public boolean equalsState(UninitState other) {
    return other != null && uninit.equals(other.uninit);
  }

  private static Set<VarId> safe(Set<VarId> s) {
    return s == null ? Collections.<VarId>emptySet() : s;
  }
}
