package ast;

import types.*;

/**
 * A string literal.
 * Example: "hello"
 */
public class AstExpString extends AstExp {
  public String value;

  public AstExpString(String value, int line) {
    this.line = line;
    serialNumber = AstNodeSerialNumber.getFresh();

    System.out.format("====================== exp -> STRING( %s )\n", value);

    this.value = value;
  }

  public void printMe() {
    System.out.format("AST NODE STRING( %s )\n", value);

    AstGraphviz.getInstance().logNode(
        serialNumber,
        String.format("STRING(%s)", value.replace("\"", "\\\"")));
  }

  public Type semantMe() {
    return TypeString.getInstance();
  }
}
