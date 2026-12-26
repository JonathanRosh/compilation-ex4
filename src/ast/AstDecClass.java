package ast;

/**
 * A class declaration at the top level. Wraps an AstClassDec.
 * Example: class Dog extends Animal { int age; }
 */
public class AstDecClass extends AstDec {
  public AstClassDec cl;

  public AstDecClass(AstClassDec cl, int line) {
    this.line = line;
    this.cl = cl;

    serialNumber = AstNodeSerialNumber.getFresh();
    System.out.print("====================== dec -> classDec\n");

  }

  public void printMe() {
    System.out.print("AST NODE DEC CLASS\n");
    this.cl.printMe();

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "DEC\nCLASS");

    AstGraphviz.getInstance().logEdge(serialNumber, cl.serialNumber);

  }

  public types.Type semantMe() {
    if (cl != null) cl.semantMe();
    return null;
  }

}
