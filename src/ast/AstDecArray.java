package ast;

/**
 * An array type declaration at the top level. Wraps an AstTypeArray.
 * Example: array IntArray = int[];
 */
public class AstDecArray extends AstDec {
  public AstTypeArray arr;

  public AstDecArray(AstTypeArray arr, int line) {
    this.line = line;
    this.arr = arr;

    serialNumber = AstNodeSerialNumber.getFresh();
    System.out.print("====================== dec -> arrayTypedef\n");

  }

  public void printMe() {
    System.out.print("AST NODE DEC ARRAY TYPEDEF\n");
    this.arr.printMe();

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "DEC\nARRAY TYPEDEF");

    AstGraphviz.getInstance().logEdge(serialNumber, arr.serialNumber);

  }

  public types.Type semantMe() {
    if (arr != null) arr.semantMe();
    return null;
  }

}
