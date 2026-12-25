import cfg.CfgNode;
import cfg.ControlFlowGraph;
import dfa.UninitAnalysis;
import dfa.UninitState;
import ir.FakeIr;
import ir.IrCommand;
import ir.VarId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Independent tests of the uninitialized analysis.
 * Uses contract-shaped fakes until Amit's IR and Lev's CFG/engine land.
 */
public class UninitAnalysisTest {
  static int fails = 0;

  static void check(String name, String got, String expected) {
    if (expected.equals(got)) System.out.println("PASS " + name);
    else {
      fails++;
      System.out.println("FAIL " + name + " expected=[" + expected + "] got=[" + got + "]");
    }
  }

  static String analyze(List<IrCommand> commands) {
    ControlFlowGraph cfg = ControlFlowGraph.build(commands);
    UninitAnalysis analysis = new UninitAnalysis(cfg);
    Map<CfgNode, UninitState> in = forwardInStates(cfg, analysis);
    return format(analysis.reportedNames(cfg, in));
  }

  /** Test-only forward solver. Lev owns the real chaotic-iteration engine. */
  static Map<CfgNode, UninitState> forwardInStates(ControlFlowGraph cfg, UninitAnalysis analysis) {
    Map<CfgNode, UninitState> in = new HashMap<CfgNode, UninitState>();
    Map<CfgNode, UninitState> out = new HashMap<CfgNode, UninitState>();
    UninitState bottom = UninitState.empty();
    for (CfgNode n : cfg.nodes()) {
      in.put(n, n == cfg.entry() ? analysis.boundary() : bottom);
    }
    boolean changed = true;
    while (changed) {
      changed = false;
      for (CfgNode n : cfg.nodes()) {
        UninitState inN;
        if (n == cfg.entry()) {
          inN = analysis.boundary();
          for (CfgNode p : n.predecessors()) {
            inN = analysis.join(inN, out.get(p));
          }
        } else if (n.predecessors().isEmpty()) {
          inN = bottom;
        } else {
          inN = null;
          for (CfgNode p : n.predecessors()) {
            UninitState predOut = out.get(p);
            if (predOut == null) predOut = bottom;
            inN = (inN == null) ? predOut : analysis.join(inN, predOut);
          }
        }
        UninitState outN = analysis.transfer(n, inN);
        if (!analysis.equals(in.get(n), inN) || out.get(n) == null || !analysis.equals(out.get(n), outN)) {
          changed = true;
        }
        in.put(n, inN);
        out.put(n, outN);
      }
    }
    return in;
  }

  static String format(Set<String> names) {
    if (names == null || names.isEmpty()) return "!OK";
    StringBuilder sb = new StringBuilder();
    boolean first = true;
    for (String name : new TreeSet<String>(names)) {
      if (!first) sb.append('\n');
      sb.append(name);
      first = false;
    }
    return sb.toString();
  }

  static List<IrCommand> cmds(IrCommand... cs) {
    List<IrCommand> list = new ArrayList<IrCommand>();
    for (IrCommand c : cs) list.add(c);
    return list;
  }

  public static void main(String[] args) {
    VarId g = VarId.global(1, "g");
    VarId x = VarId.local(1, "x");
    VarId y = VarId.local(2, "y");
    VarId z = VarId.local(3, "z");
    VarId w = VarId.local(4, "w");
    VarId t1 = VarId.temp(1);
    VarId t2 = VarId.temp(2);
    VarId t3 = VarId.temp(3);
    VarId t4 = VarId.temp(4);
    VarId t5 = VarId.temp(5);
    VarId t6 = VarId.temp(6);
    VarId t7 = VarId.temp(7);
    VarId t8 = VarId.temp(8);
    VarId t9 = VarId.temp(9);
    VarId t10 = VarId.temp(10);
    VarId t11 = VarId.temp(11);
    VarId t12 = VarId.temp(12);

    // Fig 1 / TEST_1: g and y
    check("fig1", analyze(cmds(
        FakeIr.uninit(g),
        FakeIr.uninit(x), FakeIr.uninit(y), FakeIr.uninit(z),
        FakeIr.constInt(t1), FakeIr.store(x, t1),
        FakeIr.load(t2, y), FakeIr.constInt(t3), FakeIr.binop(t4, t2, t3),
        FakeIr.jumpIfEqToZero(t4, "Lend"),
        FakeIr.load(t5, x), FakeIr.load(t6, g), FakeIr.binop(t7, t5, t6),
        FakeIr.constInt(t8), FakeIr.binop(t9, t7, t8), FakeIr.store(z, t9),
        FakeIr.load(t10, x), FakeIr.constInt(t11), FakeIr.binop(t12, t10, t11), FakeIr.store(x, t12),
        FakeIr.label("Lend")
    )), "g\ny");

    // Fig 2: initializer taint
    check("fig2", analyze(cmds(
        FakeIr.uninit(g),
        FakeIr.load(t1, g), FakeIr.constInt(t2), FakeIr.binop(t3, t1, t2), FakeIr.store(x, t3),
        FakeIr.uninit(y), FakeIr.uninit(z),
        FakeIr.constInt(t4), FakeIr.store(g, t4),
        FakeIr.load(t5, y), FakeIr.constInt(t6), FakeIr.binop(t7, t5, t6),
        FakeIr.jumpIfEqToZero(t7, "Lend"),
        FakeIr.load(t8, x), FakeIr.constInt(t9), FakeIr.binop(t10, t8, t9), FakeIr.store(z, t10),
        FakeIr.label("Lend")
    )), "g\nx\ny");

    // Fig 3: loop may be skipped
    check("fig3", analyze(cmds(
        FakeIr.uninit(g),
        FakeIr.uninit(x), FakeIr.uninit(y), FakeIr.uninit(z),
        FakeIr.label("Lstart"),
        FakeIr.load(t1, y), FakeIr.constInt(t2), FakeIr.binop(t3, t1, t2),
        FakeIr.jumpIfEqToZero(t3, "Lend"),
        FakeIr.load(t4, x), FakeIr.constInt(t5), FakeIr.binop(t6, t4, t5), FakeIr.store(z, t6),
        FakeIr.constInt(t7), FakeIr.store(g, t7),
        FakeIr.load(t8, y), FakeIr.constInt(t9), FakeIr.binop(t10, t8, t9), FakeIr.store(y, t10),
        FakeIr.jump("Lstart"),
        FakeIr.label("Lend"),
        FakeIr.load(t11, g), FakeIr.printInt(t11)
    )), "g\nx\ny");

    // Fig 4: local x shadows initialized global x
    VarId gx = VarId.global(1, "x");
    VarId lx = VarId.local(1, "x");
    VarId ly = VarId.local(2, "y");
    check("fig4", analyze(cmds(
        FakeIr.constInt(t1), FakeIr.store(gx, t1),
        FakeIr.uninit(lx),
        FakeIr.load(t2, lx), FakeIr.store(ly, t2)
    )), "x");

    // Fig 5 / TEST_2
    VarId g0 = VarId.global(1, "g0");
    VarId gFig5 = VarId.global(2, "g");
    check("fig5", analyze(cmds(
        FakeIr.constInt(t1), FakeIr.store(g0, t1),
        FakeIr.load(t2, g0), FakeIr.constInt(t3), FakeIr.binop(t4, t2, t3), FakeIr.store(gFig5, t4),
        FakeIr.load(t5, gFig5), FakeIr.constInt(t6), FakeIr.binop(t7, t5, t6),
        FakeIr.constInt(t8), FakeIr.binop(t9, t7, t8), FakeIr.store(x, t9),
        FakeIr.constInt(t10), FakeIr.store(y, t10),
        FakeIr.uninit(z), FakeIr.uninit(w),
        FakeIr.label("Lstart"),
        FakeIr.load(t1, y), FakeIr.constInt(t2), FakeIr.binop(t3, t1, t2),
        FakeIr.jumpIfEqToZero(t3, "Lend"),
        FakeIr.load(t4, x), FakeIr.constInt(t5), FakeIr.binop(t6, t4, t5),
        FakeIr.load(t7, y), FakeIr.binop(t8, t6, t7), FakeIr.store(z, t8),
        FakeIr.constInt(t9), FakeIr.store(gFig5, t9),
        FakeIr.load(t10, y), FakeIr.constInt(t11), FakeIr.binop(t12, t10, t11), FakeIr.store(y, t12),
        FakeIr.jump("Lstart"),
        FakeIr.label("Lend"),
        FakeIr.load(t1, gFig5), FakeIr.printInt(t1)
    )), "!OK");

    // Extra 1: global after main still analyzed before the program ends
    VarId a = VarId.global(1, "a");
    VarId b = VarId.global(2, "b");
    VarId dummy = VarId.local(1, "dummy");
    check("global-after-main", analyze(cmds(
        FakeIr.uninit(a),
        FakeIr.constInt(t1), FakeIr.store(dummy, t1),
        FakeIr.load(t2, a), FakeIr.store(b, t2)
    )), "a");

    // Extra 3: loop local re-tainted every iteration
    check("loop-local", analyze(cmds(
        FakeIr.constInt(t1), FakeIr.store(y, t1),
        FakeIr.label("Lstart"),
        FakeIr.load(t2, y), FakeIr.constInt(t3), FakeIr.binop(t4, t2, t3),
        FakeIr.jumpIfEqToZero(t4, "Lend"),
        FakeIr.uninit(x),
        FakeIr.load(t5, x), FakeIr.printInt(t5),
        FakeIr.constInt(t6), FakeIr.store(x, t6),
        FakeIr.load(t7, y), FakeIr.constInt(t8), FakeIr.binop(t9, t7, t8), FakeIr.store(y, t9),
        FakeIr.jump("Lstart"),
        FakeIr.label("Lend")
    )), "x");

    // Extra 5: unused uninitialized local is not reported
    check("unused", analyze(cmds(
        FakeIr.uninit(x),
        FakeIr.constInt(t1), FakeIr.store(y, t1),
        FakeIr.load(t2, y), FakeIr.printInt(t2)
    )), "!OK");

    // Extra 6: no main, only int g;
    check("no-main-uninit", analyze(cmds(
        FakeIr.uninit(g)
    )), "!OK");

    // Extra 7: no main, int g; int h := g;
    VarId h = VarId.global(2, "h");
    check("no-main-use", analyze(cmds(
        FakeIr.uninit(g),
        FakeIr.load(t1, g), FakeIr.store(h, t1)
    )), "g");

    // Extra 9: Fig 3 with y := 10 still reports x and g, not y
    check("fig3-y-init", analyze(cmds(
        FakeIr.uninit(g),
        FakeIr.uninit(x),
        FakeIr.constInt(t1), FakeIr.store(y, t1),
        FakeIr.uninit(z),
        FakeIr.label("Lstart"),
        FakeIr.load(t2, y), FakeIr.constInt(t3), FakeIr.binop(t4, t2, t3),
        FakeIr.jumpIfEqToZero(t4, "Lend"),
        FakeIr.load(t5, x), FakeIr.constInt(t6), FakeIr.binop(t7, t5, t6), FakeIr.store(z, t7),
        FakeIr.constInt(t8), FakeIr.store(g, t8),
        FakeIr.load(t9, y), FakeIr.constInt(t10), FakeIr.binop(t11, t9, t10), FakeIr.store(y, t11),
        FakeIr.jump("Lstart"),
        FakeIr.label("Lend"),
        FakeIr.load(t12, g), FakeIr.printInt(t12)
    )), "g\nx");

    if (fails != 0) System.exit(1);
  }
}
