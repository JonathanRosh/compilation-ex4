package ast;

import symboltable.VarKind;
import types.Type;
import ir.*;
import temp.*;

/**
 * [Ex4] A variable being read as a value. Wraps an AstVar.
 * Example: the "y" in x := y; (the "x" is only an AstVar, since it is written)
 */
public class AstExpVar extends AstExp {
  public AstVar var;

  /* Mirrored from AstVarSimple when applicable (ex4 prep). */
  public VarKind varKind = null;
  public int varIndex = 0;
  public Type semanticType = null;

  /******************/
  /* CONSTRUCTOR(S) */
  /******************/
  public AstExpVar(AstVar var, int line) {
    this.line = line;
    /******************************/
    /* SET A UNIQUE SERIAL NUMBER */
    /******************************/
    serialNumber = AstNodeSerialNumber.getFresh();

    /***************************************/
    /* PRINT CORRESPONDING DERIVATION RULE */
    /***************************************/
    System.out.print("====================== exp -> var\n");

    /*******************************/
    /* COPY INPUT DATA MEMBERS ... */
    /*******************************/
    this.var = var;
  }

  /***********************************************/
  /* The default message for an exp var AST node */
  /***********************************************/
  public void printMe() {
    /************************************/
    /* AST NODE TYPE = EXP VAR AST NODE */
    /************************************/
    System.out.print("AST NODE EXP VAR\n");

    /*****************************/
    /* RECURSIVELY PRINT var ... */
    /*****************************/
    if (var != null)
      var.printMe();

    /*********************************/
    /* Print to AST GRAPHVIZ DOT file */
    /*********************************/
    AstGraphviz.getInstance().logNode(
        serialNumber,
        "EXP\nVAR");

    /****************************************/
    /* PRINT Edges to AST GRAPHVIZ DOT file */
    /****************************************/
    AstGraphviz.getInstance().logEdge(serialNumber, var.serialNumber);

  }

  public Type semantMe() {
    Type t = var.semantMe();
    if (var instanceof AstVarSimple) {
      AstVarSimple simple = (AstVarSimple) var;
      this.varKind = simple.varKind;
      this.varIndex = simple.varIndex;
      this.semanticType = simple.semanticType;
    } else {
      this.semanticType = t;
    }
    return t;
  }

  public Temp irMe() {
    if (var instanceof AstVarSimple) {
      AstVarSimple v = (AstVarSimple) var;
      Temp t = temp.TempFactory.getInstance().getFreshTemp();
      VarId var = from_kind_and_index(varKind, varIndex, v.name);
      IrCommand cmd = new ir.IrCommandLoad(t, var);
      Ir.getInstance().AddIrCommand(cmd);
      return t;

    } else {
      throw new IllegalArgumentException("not in the Ex4 subset");
    }

  }
}
