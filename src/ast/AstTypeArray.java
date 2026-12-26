package ast;

import symboltable.SymbolTable;
import types.*;

/**
 * The definition of a named array type: id is the new name, type is the element type.
 * Example: array IntArray = int[];
 */
public class AstTypeArray extends AstNode {
  public String id;
  public AstType type; // element type

  public AstTypeArray(String id, AstType type, int line) {
    this.line = line;
    this.id = id;
    this.type = type;
    serialNumber = AstNodeSerialNumber.getFresh();
    System.out.format("====================== arrayTypedef -> ARRAY ID( %s ) EQ type LBRACK RBRACK SEMICOLON\n", id);
  }

  public void printMe() {

    System.out.format("AST NODE ARRAY TYPEDEF( %s )\n", id);
    type.printMe();

    AstGraphviz.getInstance().logNode(
        serialNumber,
        "ARRAY TYPEDEF\n(" + id + " = type[])");

    AstGraphviz.getInstance().logEdge(serialNumber, type.serialNumber);

  }

  public Type semantMe() {
    SymbolTable st = SymbolTable.getInstance();
    if (st.findInCurrentScope(id) != null) throw new SemanticError(line);
    Type elem = type.semantMe();
    if (elem == null || elem == TypeVoid.getInstance()) throw new SemanticError(line);
    TypeArray arr = new TypeArray(id, elem);
    st.enter(id, arr, true);
    return arr;
  }
}
