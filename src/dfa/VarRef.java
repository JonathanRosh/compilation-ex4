package dfa;

import symboltable.VarKind;

/** Unique variable identity for the uninitialized analysis. Names are for output only. */
public final class VarRef {
  public final VarKind kind;
  public final int index;
  public final String name;
  public final boolean temp;

  private VarRef(VarKind kind, int index, String name, boolean temp) {
    this.kind = kind;
    this.index = index;
    this.name = name;
    this.temp = temp;
  }

  public static VarRef source(VarKind kind, int index, String name) {
    return new VarRef(kind, index, name, false);
  }

  public static VarRef temp(int serial) {
    return new VarRef(null, serial, null, true);
  }

  public boolean isTemp() {
    return temp;
  }

  public String sourceName() {
    return name;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof VarRef)) return false;
    VarRef other = (VarRef) o;
    return temp == other.temp && index == other.index && kind == other.kind;
  }

  @Override
  public int hashCode() {
    int k = (kind == null) ? 0 : kind.hashCode();
    return (temp ? 1 : 0) * 31 + index * 17 + k;
  }
}
