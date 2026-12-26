package ast;

import symboltable.SymbolTable;
import types.*;

/**
 * A return statement (exp is null if no value is returned).
 * Examples: return;    return x + 1;
 */
public class AstStmtRet extends AstStmt {
  public AstExp exp;

  public AstStmtRet(AstExp exp, int line) {
    this.line = line;
    this.exp = exp;

    if (exp == null) System.out.print("====================== stmt -> RETURN SEMICOLON\n");
    if (exp != null) System.out.print("====================== stmt -> RETURN exp SEMICOLON\n");
    serialNumber = AstNodeSerialNumber.getFresh();
  }

  public void printMe() {
    System.out.print("AST NODE RETURN STMT\n");
    if (exp != null) {
      exp.printMe();
      AstGraphviz.getInstance().logEdge(serialNumber, exp.serialNumber);
    }

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "RETURN");

  }

  public Type semantMe() {
    TypeFunction fn = SymbolTable.getInstance().currentFunction;
    if (fn == null) throw new SemanticError(line);
    if (exp == null) {
      if (fn.returnType != TypeVoid.getInstance()) throw new SemanticError(line);
      return null;
    }
    Type t = exp.semantMe();
    if (fn.returnType == TypeVoid.getInstance() || t == TypeVoid.getInstance()
        || !Type.canAssign(t, fn.returnType)) {
      throw new SemanticError(line);
    }
    return null;
  }
}
