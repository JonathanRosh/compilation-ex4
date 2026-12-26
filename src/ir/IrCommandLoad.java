package ir;

import java.util.Set;
import java.util.HashSet;

import temp.*;

public class IrCommandLoad extends IrCommand {
  Temp dst;
  VarId src;

  public IrCommandLoad(Temp dst, VarId src) {
    this.dst = dst;
    this.src = src;
  }

  public Set<VarId> uses() {
    Set<VarId> s = new HashSet<>();
    s.add(src);
    return s;

  }

  public Set<VarId> defs() {
    Set<VarId> s = new HashSet<>();
    s.add(VarId.temp(dst.getSerialNumber()));
    return s;
  }

  public String toString() {
    return dst.toString() + " := " + src.toString() + ";";

  }
}
