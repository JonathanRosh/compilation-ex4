package ast;

import types.*;
import ir.*;
import temp.*;
import ir.IrCommandBinop.Op;

/**
 * [Ex4] A binary operation: left op right.
 * op codes: 0 +, 1 -, 2 *, 3 /, 4 <, 5 >, 6 =, 7 and, 8 or
 * Example: x + 1
 */
public class AstExpBinop extends AstExp {
  int op;
  public AstExp left;
  public AstExp right;

  /******************/
  /* CONSTRUCTOR(S) */
  /******************/
  public AstExpBinop(AstExp left, AstExp right, int op, int line) {
    this.line = line;
    /******************************/
    /* SET A UNIQUE SERIAL NUMBER */
    /******************************/
    serialNumber = AstNodeSerialNumber.getFresh();

    /***************************************/
    /* PRINT CORRESPONDING DERIVATION RULE */
    /***************************************/
    System.out.print("====================== exp -> exp BINOP exp\n");

    /*******************************/
    /* COPY INPUT DATA MEMBERS ... */
    /*******************************/
    this.left = left;
    this.right = right;
    this.op = op;
  }

  /*************************************************/
  /* The printing message for a binop exp AST node */
  /*************************************************/
  public void printMe() {
    String sop = "";

    /*********************************/
    /* CONVERT op to a printable sop */
    /*********************************/
    if (op == 0) {
      sop = "+";
    }
    if (op == 1) {
      sop = "-";
    }
    if (op == 2) {
      sop = "*";
    }

    if (op == 3) {
      sop = "/";
    }

    if (op == 4) {
      sop = "<";
    }

    if (op == 5) {
      sop = ">";
    }
    if (op == 6) {
      sop = "=";
    }

    if (op == 7) {
      sop = "and";
    }

    if (op == 8) {
      sop = "or";
    }

    /*************************************/
    /* AST NODE TYPE = AST BINOP EXP */
    /*************************************/
    System.out.format("AST NODE BINOP EXP( %s )\n", sop);

    /**************************************/
    /* RECURSIVELY PRINT left + right ... */
    /**************************************/
    if (left != null)
      left.printMe();
    if (right != null)
      right.printMe();

    /***************************************/
    /* PRINT Node to AST GRAPHVIZ DOT file */
    /***************************************/
    AstGraphviz.getInstance().logNode(
        serialNumber,
        String.format("BINOP\n(%s)", sop));

    /****************************************/
    /* PRINT Edges to AST GRAPHVIZ DOT file */
    /****************************************/
    if (left != null)
      AstGraphviz.getInstance().logEdge(serialNumber, left.serialNumber);
    if (right != null)
      AstGraphviz.getInstance().logEdge(serialNumber, right.serialNumber);
  }

  public Type semantMe() {
    Type t1 = left.semantMe();
    Type t2 = right.semantMe();
    Type INT = TypeInt.getInstance();
    Type STRING = TypeString.getInstance();

    if (op == 0) {
      if (t1 == INT && t2 == INT)
        return INT;
      if (t1 == STRING && t2 == STRING)
        return STRING;
      throw new SemanticError(line);
    }
    if (op == 6) {
      if (!Type.comparable(t1, t2))
        throw new SemanticError(line);
      return INT;
    }
    /* - * / < > and or : ints only; constant divisor may not be 0 */
    if (t1 == INT && t2 == INT) {
      if (op == 3) {
        Integer divisor = AstConsts.asInt(right);
        if (divisor != null && divisor.intValue() == 0)
          throw new SemanticError(line);
      }
      return INT;
    }
    throw new SemanticError(line);
  }

  public Temp irMe() {
    Temp t1 = left.irMe();
    Temp t2 = right.irMe();
    Op oper = Op.values()[op];
    Temp t = temp.TempFactory.getInstance().getFreshTemp();
    IrCommand cmd = new IrCommandBinop(t, t1, t2, oper);
    Ir.getInstance().AddIrCommand(cmd);
    return t;

  }
}
