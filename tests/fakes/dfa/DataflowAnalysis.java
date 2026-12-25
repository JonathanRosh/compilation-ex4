package dfa;

import cfg.CfgNode;

/** Test fake of Lev's DataflowAnalysis interface. */
public interface DataflowAnalysis<S> {
  Direction direction();
  S boundary();
  S join(S a, S b);
  boolean equals(S a, S b);
  S transfer(CfgNode node, S in);
}
