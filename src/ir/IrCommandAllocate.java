package ir;

import java.util.HashSet;
import java.util.Set;

public class IrCommandAllocate extends IrCommand {
  private final VarId var;

  public IrCommandAllocate(VarId var) {
    this.var = var;
  }

  public Set<VarId> uses() {
    return java.util.Collections.emptySet();

  }

  public Set<VarId> defs() {
    Set<VarId> s = new HashSet<>();
    s.add(var);
    return s;

  }

  public String toString() {
    return "Allocate: " + var.toString() + ";";
  }
}
