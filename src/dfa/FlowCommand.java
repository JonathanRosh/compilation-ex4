package dfa;

import java.util.Collections;
import java.util.Set;

/**
 * Analysis view of one IR command.
 * Amit's IR package will be mapped onto this shape at integration time.
 */
public final class FlowCommand {
  public final Set<VarRef> uses;
  public final Set<VarRef> defs;
  public final VarRef uninitVar;

  public FlowCommand(Set<VarRef> uses, Set<VarRef> defs, VarRef uninitVar) {
    this.uses = uses == null ? Collections.<VarRef>emptySet() : uses;
    this.defs = defs == null ? Collections.<VarRef>emptySet() : defs;
    this.uninitVar = uninitVar;
  }

  public static FlowCommand ordinary(Set<VarRef> uses, Set<VarRef> defs) {
    return new FlowCommand(uses, defs, null);
  }

  public static FlowCommand uninit(VarRef var) {
    return new FlowCommand(Collections.<VarRef>emptySet(), Collections.singleton(var), var);
  }
}
