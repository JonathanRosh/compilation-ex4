package ast;

/**
 * The call arguments after the first one.
 * Example: the ", 2, 3" in f(1, 2, 3)
 */
public class AstExpList extends AstNode {

  public AstExp e;
  public AstExpList el;

  public AstExpList(AstExp e, AstExpList el, int line) {
    this.line = line;

    this.e = e;
    this.el = el;

    if (el != null) System.out.print("====================== expList -> COMMA exp expList\n");
    if (el == null) System.out.print("====================== expList -> COMMA exp\n");
    serialNumber = AstNodeSerialNumber.getFresh();
  }

  public void printMe() {
    System.out.print("AST NODE EXP LIST\n");
    e.printMe();
    AstGraphviz.getInstance().logEdge(serialNumber, e.serialNumber);

    if (el != null) {
      el.printMe();
      AstGraphviz.getInstance().logEdge(serialNumber, el.serialNumber);
    }

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "EXP\nLIST");
  }

  public types.Type semantMe() {
    if (e != null) e.semantMe();
    if (el != null) el.semantMe();
    return null;
  }
}
