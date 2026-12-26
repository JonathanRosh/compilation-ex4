package ast;

import symboltable.SymbolTable;
import symboltable.SymbolTableEntry;
import types.*;
import temp.*;
import ir.*;

/**
 * [Ex4] The call itself. var is the object (null for a plain function), id the
 * function name,
 * exp the first argument and expl the other arguments.
 * Examples: PrintInt(x) d.setAge(3) (Ex4 only has PrintInt)
 */
public class AstCallExp extends AstNode {

  public AstVar var;
  public String id;
  public AstExp exp;
  public AstExpList expl;

  public AstCallExp(AstVar var, String id, AstExp exp, AstExpList expl, int line) {
    this.line = line;
    this.var = var;
    this.id = id;
    this.exp = exp;
    this.expl = expl;

    System.out.format("====================== callExp -> %sID( %s ) LPAREN %sRPAREN\n",
        var != null ? "var DOT " : "", id, exp != null ? "exp { COMMA exp } " : "");

    serialNumber = AstNodeSerialNumber.getFresh();
  }

  public void printMe() {
    System.out.format("AST NODE CALL EXP( %s )\n", id);

    if (var != null) {
      var.printMe();
      AstGraphviz.getInstance().logEdge(serialNumber, var.serialNumber);

    }

    if (exp != null) {
      exp.printMe();
      AstGraphviz.getInstance().logEdge(serialNumber, exp.serialNumber);

    }

    if (expl != null) {
      expl.printMe();
      AstGraphviz.getInstance().logEdge(serialNumber, expl.serialNumber);

    }

    AstGraphviz.getInstance().logNode(
        serialNumber,
        (var != null ? "METHOD CALL" : "CALL") + "\n(" + id + ")");
  }

  public Type semantMe() {
    TypeFunction func;
    if (var == null) {
      SymbolTableEntry e = SymbolTable.getInstance().findEntry(id);
      if (e == null || !(e.type instanceof TypeFunction))
        throw new SemanticError(line);
      func = (TypeFunction) e.type;
    } else {
      Type recv = var.semantMe();
      if (recv == null || !recv.isClass())
        throw new SemanticError(line);
      Type member = ((TypeClass) recv).findMemberType(id);
      if (!(member instanceof TypeFunction))
        throw new SemanticError(line);
      func = (TypeFunction) member;
    }
    checkArgs(func);
    return func.returnType;
  }

  private void checkArgs(TypeFunction func) {
    TypeList formal = func.params;
    if (exp == null) {
      if (formal != null)
        throw new SemanticError(line);
      return;
    }
    if (formal == null || !Type.canAssign(exp.semantMe(), formal.head)) {
      throw new SemanticError(line);
    }
    formal = formal.tail;
    for (AstExpList it = expl; it != null; it = it.el) {
      if (formal == null || !Type.canAssign(it.e.semantMe(), formal.head)) {
        throw new SemanticError(line);
      }
      formal = formal.tail;
    }
    if (formal != null)
      throw new SemanticError(line);
  }

  public Temp irMe() {
    // in this subset of L, we are only expecting printInt, which has only one
    // argument.
    // so we are expecting expl to be null, we also do not need to save a the return
    // value, because there is no return value.
    if (expl == null) {
      Temp t = exp.irMe();
      IrCommand cmd = new IrCommandPrintInt(t);
      Ir.getInstance().AddIrCommand(cmd);
      return t;
    } else {
      throw new IllegalArgumentException("not in the Ex4 subset");
    }

  }

}
