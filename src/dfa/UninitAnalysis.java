package dfa;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Used-before-set analysis.
 * Transfer and reporting live here. CFG construction and chaotic iteration
 * belong to the other packages and are applied at integration time.
 */
public final class UninitAnalysis {
  private UninitAnalysis() {}

  public static Set<VarRef> universe(List<FlowCommand> commands) {
    Set<VarRef> universe = new HashSet<VarRef>();
    for (FlowCommand c : commands) {
      universe.addAll(c.uses);
      universe.addAll(c.defs);
    }
    return universe;
  }

  public static Set<String> reportedNames(List<FlowCommand> commands, List<UninitState> inStates) {
    Set<String> names = new TreeSet<String>();
    for (int i = 0; i < commands.size(); i++) {
      FlowCommand c = commands.get(i);
      UninitState in = inStates.get(i);
      for (VarRef v : c.uses) {
        if (!v.isTemp() && in.mayBeUninit(v) && v.sourceName() != null) {
          names.add(v.sourceName());
        }
      }
    }
    return names;
  }

  public static String formatOutput(Set<String> names) {
    if (names == null || names.isEmpty()) return "!OK";
    StringBuilder sb = new StringBuilder();
    boolean first = true;
    for (String name : names) {
      if (!first) sb.append('\n');
      sb.append(name);
      first = false;
    }
    return sb.toString();
  }
}
