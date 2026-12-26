package ast;

import symboltable.SymbolTable;
import types.*;

/**
 * A type referred to by its name (a class or an array type).
 * Example: the "Dog" in Dog d;
 */
public class AstTypeSimple extends AstType {

  public String s;

  public AstTypeSimple(String s, int line) {
    this.line = line;
    this.s = s;
    serialNumber = AstNodeSerialNumber.getFresh();
    System.out.format("====================== type -> ID( %s )\n", s);
  }

  public void printMe() {
    System.out.format("AST NODE TYPE ID( %s )\n", s);

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "TYPE\n(" + s + ")");

  }

  public Type semantMe() {
    Type t = SymbolTable.getInstance().resolveTypeName(s);
    if (t == null) throw new SemanticError(line);
    return t;
  }

}
