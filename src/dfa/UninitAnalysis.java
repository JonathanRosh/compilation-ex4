package dfa;

import cfg.CfgNode;
import cfg.ControlFlowGraph;
import ir.IrCommand;
import ir.VarId;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public final class UninitAnalysis implements DataflowAnalysis<UninitState> {
  private final Set<VarId> universe;

  public UninitAnalysis(ControlFlowGraph cfg) {
    this.universe = universeOf(cfg);
  }

  public Direction direction() {
    return Direction.FORWARD;
  }

  public UninitState boundary() {
    return UninitState.allUninit(universe);
  }

  public UninitState join(UninitState a, UninitState b) {
    return a.union(b);
  }

  public boolean equals(UninitState a, UninitState b) {
    return a.equalsState(b);
  }

  public UninitState transfer(CfgNode node, UninitState in) {
    return in.apply(node.command());
  }

  public Set<String> reportedNames(ControlFlowGraph cfg, Map<CfgNode, UninitState> inStates) {
    Set<String> names = new TreeSet<String>();
    for (CfgNode n : cfg.nodes()) {
      UninitState in = inStates.get(n);
      if (in == null) continue;
      IrCommand c = n.command();
      Set<VarId> uses = c.uses();
      if (uses == null) continue;
      for (VarId v : uses) {
        if (!v.isTemp() && in.mayBeUninit(v) && v.sourceName() != null) {
          names.add(v.sourceName());
        }
      }
    }
    return names;
  }

  private static Set<VarId> universeOf(ControlFlowGraph cfg) {
    Set<VarId> universe = new HashSet<VarId>();
    if (cfg == null) return universe;
    for (CfgNode n : cfg.nodes()) {
      IrCommand c = n.command();
      if (c.uses() != null) universe.addAll(c.uses());
      if (c.defs() != null) universe.addAll(c.defs());
    }
    return universe;
  }
}
