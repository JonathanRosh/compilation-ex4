package ir;

import java.util.Collections;
import java.util.Set;

/** Test fake of Amit's IR query API. */
public abstract class IrCommand {
  public abstract Set<VarId> uses();
  public abstract Set<VarId> defs();

  public boolean isLabel() { return false; }
  public String labelName() { return null; }
  public boolean isUnconditionalJump() { return false; }
  public boolean isConditionalJump() { return false; }
  public String jumpTarget() { return null; }

  protected static Set<VarId> none() {
    return Collections.emptySet();
  }

  protected static Set<VarId> one(VarId v) {
    return Collections.singleton(v);
  }
}
