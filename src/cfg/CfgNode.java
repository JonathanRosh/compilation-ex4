package cfg;

import ir.IrCommand;
import java.util.ArrayList;
import java.util.List;

/** A node in the control flow graph: one IR command and its neighbours. */
public final class CfgNode {
	private final int id;
	private final IrCommand command;
	private final List<CfgNode> successors;
	private final List<CfgNode> predecessors;

	CfgNode(int id, IrCommand command) {
		this.id = id;
		this.command = command;
		this.successors = new ArrayList<>();
		this.predecessors = new ArrayList<>();
	}

	public int id() {
		return id;
	}

	public IrCommand command() {
		return command;
	}

	public List<CfgNode> successors() {
		return successors;
	}

	public List<CfgNode> predecessors() {
		return predecessors;
	}

	/** Adds an edge from this node to n, and updates both nodes. */
	void addSuccessor(CfgNode n) {
		this.successors.add(n);
		n.predecessors.add(this);
	}
}
