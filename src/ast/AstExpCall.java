package ast;

import types.Type;

/**
 * A function call used as a value. Wraps an AstCallExp.
 * Example: the "add(1, 2)" in x := add(1, 2);
 */
public class AstExpCall extends AstExp {
  AstCallExp ce;

  /******************/
  /* CONSTRUCTOR(S) */
  /******************/
  public AstExpCall(AstCallExp ce, int line) {
    this.line = line;

    serialNumber = AstNodeSerialNumber.getFresh();

    System.out.print("====================== exp -> callExp\n");

    /*******************************/
    /* COPY INPUT DATA MEMBERS ... */
    /*******************************/
    this.ce = ce;
  }

  /*************************************************/
  /* The printing message for a binop exp AST node */
  /*************************************************/
  public void printMe() {

    /*************************************/
    /* AST NODE TYPE = AST BINOP EXP */
    /*************************************/
    System.out.print("AST NODE EXP CALL\n");
    ce.printMe();
    AstGraphviz.getInstance().logEdge(serialNumber, ce.serialNumber);

    /***************************************/
    /* PRINT Node to AST GRAPHVIZ DOT file */
    /***************************************/
    AstGraphviz.getInstance().logNode(
        serialNumber,
        "EXP\nCALL");

  }

  public Type semantMe() {
    return ce.semantMe();
  }
}
