package ast;

import symboltable.SymbolTable;
import types.*;
import ir.*;
import temp.*;

/**
 * [Ex4] A while loop.
 * Example: while (x > 0) { x := x - 1; }
 */
public class AstStmtWhile extends AstStmt {
  public AstExp cond;
  public AstStmtList body;

  /*******************/
  /* CONSTRUCTOR(S) */
  /*******************/
  public AstStmtWhile(AstExp cond, AstStmtList body, int line) {
    this.line = line;
    this.cond = cond;
    this.body = body;

    serialNumber = AstNodeSerialNumber.getFresh();
    System.out.print("====================== stmt -> WHILE LPAREN exp RPAREN LBRACE stmtList RBRACE\n");
  }

  public void printMe() {
    System.out.print("AST NODE WHILE STMT\n");
    cond.printMe();
    body.printMe();

    AstGraphviz.getInstance().logNode(serialNumber, "WHILE");
    AstGraphviz.getInstance().logEdge(serialNumber, cond.serialNumber);
    AstGraphviz.getInstance().logEdge(serialNumber, body.serialNumber);
  }

  public Type semantMe() {
    SymbolTable st = SymbolTable.getInstance();
    Type c = cond.semantMe();
    if (c != TypeInt.getInstance())
      throw new SemanticError(line);
    st.beginScope();
    if (body != null)
      body.semantMe();
    st.endScope();
    return null;
  }

  public Temp irMe() {
    String L_Before = IrCommand.getFreshLabel("LBefore");
    String L_After = IrCommand.getFreshLabel("LAfter");
    IrCommand cmd_before = new IrCommandLabel(L_Before);
    Ir.getInstance().AddIrCommand(cmd_before);

    Temp t = cond.irMe();
    IrCommand cmd_if = new IrCommandJumpIfEqToZero(t, L_After);
    Ir.getInstance().AddIrCommand(cmd_if);
    body.irMe();
    IrCommand cmd_go_before = new IrCommandJumpLabel(L_Before);
    Ir.getInstance().AddIrCommand(cmd_go_before);
    IrCommand cmd_after = new IrCommandLabel(L_After);
    Ir.getInstance().AddIrCommand(cmd_after);
    return null;

  }
}
