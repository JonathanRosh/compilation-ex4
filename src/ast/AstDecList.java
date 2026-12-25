package ast;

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
