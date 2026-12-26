package ast;

import java.util.HashSet;
import symboltable.SymbolTable;
import types.*;

/**
 * A class definition: name, optional parent class and fields.
 * Example: class Dog extends Animal { int age; void bark() { ... } }
 */
public class AstClassDec extends AstNode {
  public String id1;
  public String id2; // null when there is no EXTENDS
  public AstCFieldList field;

  public AstClassDec(String id1, String id2, AstCFieldList field, int line) {
    this.line = line;
    this.id1 = id1;
    this.id2 = id2;
    this.field = field;

    serialNumber = AstNodeSerialNumber.getFresh();

    if (id2 == null) System.out.format("====================== classDec -> CLASS ID( %s ) LBRACE cField { cField } RBRACE\n", id1);
    if (id2 != null) System.out.format("====================== classDec -> CLASS ID( %s ) EXTENDS ID( %s ) LBRACE cField { cField } RBRACE\n", id1, id2);
  }

  public void printMe() {
    System.out.format("AST NODE CLASS DEC( %s )\n", id1);
    field.printMe();

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "CLASS DEC\n(" + id1 + ")" + (id2 != null ? "\nextends " + id2 : ""));

    AstGraphviz.getInstance().logEdge(serialNumber, field.serialNumber);

  }

  public Type semantMe() {
    SymbolTable st = SymbolTable.getInstance();
    if (st.findInCurrentScope(id1) != null) throw new SemanticError(line);

    TypeClass father = null;
    if (id2 != null) {
      Type ft = st.resolveTypeName(id2);
      if (!(ft instanceof TypeClass)) throw new SemanticError(line);
      father = (TypeClass) ft;
    }

    TypeClass cls = new TypeClass(father, id1, null);
    st.enter(id1, cls, true);

    TypeClass prevClass = st.currentClass;
    HashSet<String> prevInherited = st.inheritedNames;
    st.currentClass = cls;
    st.beginScope();

    HashSet<String> inherited = new HashSet<String>();
    preload(father, st, inherited);
    st.inheritedNames = inherited;

    if (field != null) field.semantMe();

    st.endScope();
    st.currentClass = prevClass;
    st.inheritedNames = prevInherited;
    return null;
  }

  /* Closest ancestor first, so an override hides the inherited member. */
  private void preload(TypeClass cls, SymbolTable st, HashSet<String> inherited) {
    if (cls == null) return;
    for (TypeClassVarDecList it = cls.members; it != null; it = it.tail) {
      String n = it.head.name;
      if (!inherited.contains(n)) {
        st.enter(n, it.head.t);
        inherited.add(n);
      }
    }
    preload(cls.father, st, inherited);
  }

}
