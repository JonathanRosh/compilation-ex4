import dfa.*;
import java.util.*;
import symboltable.VarKind;

public class UninitAnalysisTest {
  static int fails = 0;

  static void check(String name, String got, String expected) {
    if (expected.equals(got)) System.out.println("PASS " + name);
    else {
      fails++;
      System.out.println("FAIL " + name + " expected=[" + expected + "] got=[" + got + "]");
    }
  }

  static FlowCommand load(VarRef src, VarRef dst) {
    return FlowCommand.ordinary(Collections.singleton(src), Collections.singleton(dst));
  }

  static FlowCommand store(VarRef srcTemp, VarRef dst) {
    return FlowCommand.ordinary(Collections.singleton(srcTemp), Collections.singleton(dst));
  }

  static FlowCommand konst(VarRef dst) {
    return FlowCommand.ordinary(Collections.<VarRef>emptySet(), Collections.singleton(dst));
  }

  static FlowCommand binop(VarRef a, VarRef b, VarRef dst) {
    Set<VarRef> uses = new HashSet<VarRef>();
    uses.add(a);
    uses.add(b);
    return FlowCommand.ordinary(uses, Collections.singleton(dst));
  }

  public static void main(String[] args) {
    VarRef g = VarRef.source(VarKind.GLOBAL, 1, "g");
    VarRef y = VarRef.source(VarKind.LOCAL, 2, "y");
    VarRef x = VarRef.source(VarKind.LOCAL, 1, "x");
    VarRef t1 = VarRef.temp(1);
    VarRef t2 = VarRef.temp(2);
    VarRef t3 = VarRef.temp(3);

    // Fig-like: g and y used while uninit; x assigned a constant first.
    List<FlowCommand> cmds = new ArrayList<FlowCommand>();
    cmds.add(FlowCommand.uninit(g));
    cmds.add(FlowCommand.uninit(x));
    cmds.add(FlowCommand.uninit(y));
    cmds.add(konst(t1));
    cmds.add(store(t1, x));
    cmds.add(load(y, t2));
    cmds.add(load(x, t3));
    cmds.add(load(g, t1));

    UninitState s = UninitState.allUninit(UninitAnalysis.universe(cmds));
    List<UninitState> in = new ArrayList<UninitState>();
    for (FlowCommand c : cmds) {
      in.add(s);
      s = s.apply(c);
    }
    check("fig1-like", UninitAnalysis.formatOutput(UninitAnalysis.reportedNames(cmds, in)), "g\ny");

    // Assigning an uninitialized value taints the destination; later use reports it.
    VarRef tG = VarRef.temp(10);
    VarRef tTwo = VarRef.temp(11);
    VarRef tMul = VarRef.temp(12);
    List<FlowCommand> taint = new ArrayList<FlowCommand>();
    taint.add(FlowCommand.uninit(g));
    taint.add(FlowCommand.uninit(x));
    taint.add(load(g, tG));
    taint.add(konst(tTwo));
    taint.add(binop(tG, tTwo, tMul));
    taint.add(store(tMul, x));
    taint.add(load(x, t1));
    s = UninitState.allUninit(UninitAnalysis.universe(taint));
    in = new ArrayList<UninitState>();
    for (FlowCommand c : taint) {
      in.add(s);
      s = s.apply(c);
    }
    check("taint", UninitAnalysis.formatOutput(UninitAnalysis.reportedNames(taint, in)), "g\nx");

    // Unused uninitialized local is not reported.
    List<FlowCommand> unused = new ArrayList<FlowCommand>();
    unused.add(FlowCommand.uninit(x));
    unused.add(konst(t1));
    unused.add(store(t1, y));
    unused.add(load(y, t2));
    s = UninitState.allUninit(UninitAnalysis.universe(unused));
    in = new ArrayList<UninitState>();
    for (FlowCommand c : unused) {
      in.add(s);
      s = s.apply(c);
    }
    check("unused", UninitAnalysis.formatOutput(UninitAnalysis.reportedNames(unused, in)), "!OK");

    // Shadowing: two vars named x, only the local is used uninit.
    VarRef gx = VarRef.source(VarKind.GLOBAL, 1, "x");
    VarRef lx = VarRef.source(VarKind.LOCAL, 1, "x");
    List<FlowCommand> shadow = new ArrayList<FlowCommand>();
    shadow.add(konst(t1));
    shadow.add(store(t1, gx));
    shadow.add(FlowCommand.uninit(lx));
    shadow.add(load(lx, t2));
    s = UninitState.allUninit(UninitAnalysis.universe(shadow));
    in = new ArrayList<UninitState>();
    for (FlowCommand c : shadow) {
      in.add(s);
      s = s.apply(c);
    }
    check("shadow", UninitAnalysis.formatOutput(UninitAnalysis.reportedNames(shadow, in)), "x");

    if (fails != 0) System.exit(1);
  }
}
