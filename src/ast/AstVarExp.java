package ast;

import types.*;

/**
 * Access to an array element. This is the class the parser creates.
 * Example: a[i + 1]
 */
public class AstVarExp extends AstVar {
  public AstVar var;
  public AstExp e;

  public AstVarExp(AstVar var, AstExp e, int line) {
    this.line = line;
    serialNumber = AstNodeSerialNumber.getFresh();

    System.out.format("====================== var -> var LBRACK exp RBRACK\n");

    this.var = var;
    this.e = e;
  }

  public void printMe() {
    System.out.print("AST NODE SUBSCRIPT VAR\n");
    var.printMe();
    e.printMe();

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "SUBSCRIPT\nVAR\n...[...]");

    AstGraphviz.getInstance().logEdge(serialNumber, var.serialNumber);
    AstGraphviz.getInstance().logEdge(serialNumber, e.serialNumber);
  }

  public Type semantMe() {
    Type t = var.semantMe();
    if (t == null || !t.isArray()) throw new SemanticError(line);
    Type idx = e.semantMe();
    if (idx != TypeInt.getInstance()) throw new SemanticError(line);
    Integer c = AstConsts.asInt(e);
    if (c != null && c.intValue() < 0) throw new SemanticError(line);
    return ((TypeArray) t).elementType;
  }
}
