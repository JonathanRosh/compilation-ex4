package ast;

import symboltable.VarKind;
import types.*;

/**
 * The function parameters after the first one.
 * Example: the ", int b, int c" in int f(int a, int b, int c) { ... }
 */
public class AstVarList extends AstNode {
  public AstType type;
  public String var;
  public AstVarList vl;

  /* ex4 prep: filled when the enclosing function binds this parameter */
  public VarKind varKind = null;
  public int varIndex = 0;
  public Type semanticType = null;

  public AstVarList(AstType type, String var, AstVarList vl, int line) {
    this.line = line;
    this.type = type;
    this.var = var;
    this.vl = vl;

    serialNumber = AstNodeSerialNumber.getFresh();
    System.out.format("====================== varList -> COMMA type ID( %s ) varList\n", var);

  }

  public void printMe() {
    System.out.format("AST NODE PARAM( %s )\n", var);
    this.type.printMe();
    AstGraphviz.getInstance().logEdge(serialNumber, type.serialNumber);

    if (vl != null) {
      vl.printMe();
      AstGraphviz.getInstance().logEdge(serialNumber, vl.serialNumber);
    }

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "PARAM\n(" + var + ")");

  }

  public Type semantMe() {
    Type t = type.semantMe();
    if (t == null || t == TypeVoid.getInstance()) throw new SemanticError(line);
    if (vl != null) vl.semantMe();
    return t;
  }

}
