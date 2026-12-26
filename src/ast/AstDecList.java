package ast;

/**
 * [Ex4] List of top-level declarations: d is the first, dl is the rest (or null).
 * Example: int a; int b := 2; void main() { ... }
 */
public class AstDecList extends AstNode {
  public AstDec d;
  public AstDecList dl;

  public AstDecList(AstDec d, AstDecList dl, int line) {
    this.line = line;

    this.d = d;
    this.dl = dl;
    serialNumber = AstNodeSerialNumber.getFresh();

    if (dl != null) System.out.print("====================== decList -> dec decList\n");
    if (dl == null) System.out.print("====================== decList -> dec\n");

  }

  public void printMe() {
    System.out.print("AST NODE DEC LIST\n");
    d.printMe();
    AstGraphviz.getInstance().logEdge(serialNumber, d.serialNumber);
    if (dl != null) {
      dl.printMe();
      AstGraphviz.getInstance().logEdge(serialNumber, dl.serialNumber);
    }
    AstGraphviz.getInstance().logNode(
        serialNumber,
        "DEC\nLIST");
  }

  public types.Type semantMe() {
    if (d != null) d.semantMe();
    if (dl != null) dl.semantMe();
    return null;
  }

}
