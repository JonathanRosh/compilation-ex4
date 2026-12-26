package ast;

import symboltable.SymbolTable;
import symboltable.SymbolTableEntry;
import symboltable.VarKind;
import types.*;
import temp.*;

/**
 * [Ex4] A variable referred to by its name.
 * Holds the varKind and varIndex that semantMe() fills in.
 * Example: x
 */
public class AstVarSimple extends AstVar {
  /************************/
  /* simple variable name */
  /************************/
  public String name;

  /* ex4 prep annotations copied from the symbol table on use */
  public VarKind varKind = null;
  public int varIndex = 0;
  public Type semanticType = null;

  /******************/
  /* CONSTRUCTOR(S) */
  /******************/
  public AstVarSimple(String name, int line) {
    this.line = line;
    /******************************/
    /* SET A UNIQUE SERIAL NUMBER */
    /******************************/
    serialNumber = AstNodeSerialNumber.getFresh();

    /***************************************/
    /* PRINT CORRESPONDING DERIVATION RULE */
    /***************************************/
    System.out.format("====================== var -> ID( %s )\n", name);

    /*******************************/
    /* COPY INPUT DATA MEMBERS ... */
    /*******************************/
    this.name = name;
  }

  /**************************************************/
  /* The printing message for a simple var AST node */
  /**************************************************/
  public void printMe() {
    /**********************************/
    /* AST NODE TYPE = AST SIMPLE VAR */
    /**********************************/
    System.out.format("AST NODE SIMPLE VAR( %s )\n", name);

    /*********************************/
    /* Print to AST GRAPHVIZ DOT file */
    /*********************************/
    AstGraphviz.getInstance().logNode(
        serialNumber,
        String.format("SIMPLE\nVAR\n(%s)", name));
  }

  public Type semantMe() {
    SymbolTableEntry e = SymbolTable.getInstance().findEntry(name);
    if (e == null || e.isTypeName || e.type instanceof TypeFunction) {
      throw new SemanticError(line);
    }
    this.varKind = e.varKind;
    this.varIndex = e.varIndex;
    this.semanticType = e.type;
    return e.type;
  }

}
