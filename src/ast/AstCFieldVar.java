package ast;

/**
 * A data field inside a class.
 * Example: the "int age;" in class Dog { int age; }
 */
public class AstCFieldVar extends AstCField {
  public AstDecVar v;

  public AstCFieldVar(AstDecVar v, int line) {
    this.line = line;
    this.v = v;

    System.out.print("====================== cField -> varDec\n");
    serialNumber = AstNodeSerialNumber.getFresh();

  }

  public void printMe() {
    System.out.print("AST NODE CFIELD VAR\n");
    this.v.printMe();

    AstGraphviz.getInstance().logEdge(serialNumber, v.serialNumber);

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "CFIELD\nVAR");

  }

  public void declareMember() {
    if (v != null) v.semantMe();
  }

  public types.Type semantMe() {
    declareMember();
    return null;
  }

}
