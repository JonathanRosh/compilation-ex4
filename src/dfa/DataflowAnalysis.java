package dfa;

import cfg.CfgNode;

/** What ChaoticIterations needs from an analysis. S is the type of the analysis state. */
public interface DataflowAnalysis<S> {
    Direction direction();
    /** The initial state: at the entry for FORWARD, at the exit nodes for BACKWARD. */
    S boundary();
    /** Merges the states of two paths that meet. */
    S join(S a, S b);
    boolean equals(S a, S b);
    /** Returns the state after passing through node. Must not modify in. */
    S transfer(CfgNode node, S in);
}
