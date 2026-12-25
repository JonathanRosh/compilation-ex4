package ast;

public class AstDecFunction extends AstDec {
  public AstDecFunc func;

  public AstDecFunction(AstDecFunc func, int line) {
    this.line = line;
    this.func = func;

    serialNumber = AstNodeSerialNumber.getFresh();
    System.out.print("====================== dec -> funcDec\n");

  }

  public void printMe() {
    System.out.print("AST NODE DEC FUNC\n");
    this.func.printMe();

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "DEC\nFUNC");

    AstGraphviz.getInstance().logEdge(serialNumber, func.serialNumber);

  }

  public types.Type semantMe() {
    if (func != null) func.semantMe();
    return null;
  }

}
