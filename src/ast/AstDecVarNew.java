package ast;

import symboltable.SymbolTable;
import types.*;

/**
 * A variable declaration initialized with "new".
 * Examples: Dog d := new Dog;    IntArray a := new int[10];
 */
public class AstDecVarNew extends AstDecVar {

  public AstType type;
  public String id;
  public AstNewExp exp;

  public AstDecVarNew(AstType type, String id, AstNewExp exp, int line) {
    this.line = line;
    this.type = type;
    this.id = id;
    this.exp = exp;

    serialNumber = AstNodeSerialNumber.getFresh();
    System.out.format("====================== varDec -> type ID( %s ) ASSIGN newExp SEMICOLON\n", id);

  }

  public void printMe() {
    System.out.format("AST NODE VAR DEC NEW( %s )\n", id);
    type.printMe();
    exp.printMe();

    AstGraphviz.getInstance().logEdge(serialNumber, type.serialNumber);
    AstGraphviz.getInstance().logEdge(serialNumber, exp.serialNumber);

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "VAR DEC NEW\n(" + id + ")");

  }

  public Type semantMe() {
    SymbolTable st = SymbolTable.getInstance();
    Type t = type.semantMe();
    if (t == null || t == TypeVoid.getInstance()) throw new SemanticError(line);
    if (st.findInCurrentScope(id) != null) throw new SemanticError(line);
    Type init = exp.semantMe();
    if (!Type.canAssign(init, t)) throw new SemanticError(line);
    symboltable.SymbolTableEntry e = bind(t, id, line);
    applyBindAnnotation(e, t);
    return t;
  }

}
