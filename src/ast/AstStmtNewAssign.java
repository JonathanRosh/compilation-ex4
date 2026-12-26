package ast;

import types.*;

/**
 * Assignment of a "new" expression to an existing variable.
 * Examples: d := new Dog;    a := new int[10];
 */
public class AstStmtNewAssign extends AstStmt {
  /***************/
  /* var := exp */
  /***************/
  public AstVar var;
  public AstNewExp exp;

  public AstStmtNewAssign(AstVar var, AstNewExp exp, int line) {
    this.line = line;
    serialNumber = AstNodeSerialNumber.getFresh();

    System.out.print("====================== stmt -> var ASSIGN newExp SEMICOLON\n");

    this.var = var;
    this.exp = exp;
  }

  public void printMe() {
    System.out.print("AST NODE NEW ASSIGN STMT\n");

    if (var != null)
      var.printMe();
    if (exp != null)
      exp.printMe();

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "ASSIGN NEW\nleft := new ...\n");

    AstGraphviz.getInstance().logEdge(serialNumber, var.serialNumber);
    AstGraphviz.getInstance().logEdge(serialNumber, exp.serialNumber);
  }

  public Type semantMe() {
    Type lhs = var.semantMe();
    Type rhs = exp.semantMe();
    if (!Type.canAssign(rhs, lhs)) throw new SemanticError(line);
    return null;
  }
}
