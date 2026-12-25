package ast;

import symboltable.SymbolTable;

public class AstProg extends AstNode {

  public AstDecList declist;

  public AstProg(AstDecList declist, int line) {
    this.line = line;

    serialNumber = AstNodeSerialNumber.getFresh();
    System.out.print("====================== program -> decList\n");
    this.declist = declist;
  }

  public void printMe() {
    System.out.print("AST NODE PROGRAM\n");
    this.declist.printMe();

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "PROGRAM");

    AstGraphviz.getInstance().logEdge(serialNumber, declist.serialNumber);
  }

  public types.Type semantMe() {
    SymbolTable.getInstance();
    if (declist != null) declist.semantMe();
    return null;
  }

}
