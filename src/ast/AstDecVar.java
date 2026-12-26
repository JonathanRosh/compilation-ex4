package ast;

import symboltable.SymbolTable;
import symboltable.SymbolTableEntry;
import symboltable.VarKind;
import types.*;

/**
 * [Ex4] Base class of a variable declaration, global or local.
 * Holds the varKind and varIndex that semantMe() fills in.
 */
public abstract class AstDecVar extends AstNode {

  /* ex4 prep annotations */
  public VarKind varKind = null;
  public int varIndex = 0;
  public Type semanticType = null;

  protected static SymbolTableEntry bind(Type t, String id, int line) {
    SymbolTable st = SymbolTable.getInstance();
    if (t == null || t == TypeVoid.getInstance())
      throw new SemanticError(line);
    if (st.findInCurrentScope(id) != null)
      throw new SemanticError(line);

    VarKind kind;
    int index;
    if (st.currentFunction != null) {
      kind = VarKind.LOCAL;
      index = st.nextLocalIndex();
    } else if (st.inClassScope()) {
      kind = VarKind.FIELD;
      index = 0;
    } else {
      kind = VarKind.GLOBAL;
      index = st.nextGlobalIndex();
    }

    st.enter(id, t);
    SymbolTableEntry e = st.findEntry(id);
    st.annotateVar(e, kind, index);
    if (st.inClassScope())
      st.currentClass.addMember(id, t);
    return e;
  }

  protected void applyBindAnnotation(SymbolTableEntry e, Type t) {
    this.semanticType = t;
    if (e != null) {
      this.varKind = e.varKind;
      this.varIndex = e.varIndex;
    }
  }

}
