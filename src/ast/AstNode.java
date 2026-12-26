package ast;

import types.Type;
import temp.*;
import ir.VarId;
import symboltable.*;

/**
 * Base class of every AST node. Not a construct by itself.
 */
public abstract class AstNode {
  /*******************************************/
  /* The serial number is for debug purposes */
  /* In particular, it can help in creating */
  /* a graphviz dot format of the AST ... */
  /*******************************************/
  public int serialNumber;

  /********************************************/
  /* Line number of the construct in the input */
  /********************************************/
  public int line;

  /***********************************************/
  /* The default message for an unknown AST node */
  /***********************************************/
  public void printMe() {
    System.out.print("AST NODE UNKNOWN\n");
  }

  public Type semantMe() {
    return null;
  }

  public Temp irMe() {
    return null;
  }

  public VarId from_kind_and_index(VarKind kind, int index, String name) {
    switch (kind) {
      case GLOBAL:
        return VarId.global(index, name);
      case LOCAL:
        return VarId.local(index, name);
      default:
        throw new IllegalArgumentException("not in the Ex4 subset: " + kind);
    }

  }
}
