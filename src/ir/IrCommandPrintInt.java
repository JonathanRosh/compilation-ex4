package ir;

import java.util.Set;
import java.util.HashSet;

import temp.*;

public class IrCommandPrintInt extends IrCommand {
  Temp t;

  public IrCommandPrintInt(Temp t) {
    this.t = t;
  }

  public Set<VarId> uses() {
    Set<VarId> s = new HashSet<>();
    s.add(VarId.temp(t.getSerialNumber()));
    return s;
  }

  public Set<VarId> defs() {
    return java.util.Collections.emptySet();
  }

  public String toString() {
    return "PrintInt(" + t.toString() + ");";
  }
}
