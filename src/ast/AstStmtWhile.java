package ast;

import symboltable.SymbolTable;
import types.*;

public class AstStmtWhile extends AstStmt
{
	public AstExp cond;
	public AstStmtList body;

	/*******************/
	/*  CONSTRUCTOR(S) */
	/*******************/
	public AstStmtWhile(AstExp cond, AstStmtList body, int line)
	{
		this.line = line;
		this.cond = cond;
		this.body = body;

		serialNumber = AstNodeSerialNumber.getFresh();
		System.out.print("====================== stmt -> WHILE LPAREN exp RPAREN LBRACE stmtList RBRACE\n");
	}

	public void printMe()
	{
		System.out.print("AST NODE WHILE STMT\n");
		cond.printMe();
		body.printMe();

		AstGraphviz.getInstance().logNode(serialNumber, "WHILE");
		AstGraphviz.getInstance().logEdge(serialNumber, cond.serialNumber);
		AstGraphviz.getInstance().logEdge(serialNumber, body.serialNumber);
	}

	public Type semantMe()
	{
		SymbolTable st = SymbolTable.getInstance();
		Type c = cond.semantMe();
		if (c != TypeInt.getInstance()) throw new SemanticError(line);
		st.beginScope();
		if (body != null) body.semantMe();
		st.endScope();
		return null;
	}
}
