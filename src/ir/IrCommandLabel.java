package ir;

import java.util.Set;

public class IrCommandLabel extends IrCommand {
  String labelName;

  public IrCommandLabel(String labelName) {
    this.labelName = labelName;
  }

  public Set<VarId> uses() {
    return java.util.Collections.emptySet();
  }

  public Set<VarId> defs() {
    return java.util.Collections.emptySet();
  }

  public boolean isLabel() {
    return true;
  }

  public String labelName() {
    return labelName;
  }

  public String toString() {
    return labelName + ":";
  }
}
