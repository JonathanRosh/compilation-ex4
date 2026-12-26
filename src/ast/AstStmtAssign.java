package ast;

import types.*;

import java.time.ZoneId;

import ir.*;
import symboltable.VarKind;
import temp.*;

/**
 * [Ex4] Assignment of an expression to an existing variable.
 * Example: x := y + 1;
 */
public class AstStmtAssign extends AstStmt {
  /***************/
  /* var := exp */
  /***************/
  public AstVar var;
  public AstExp exp;

  /*******************/
  /* CONSTRUCTOR(S) */
  /*******************/
  public AstStmtAssign(AstVar var, AstExp exp, int line) {
    this.line = line;
    /******************************/
    /* SET A UNIQUE SERIAL NUMBER */
    /******************************/
    serialNumber = AstNodeSerialNumber.getFresh();

    /***************************************/
    /* PRINT CORRESPONDING DERIVATION RULE */
    /***************************************/
    System.out.print("====================== stmt -> var ASSIGN exp SEMICOLON\n");

    /*******************************/
    /* COPY INPUT DATA MEMBERS ... */
    /*******************************/
    this.var = var;
    this.exp = exp;
  }

  /*********************************************************/
  /* The printing message for an assign statement AST node */
  /*********************************************************/
  public void printMe() {
    /********************************************/
    /* AST NODE TYPE = AST ASSIGNMENT STATEMENT */
    /********************************************/
    System.out.print("AST NODE ASSIGN STMT\n");

    /***********************************/
    /* RECURSIVELY PRINT VAR + EXP ... */
    /***********************************/
    if (var != null)
      var.printMe();
    if (exp != null)
      exp.printMe();

    /***************************************/
    /* PRINT Node to AST GRAPHVIZ DOT file */
    /***************************************/
    AstGraphviz.getInstance().logNode(
        serialNumber,
        "ASSIGN\nleft := right\n");

    /****************************************/
    /* PRINT Edges to AST GRAPHVIZ DOT file */
    /****************************************/
    AstGraphviz.getInstance().logEdge(serialNumber, var.serialNumber);
    AstGraphviz.getInstance().logEdge(serialNumber, exp.serialNumber);
  }

  public Type semantMe() {
    Type lhs = var.semantMe();
    Type rhs = exp.semantMe();
    if (!Type.canAssign(rhs, lhs))
      throw new SemanticError(line);
    return null;
  }

  public Temp irMe() {
    if (var instanceof AstVarSimple) {
      Temp t = exp.irMe();
      AstVarSimple variable = (AstVarSimple) var;
      VarId v = from_kind_and_index(variable.varKind, variable.varIndex, variable.name);
      IrCommand cmd = new IrCommandStore(v, t);
      Ir.getInstance().AddIrCommand(cmd);
      return t;

    } else {

      throw new IllegalArgumentException("not in the Ex4 subset");
    }

  }
}
