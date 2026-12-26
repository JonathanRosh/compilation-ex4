package ast;

import java.util.HashSet;
import symboltable.SymbolTable;
import symboltable.SymbolTableEntry;
import symboltable.VarKind;
import types.*;
import temp.*;

/**
 * [Ex4] A function or method: return type, name, parameters and body.
 * id2 is the first parameter, vl the other parameters, sl the body.
 * Example: int add(int a, int b) { return a + b; } (Ex4 only has void main())
 */
public class AstDecFunc extends AstNode {
  public AstType type1;
  public String id1;
  public AstType type2;
  public String id2;
  public AstVarList vl;
  public AstStmtList sl;
  private TypeFunction fn;

  /* Annotation for the optional first parameter (id2). */
  public VarKind firstParamKind = null;
  public int firstParamIndex = 0;
  public Type firstParamType = null;

  public AstDecFunc(AstType type1, String id1, AstType type2, String id2, AstVarList vl, AstStmtList sl, int line) {
    this.line = line;

    serialNumber = AstNodeSerialNumber.getFresh();
    System.out.format(
        "====================== funcDec -> type ID( %s ) LPAREN %sRPAREN LBRACE stmtList RBRACE\n",
        id1, id2 != null ? "type ID { COMMA type ID } " : "");

    this.type1 = type1;
    this.type2 = type2;
    this.id1 = id1;
    this.id2 = id2;
    this.vl = vl;
    this.sl = sl;

  }

  public void printMe() {
    System.out.format("AST NODE FUNC DEC( %s )\n", id1);
    if (type1 != null) {
      type1.printMe();
      AstGraphviz.getInstance().logEdge(serialNumber, type1.serialNumber);
    }
    if (type2 != null) {
      type2.printMe();
      AstGraphviz.getInstance().logEdge(serialNumber, type2.serialNumber);
    }

    if (vl != null) {
      AstGraphviz.getInstance().logEdge(serialNumber, vl.serialNumber);
      vl.printMe();
    }

    if (sl != null) {
      sl.printMe();
      AstGraphviz.getInstance().logEdge(serialNumber, sl.serialNumber);
    }

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "FUNC DEC\n(" + id1 + ")" + (id2 != null ? "\nfirst param: " + id2 : ""));
  }

  public Type semantMe() {
    declareSignature();
    semantBody();
    return null;
  }

  public void declareSignature() {
    SymbolTable st = SymbolTable.getInstance();
    boolean isMethod = st.inClassScope();

    Type ret = type1.semantMe();
    if (ret == null)
      throw new SemanticError(line);

    TypeList params = null;
    TypeList last = null;
    HashSet<String> names = new HashSet<String>();

    if (id2 != null) {
      Type pt = paramType(type2);
      if (!names.add(id2))
        throw new SemanticError(type2.line);
      params = new TypeList(pt, null);
      last = params;
    }
    for (AstVarList it = vl; it != null; it = it.vl) {
      Type pt = paramType(it.type);
      if (!names.add(it.var))
        throw new SemanticError(it.line);
      TypeList node = new TypeList(pt, null);
      if (last == null) {
        params = node;
      } else {
        last.tail = node;
      }
      last = node;
    }

    Type existing = st.findInCurrentScope(id1);
    if (existing != null) {
      boolean legalOverride = isMethod
          && st.inheritedNames != null
          && st.inheritedNames.contains(id1)
          && existing instanceof TypeFunction
          && ((TypeFunction) existing).returnType == ret
          && Type.sameParams(((TypeFunction) existing).params, params);
      if (!legalOverride)
        throw new SemanticError(line);
      st.inheritedNames.remove(id1);
    }

    fn = new TypeFunction(ret, id1, params);
    if (isMethod)
      st.currentClass.addMember(id1, fn);
    st.enter(id1, fn);
  }

  public void semantBody() {
    SymbolTable st = SymbolTable.getInstance();
    TypeFunction prev = st.currentFunction;
    st.currentFunction = fn;
    st.resetFunctionVarCounters();
    st.beginScope();

    TypeList pt = fn.params;
    if (id2 != null) {
      if (st.findInCurrentScope(id2) != null)
        throw new SemanticError(type2.line);
      st.enter(id2, pt.head);
      SymbolTableEntry e = st.findEntry(id2);
      int idx = st.nextParamIndex();
      st.annotateVar(e, VarKind.PARAM, idx);
      firstParamKind = VarKind.PARAM;
      firstParamIndex = idx;
      firstParamType = pt.head;
      pt = pt.tail;
    }
    for (AstVarList it = vl; it != null; it = it.vl) {
      if (st.findInCurrentScope(it.var) != null)
        throw new SemanticError(it.line);
      st.enter(it.var, pt.head);
      SymbolTableEntry e = st.findEntry(it.var);
      int idx = st.nextParamIndex();
      st.annotateVar(e, VarKind.PARAM, idx);
      it.varKind = VarKind.PARAM;
      it.varIndex = idx;
      it.semanticType = pt.head;
      pt = pt.tail;
    }

    if (sl != null)
      sl.semantMe();
    st.endScope();
    st.currentFunction = prev;
  }

  private Type paramType(AstType t) {
    Type pt = t.semantMe();
    if (pt == null || pt == TypeVoid.getInstance())
      throw new SemanticError(t.line);
    return pt;
  }

  public Temp irMe() {
    return sl.irMe();
  }

}
