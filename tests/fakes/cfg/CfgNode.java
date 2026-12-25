package cfg;

import ir.IrCommand;
import java.util.ArrayList;
import java.util.List;

/** Test fake of Lev's CFG node. */
public final class CfgNode {
  private final int id;
  private final IrCommand command;
  private final List<CfgNode> successors = new ArrayList<CfgNode>();
  private final List<CfgNode> predecessors = new ArrayList<CfgNode>();

  public CfgNode(int id, IrCommand command) {
    this.id = id;
    this.command = command;
  }

  public int id() { return id; }
  public IrCommand command() { return command; }
  public List<CfgNode> successors() { return successors; }
  public List<CfgNode> predecessors() { return predecessors; }

  void addSuccessor(CfgNode n) {
    if (!successors.contains(n)) successors.add(n);
    if (!n.predecessors.contains(this)) n.predecessors.add(this);
  }
}
