package ast;

import types.*;

public class AstTypeInt extends AstType {

  public AstTypeInt(int line) {
    this.line = line;
    serialNumber = AstNodeSerialNumber.getFresh();
    System.out.print("====================== type -> TYPE_INT\n");
  }

  public void printMe() {
    System.out.print("AST NODE TYPE INT\n");

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "TYPE\nINT");

  }

  public Type semantMe() {
    return TypeInt.getInstance();
  }

}
