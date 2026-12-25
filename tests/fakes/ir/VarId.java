package ir;

/** Test fake of Amit's VarId. Not part of the submitted analyzer packages. */
public final class VarId {
  public enum Kind { GLOBAL, LOCAL, TEMP }

  private final Kind kind;
  private final int index;
  private final String name;

  private VarId(Kind kind, int index, String name) {
    this.kind = kind;
    this.index = index;
    this.name = name;
  }

  public static VarId global(int index, String name) {
    return new VarId(Kind.GLOBAL, index, name);
  }

  public static VarId local(int index, String name) {
    return new VarId(Kind.LOCAL, index, name);
  }

  public static VarId temp(int serial) {
    return new VarId(Kind.TEMP, serial, null);
  }

  public Kind kind() { return kind; }
  public int index() { return index; }
  public boolean isTemp() { return kind == Kind.TEMP; }
  public String sourceName() { return name; }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof VarId)) return false;
    VarId other = (VarId) o;
    return kind == other.kind && index == other.index;
  }

  @Override
  public int hashCode() {
    return kind.hashCode() * 31 + index;
  }
}
