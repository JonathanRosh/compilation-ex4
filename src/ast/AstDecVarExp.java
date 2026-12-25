package ast;

import symboltable.SymbolTableEntry;
import types.*;

public class AstDecVarExp extends AstDecVar {
  public AstType type;
  public String id;
  public AstExp exp;

  public AstDecVarExp(AstType type, String id, AstExp exp, int line) {
    this.line = line;
    this.type = type;
    this.id = id;
    this.exp = exp;

    serialNumber = AstNodeSerialNumber.getFresh();
    if (exp == null) System.out.format("====================== varDec -> type ID( %s ) SEMICOLON\n", id);
    if (exp != null) System.out.format("====================== varDec -> type ID( %s ) ASSIGN exp SEMICOLON\n", id);

  }

  public void printMe() {
    System.out.format("AST NODE VAR DEC( %s )\n", id);
    type.printMe();

    AstGraphviz.getInstance().logEdge(serialNumber, type.serialNumber);

    if (exp != null) {
      exp.printMe();
      AstGraphviz.getInstance().logEdge(serialNumber, exp.serialNumber);

    }

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "VAR DEC\n(" + id + ")");

  }

  public Type semantMe() {
    Type t = type.semantMe();
    if (t == null || t == TypeVoid.getInstance()) throw new SemanticError(line);
    if (symboltable.SymbolTable.getInstance().findInCurrentScope(id) != null) {
      throw new SemanticError(line);
    }
    if (exp != null) {
      Type init = exp.semantMe();
      if (!Type.canAssign(init, t)) throw new SemanticError(line);
    }
    SymbolTableEntry e = bind(t, id, line);
    applyBindAnnotation(e, t);
    return t;
  }

}
