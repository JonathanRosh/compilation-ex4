package ir;

import java.util.Set;

public abstract class IrCommand {
  protected static int labelCounter = 0;

  public static String getFreshLabel(String msg) {
    return String.format("Label_%d_%s", labelCounter++, msg);
  }

  public abstract Set<VarId> uses(); // The variables the command uses (right side)

  public abstract Set<VarId> defs(); // The variables the command defines (left side)

  public boolean isLabel() {
    return false;
  } // returns true iff the command is a label command

  public String labelName() {
    return null;
  } // returns the label if the command is a label command

  public boolean isUnconditionalJump() {
    return false;
  } // returns true iff the commnad is an unconditional jump

  public boolean isConditionalJump() {
    return false;
  } // return true iff the command is a conditional jump

  public String jumpTarget() {
    return null;
  } // valid for both jump kinds

  public abstract String toString();

}
