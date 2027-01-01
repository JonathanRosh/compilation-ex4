package dfa;

import cfg.CfgNode;
import cfg.ControlFlowGraph;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;

/** A worklist engine that runs any DataflowAnalysis until its states stop changing. */
public final class ChaoticIterations {
	/**
	 * Returns the state going into transfer() for each node: before the command for FORWARD,
	 * after it for BACKWARD. Nodes that are never reached are not in the map.
	 */
	public static <S> Map<CfgNode, S> run(ControlFlowGraph cfg, DataflowAnalysis<S> analysis) {
		Map<CfgNode, S> states = new LinkedHashMap<>();
		Deque<CfgNode> work = new ArrayDeque<>();

		boolean forward = analysis.direction() == Direction.FORWARD;

		for (CfgNode n : cfg.nodes()) {
			boolean start = forward ? n == cfg.entry() : n.successors().isEmpty();
			if (start) {
				states.put(n, analysis.boundary());
				work.add(n);
			}
		}

		while (!work.isEmpty()) {
			CfgNode n = work.remove();
			S out = analysis.transfer(n, states.get(n));

			for (CfgNode m : forward ? n.successors() : n.predecessors()) {
				// null means m has not been reached yet.
				S old = states.get(m);
				S updated = (old == null) ? out : analysis.join(old, out);

				if (old == null || !analysis.equals(old, updated)) {
					states.put(m, updated);
					work.add(m);
				}
			}
		}

		return states;
	}
}
