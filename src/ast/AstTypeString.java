package ast;

import types.*;

/**
 * The type string.
 * Example: the "string" in string s;
 */
public class AstTypeString extends AstType {

  public AstTypeString(int line) {
    this.line = line;
    serialNumber = AstNodeSerialNumber.getFresh();
    System.out.print("====================== type -> TYPE_STRING\n");
  }

  public void printMe() {
    System.out.print("AST NODE TYPE STRING\n");

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "TYPE\nSTRING");

  }

  public Type semantMe() {
    return TypeString.getInstance();
  }

}
