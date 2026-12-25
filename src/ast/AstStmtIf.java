package ast;

import symboltable.SymbolTable;
import types.*;

public class AstStmtIf extends AstStmt {
  public AstExp cond;
  public AstStmtList body;
  public AstStmtList elseBody;

  public AstStmtIf(AstExp cond, AstStmtList body, AstStmtList elseBody, int line) {
    this.line = line;
    this.cond = cond;
    this.body = body;
    this.elseBody = elseBody;
    System.out.format("====================== stmt -> IF LPAREN exp RPAREN LBRACE stmtList RBRACE%s\n",
        elseBody != null ? " ELSE LBRACE stmtList RBRACE" : "");
    serialNumber = AstNodeSerialNumber.getFresh();
  }

  public void printMe() {
    System.out.print("AST NODE IF STMT\n");
    cond.printMe();
    body.printMe();

    AstGraphviz.getInstance().logEdge(serialNumber, cond.serialNumber);
    AstGraphviz.getInstance().logEdge(serialNumber, body.serialNumber);

    if (elseBody != null) {
      elseBody.printMe();
      AstGraphviz.getInstance().logEdge(serialNumber, elseBody.serialNumber);
    }
    AstGraphviz.getInstance().logNode(
        serialNumber,
        (elseBody != null ? "IF\nELSE" : "IF"));

  }

  public Type semantMe() {
    SymbolTable st = SymbolTable.getInstance();
    Type c = cond.semantMe();
    if (c != TypeInt.getInstance()) throw new SemanticError(line);
    st.beginScope();
    if (body != null) body.semantMe();
    st.endScope();
    if (elseBody != null) {
      st.beginScope();
      elseBody.semantMe();
      st.endScope();
    }
    return null;
  }
}
