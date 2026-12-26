package ast;

/**
 * A method inside a class.
 * Example: the "void bark() { ... }" in class Dog { void bark() { ... } }
 */
public class AstCFieldFunc extends AstCField {
  public AstDecFunc f;

  public AstCFieldFunc(AstDecFunc f, int line) {
    this.line = line;
    this.f = f;

    System.out.print("====================== cField -> funcDec\n");
    serialNumber = AstNodeSerialNumber.getFresh();

  }

  public void printMe() {
    System.out.print("AST NODE CFIELD FUNC\n");
    this.f.printMe();

    AstGraphviz.getInstance().logEdge(serialNumber, f.serialNumber);

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "CFIELD\nFUNC");

  }

  public void declareMember() {
    if (f != null) f.declareSignature();
  }

  public void semantBody() {
    if (f != null) f.semantBody();
  }

  public types.Type semantMe() {
    declareMember();
    semantBody();
    return null;
  }

}
