package ir;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** Hand-built IR commands for analysis tests. */
public final class FakeIr {
  private FakeIr() {}

  public static IrCommand uninit(VarId x) { return new Uninit(x); }
  public static IrCommand constInt(VarId dst) { return new ConstInt(dst); }
  public static IrCommand load(VarId dst, VarId src) { return new Load(dst, src); }
  public static IrCommand store(VarId dst, VarId src) { return new Store(dst, src); }
  public static IrCommand binop(VarId dst, VarId a, VarId b) { return new Binop(dst, a, b); }
  public static IrCommand printInt(VarId t) { return new PrintInt(t); }
  public static IrCommand label(String name) { return new Label(name); }
  public static IrCommand jump(String target) { return new Jump(target); }
  public static IrCommand jumpIfEqToZero(VarId t, String target) { return new JumpIfEqToZero(t, target); }

  private static final class Uninit extends IrCommand {
    private final VarId x;
    Uninit(VarId x) { this.x = x; }
    public Set<VarId> uses() { return none(); }
    public Set<VarId> defs() { return one(x); }
  }

  private static final class ConstInt extends IrCommand {
    private final VarId dst;
    ConstInt(VarId dst) { this.dst = dst; }
    public Set<VarId> uses() { return none(); }
    public Set<VarId> defs() { return one(dst); }
  }

  private static final class Load extends IrCommand {
    private final VarId dst, src;
    Load(VarId dst, VarId src) { this.dst = dst; this.src = src; }
    public Set<VarId> uses() { return one(src); }
    public Set<VarId> defs() { return one(dst); }
  }

  private static final class Store extends IrCommand {
    private final VarId dst, src;
    Store(VarId dst, VarId src) { this.dst = dst; this.src = src; }
    public Set<VarId> uses() { return one(src); }
    public Set<VarId> defs() { return one(dst); }
  }

  private static final class Binop extends IrCommand {
    private final VarId dst, a, b;
    Binop(VarId dst, VarId a, VarId b) { this.dst = dst; this.a = a; this.b = b; }
    public Set<VarId> uses() {
      return Collections.unmodifiableSet(new HashSet<VarId>(Arrays.asList(a, b)));
    }
    public Set<VarId> defs() { return one(dst); }
  }

  private static final class PrintInt extends IrCommand {
    private final VarId t;
    PrintInt(VarId t) { this.t = t; }
    public Set<VarId> uses() { return one(t); }
    public Set<VarId> defs() { return none(); }
  }

  private static final class Label extends IrCommand {
    private final String name;
    Label(String name) { this.name = name; }
    public Set<VarId> uses() { return none(); }
    public Set<VarId> defs() { return none(); }
    public boolean isLabel() { return true; }
    public String labelName() { return name; }
  }

  private static final class Jump extends IrCommand {
    private final String target;
    Jump(String target) { this.target = target; }
    public Set<VarId> uses() { return none(); }
    public Set<VarId> defs() { return none(); }
    public boolean isUnconditionalJump() { return true; }
    public String jumpTarget() { return target; }
  }

  private static final class JumpIfEqToZero extends IrCommand {
    private final VarId t;
    private final String target;
    JumpIfEqToZero(VarId t, String target) { this.t = t; this.target = target; }
    public Set<VarId> uses() { return one(t); }
    public Set<VarId> defs() { return none(); }
    public boolean isConditionalJump() { return true; }
    public String jumpTarget() { return target; }
  }
}
