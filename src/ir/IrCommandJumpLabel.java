package ir;

import java.util.Set;

public class IrCommandJumpLabel extends IrCommand {
  String labelName;

  public IrCommandJumpLabel(String labelName) {
    this.labelName = labelName;
  }

  public Set<VarId> uses() {
    return java.util.Collections.emptySet();
  }

  public Set<VarId> defs() {
    return java.util.Collections.emptySet();
  }

  public boolean isUnconditionalJump() {
    return true;
  }

  public String jumpTarget() {
    return labelName;
  }

  public String toString() {
    return "goto " + labelName + ";";
  }
}
