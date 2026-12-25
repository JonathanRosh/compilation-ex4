package ast;

public class AstDecBasic extends AstDec {
  public AstDecVar vd;

  public AstDecBasic(AstDecVar vd, int line) {
    this.line = line;
    this.vd = vd;

    serialNumber = AstNodeSerialNumber.getFresh();
    System.out.print("====================== dec -> varDec\n");

  }

  public void printMe() {
    System.out.print("AST NODE DEC VAR\n");
    this.vd.printMe();

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "DEC\nVAR");

    AstGraphviz.getInstance().logEdge(serialNumber, vd.serialNumber);

  }

  public types.Type semantMe() {
    if (vd != null) vd.semantMe();
    return null;
  }

}
