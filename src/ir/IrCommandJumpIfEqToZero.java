package ir;

import temp.*;
import java.util.Set;
import java.util.HashSet;

public class IrCommandJumpIfEqToZero extends IrCommand {
  Temp t;
  String labelName;

  public IrCommandJumpIfEqToZero(Temp t, String labelName) {
    this.t = t;
    this.labelName = labelName;
  }

  public Set<VarId> uses() {
    Set<VarId> s = new HashSet<>();
    s.add(VarId.temp(t.getSerialNumber()));
    return s;

  }

  public Set<VarId> defs() {
    return java.util.Collections.emptySet();
  }

  public boolean isConditionalJump() {
    return true;
  }

  public String jumpTarget() {
    return labelName;
  }

  public String toString() {
    return "if " + t.toString() + " = 0" + " goto " + labelName + ";";

  }

}
