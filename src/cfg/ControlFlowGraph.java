package cfg;

import ir.IrCommand;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The control flow graph of a program, with one node per IR command. */
public final class ControlFlowGraph {
	private final List<CfgNode> nodes;

	private ControlFlowGraph(List<CfgNode> nodes) {
		this.nodes = nodes;
	}

	/** Returns all nodes, in IR order. */
	public List<CfgNode> nodes() {
		return nodes;
	}

	/** Returns the first node, or null if there are no commands. */
	public CfgNode entry() {
		return nodes.isEmpty() ? null : nodes.get(0);
	}

	/**
	 * Builds the graph. A jump leads to its target label, and every command except an
	 * unconditional jump also leads to the next command.
	 */
	public static ControlFlowGraph build(List<IrCommand> commands) {
		List<CfgNode> nodes = new ArrayList<>();
		Map<String, CfgNode> labels = new HashMap<>();

		for (int i = 0; i < commands.size(); i++) {
			IrCommand c = commands.get(i);
			CfgNode n = new CfgNode(i, c);

			nodes.add(n);

			if (c.isLabel()) {
				labels.put(c.labelName(), n);
			}
		}

		// A separate pass, since a jump can target a label that comes later.
		for (int i = 0; i < nodes.size(); i++) {
			CfgNode n = nodes.get(i);
			IrCommand c = n.command();

			if (c.isUnconditionalJump() || c.isConditionalJump()) {
				n.addSuccessor(labels.get(c.jumpTarget()));
			}

			if (!c.isUnconditionalJump() && i + 1 < nodes.size()) {
				n.addSuccessor(nodes.get(i + 1));
			}
		}

		return new ControlFlowGraph(nodes);
	}
}
