package ast;

import types.*;

/**
 * A "new" expression, for an object or an array.
 * Examples: new Dog    new int[10]
 */
public class AstNewExp extends AstNode {

  public AstType type;
  public AstExp e;

  public AstNewExp(AstType type, AstExp e, int line) {
    this.line = line;
    this.type = type;
    this.e = e;

    if (e == null) System.out.print("====================== newExp -> NEW type\n");
    if (e != null) System.out.print("====================== newExp -> NEW type LBRACK exp RBRACK\n");
    serialNumber = AstNodeSerialNumber.getFresh();
  }

  public void printMe() {
    System.out.print("AST NODE NEW EXP\n");
    type.printMe();
    AstGraphviz.getInstance().logEdge(serialNumber, type.serialNumber);

    if (e != null) {
      e.printMe();
      AstGraphviz.getInstance().logEdge(serialNumber, e.serialNumber);
    }
    AstGraphviz.getInstance().logNode(
        serialNumber,
        (e != null ? "NEW\nARRAY" : "NEW"));
  }

  public Type semantMe() {
    Type t = type.semantMe();
    if (t == null || t == TypeVoid.getInstance()) throw new SemanticError(line);
    if (e == null) {
      if (!t.isClass()) throw new SemanticError(line);
      return t;
    }
    Type size = e.semantMe();
    if (size != TypeInt.getInstance()) throw new SemanticError(line);
    Integer c = AstConsts.asInt(e);
    if (c != null && c.intValue() <= 0) throw new SemanticError(line);
    if (!(t == TypeInt.getInstance() || t == TypeString.getInstance() || t.isClass() || t.isArray())) {
      throw new SemanticError(line);
    }
    return TypeArray.fresh(t);
  }

}
