package ast;

import types.*;
import ir.*;
import temp.*;

/**
 * [Ex4] An integer literal.
 * Examples: 5    -5
 */
public class AstExpInt extends AstExp {
  public int value;

  /******************/
  /* CONSTRUCTOR(S) */
  /******************/
  public AstExpInt(int value, int line) {
    this.line = line;
    /******************************/
    /* SET A UNIQUE SERIAL NUMBER */
    /******************************/
    serialNumber = AstNodeSerialNumber.getFresh();

    /***************************************/
    /* PRINT CORRESPONDING DERIVATION RULE */
    /***************************************/
    System.out.format("====================== exp -> INT( %d )\n", value);

    /*******************************/
    /* COPY INPUT DATA MEMBERS ... */
    /*******************************/
    this.value = value;
  }

  /************************************************/
  /* The printing message for an int exp AST node */
  /************************************************/
  public void printMe() {
    /*******************************/
    /* AST NODE TYPE = AST INT EXP */
    /*******************************/
    System.out.format("AST NODE INT( %d )\n", value);

    /*********************************/
    /* Print to AST GRAPHVIZ DOT file */
    /*********************************/
    AstGraphviz.getInstance().logNode(
        serialNumber,
        String.format("INT(%d)", value));
  }

  public Type semantMe() {
    return TypeInt.getInstance();
  }

  public Temp irMe() {
    Temp t = temp.TempFactory.getInstance().getFreshTemp();
    IrCommand cmd = new ir.IRcommandConstInt(t, value);
    Ir.getInstance().AddIrCommand(cmd);
    return t;

  }
}
