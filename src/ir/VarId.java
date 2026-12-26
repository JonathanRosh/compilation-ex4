package ir;

import java.util.Objects;

public final class VarId {
  public enum Kind {
    GLOBAL, LOCAL, TEMP
  }

  private int index;
  private Kind kind;
  private String sourceName;

  private VarId(int index, String sourceName, Kind Kind) {
    this.index = index;
    this.sourceName = sourceName;
    this.kind = Kind;
  }

  public static VarId global(int index, String name) {
    return new VarId(index, name, Kind.GLOBAL);
  }

  public static VarId local(int index, String name) {
    return new VarId(index, name, Kind.LOCAL);
  }

  public static VarId temp(int index) {
    return new VarId(index, null, Kind.TEMP);
  }

  public Kind kind() {
    return this.kind;
  }

  public int index() {
    return this.index;
  }

  public String sourceName() {
    return this.sourceName;
  }

  public boolean isTemp() {
    return this.kind == Kind.TEMP;
  }

  public boolean equals(Object other) {
    // Here we compare by kind + index, becuase the combination of both gives the
    // full identity of the variable.
    // We don't compare by name as well because it does not give us additional
    // information, (and might also be null).

    if (this == other)
      return true;

    if (other == null || getClass() != other.getClass())
      return false;

    VarId o = (VarId) other;
    return this.kind == o.kind() && this.index == o.index();
  }

  public int hashCode() {
    return Objects.hash(this.kind, this.index);
  }

  public String toString() {
    if (isTemp())
      return "Temp(" + index + ")";
    return sourceName + "[" + kind + "," + index + "]";

  }

}
