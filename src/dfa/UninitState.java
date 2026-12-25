package dfa;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class UninitState {
  private final Set<VarRef> uninit;

  private UninitState(Set<VarRef> uninit) {
    this.uninit = uninit;
  }

  public static UninitState allUninit(Set<VarRef> universe) {
    return new UninitState(new HashSet<VarRef>(universe));
  }

  public static UninitState empty() {
    return new UninitState(new HashSet<VarRef>());
  }

  public UninitState union(UninitState other) {
    Set<VarRef> next = new HashSet<VarRef>(uninit);
    next.addAll(other.uninit);
    return new UninitState(next);
  }

  public boolean mayBeUninit(VarRef v) {
    return uninit.contains(v);
  }

  public UninitState apply(FlowCommand c) {
    Set<VarRef> next = new HashSet<VarRef>(uninit);

    if (c.uninitVar != null) {
      next.add(c.uninitVar);
      return new UninitState(next);
    }

    if (c.defs.size() == 1) {
      VarRef d = c.defs.iterator().next();
      boolean rhsUninit = false;
      for (VarRef u : c.uses) {
        if (next.contains(u)) {
          rhsUninit = true;
          break;
        }
      }
      if (rhsUninit) next.add(d);
      else next.remove(d);
    }
    return new UninitState(next);
  }

  public boolean equalsState(UninitState other) {
    return other != null && uninit.equals(other.uninit);
  }

  public Set<VarRef> snapshot() {
    return Collections.unmodifiableSet(uninit);
  }
}