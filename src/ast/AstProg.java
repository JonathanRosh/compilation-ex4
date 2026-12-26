package ast;

import symboltable.SymbolTable;
import temp.*;

/**
 * [Ex4] The whole program: the root of the AST.
 * Example: int g := 1; void main() { PrintInt(g); }
 */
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
    if (declist != null)
      declist.semantMe();
    return null;
  }

  public Temp irMe() {
    // First we go over all of the global variables, because we care about
    // declarations that were after main as well.
    for (AstDecList it = declist; it != null; it = it.dl) {
      if (it.d instanceof AstDecBasic) {
        it.d.irMe();
      }
    }
    // Second, we go over all of the statements, which cover the rest of the subset
    // of L.
    for (AstDecList it = declist; it != null; it = it.dl) {
      if (it.d instanceof AstDecFunction) {
        it.d.irMe();
      }
    }
    return null;

  }

}
