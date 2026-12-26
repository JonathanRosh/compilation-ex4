package ir;

import java.util.HashSet;
import java.util.Set;

import temp.*;

public class IrCommandStore extends IrCommand {
  VarId dst;
  Temp src;

  public IrCommandStore(VarId dst, Temp src) {
    this.src = src;
    this.dst = dst;
  }

  public Set<VarId> uses() {
    Set<VarId> s = new HashSet<>();
    s.add(VarId.temp(src.getSerialNumber()));
    return s;
  }

  public Set<VarId> defs() {
    Set<VarId> s = new HashSet<>();
    s.add(dst);
    return s;
  }

  public String toString() {
    return dst.toString() + " := " + src.toString() + ";";
  }

}
