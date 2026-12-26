package ast;

import types.*;

/**
 * [Ex4] The type void.
 * Example: the "void" in void main() { ... }
 */
public class AstTypeVoid extends AstType {

  public AstTypeVoid(int line) {
    this.line = line;
    serialNumber = AstNodeSerialNumber.getFresh();
    System.out.print("====================== type -> TYPE_VOID\n");
  }

  public void printMe() {
    System.out.print("AST NODE TYPE VOID\n");

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "TYPE\nVOID");

  }

  public Type semantMe() {
    return TypeVoid.getInstance();
  }

}
