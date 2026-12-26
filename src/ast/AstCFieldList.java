package ast;

/**
 * List of the members inside a class body.
 * Example: int age; void bark() { ... }
 */
public class AstCFieldList extends AstNode {
  public AstCField c;
  public AstCFieldList fl;

  public AstCFieldList(AstCField c, AstCFieldList fl, int line) {
    this.line = line;
    this.c = c;
    this.fl = fl;

    if (fl != null) System.out.print("====================== cFieldList -> cField cFieldList\n");
    if (fl == null) System.out.print("====================== cFieldList -> cField\n");
    serialNumber = AstNodeSerialNumber.getFresh();

  }

  public void printMe() {
    System.out.print("AST NODE CFIELD LIST\n");
    c.printMe();
    AstGraphviz.getInstance().logEdge(serialNumber, c.serialNumber);

    if (fl != null) {
      fl.printMe();
      AstGraphviz.getInstance().logEdge(serialNumber, fl.serialNumber);
    }
    AstGraphviz.getInstance().logNode(
        serialNumber,
        "CFIELD\nLIST");

  }

  public types.Type semantMe() {
    /* One member at a time: a name may be used only after it was defined
       in the class body (PDF §2.2). Self-recursion still works because a
       method's signature is entered before its body is checked. */
    for (AstCFieldList it = this; it != null; it = it.fl) {
      if (it.c != null) {
        it.c.declareMember();
        it.c.semantBody();
      }
    }
    return null;
  }

}
