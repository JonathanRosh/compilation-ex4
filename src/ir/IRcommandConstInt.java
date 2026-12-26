package ir;

import temp.*;
import java.util.Set;
import java.util.HashSet;

public class IRcommandConstInt extends IrCommand {
  Temp t;
  int value;

  public IRcommandConstInt(Temp t, int value) {
    this.t = t;
    this.value = value;
  }

  public Set<VarId> uses() {
    return java.util.Collections.emptySet();
  }

  public Set<VarId> defs() {
    Set<VarId> s = new HashSet<>();
    s.add(VarId.temp(t.getSerialNumber()));
    return s;
  }

  public String toString() {
    return t.toString() + " := " + value + ";";
  }
}
