package ast;

import types.Type;
import temp.*;

/**
 * [Ex4] An expression in parentheses.
 * Example: (x + 1)
 */
public class AstExpExpr extends AstExp {
  public AstExp exp;

  public AstExpExpr(AstExp exp, int line) {
    this.line = line;
    serialNumber = AstNodeSerialNumber.getFresh();

    System.out.print("====================== exp -> LPAREN exp RPAREN\n");

    this.exp = exp;
  }

  public void printMe() {
    System.out.print("AST NODE PAREN EXP\n");

    if (exp != null)
      exp.printMe();

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "PAREN EXP\n( ... )");

    AstGraphviz.getInstance().logEdge(serialNumber, exp.serialNumber);

  }

  public Type semantMe() {
    return exp.semantMe();
  }

  public Temp irMe() {
    return exp.irMe();
  }
}
