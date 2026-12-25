package ast;

public class AstStmtVar extends AstStmt {
  public AstDecVar var;

  public AstStmtVar(AstDecVar var, int line) {
    this.line = line;
    serialNumber = AstNodeSerialNumber.getFresh();

    System.out.print("====================== stmt -> varDec\n");

    this.var = var;
  }

  public void printMe() {
    System.out.print("AST NODE VAR DEC STMT\n");

    if (var != null)
      var.printMe();
    AstGraphviz.getInstance().logNode(
        serialNumber,
        "STMT\nVAR DEC");

    /****************************************/
    /* PRINT Edges to AST GRAPHVIZ DOT file */
    /****************************************/
    AstGraphviz.getInstance().logEdge(serialNumber, var.serialNumber);
  }

  public types.Type semantMe() {
    if (var != null) var.semantMe();
    return null;
  }
}
