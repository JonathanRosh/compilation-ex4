package ast;

import types.*;

/**
 * The nil literal.
 * Example: the "nil" in d := nil;
 */
public class AstExpNil extends AstExp {

  public AstExpNil(int line) {
    this.line = line;
    serialNumber = AstNodeSerialNumber.getFresh();

    System.out.print("====================== exp -> NIL\n");

  }

  public void printMe() {
    System.out.print("AST NODE NIL\n");

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "NIL");
  }

  public Type semantMe() {
    return TypeNil.getInstance();
  }
}
