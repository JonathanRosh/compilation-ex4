package cfg;

import ir.IrCommand;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Test fake CFG builder using the contract edge rules. */
public final class ControlFlowGraph {
  private final List<CfgNode> nodes;

  private ControlFlowGraph(List<CfgNode> nodes) {
    this.nodes = nodes;
  }

  public static ControlFlowGraph build(List<IrCommand> commands) {
    List<CfgNode> nodes = new ArrayList<CfgNode>();
    Map<String, CfgNode> labels = new HashMap<String, CfgNode>();
    for (int i = 0; i < commands.size(); i++) {
      CfgNode n = new CfgNode(i, commands.get(i));
      nodes.add(n);
      if (commands.get(i).isLabel()) {
        labels.put(commands.get(i).labelName(), n);
      }
    }
    for (int i = 0; i < nodes.size(); i++) {
      CfgNode n = nodes.get(i);
      IrCommand c = n.command();
      CfgNode fall = (i + 1 < nodes.size()) ? nodes.get(i + 1) : null;
      if (c.isUnconditionalJump()) {
        CfgNode target = labels.get(c.jumpTarget());
        if (target != null) n.addSuccessor(target);
      } else if (c.isConditionalJump()) {
        CfgNode target = labels.get(c.jumpTarget());
        if (target != null) n.addSuccessor(target);
        if (fall != null) n.addSuccessor(fall);
      } else if (fall != null) {
        n.addSuccessor(fall);
      }
    }
    return new ControlFlowGraph(nodes);
  }

  public CfgNode entry() {
    return nodes.isEmpty() ? null : nodes.get(0);
  }

  public List<CfgNode> nodes() {
    return nodes;
  }
}
