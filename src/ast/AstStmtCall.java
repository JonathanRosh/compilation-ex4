package ast;

import temp.*;

/**
 * [Ex4] A function call used as a statement. Wraps an AstCallExp.
 * Example: PrintInt(x);
 */
public class AstStmtCall extends AstStmt {
  public AstCallExp ce;

  public AstStmtCall(AstCallExp ce, int line) {
    this.line = line;
    serialNumber = AstNodeSerialNumber.getFresh();

    System.out.print("====================== stmt -> callExp SEMICOLON\n");

    this.ce = ce;
  }

  public void printMe() {
    System.out.print("AST NODE CALL STMT\n");

    if (ce != null)
      ce.printMe();
    AstGraphviz.getInstance().logNode(
        serialNumber,
        "STMT\nCALL");

    /****************************************/
    /* PRINT Edges to AST GRAPHVIZ DOT file */
    /****************************************/
    AstGraphviz.getInstance().logEdge(serialNumber, ce.serialNumber);
  }

  public types.Type semantMe() {
    if (ce != null)
      ce.semantMe();
    return null;
  }

  public Temp irMe() {
    return ce.irMe();
  }
}
