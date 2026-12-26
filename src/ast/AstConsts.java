package ast;

/** Helpers for constant-expression checks required by L semantics. */
public final class AstConsts {
  private AstConsts() {
  }

  public static Integer asInt(AstExp e) {
    if (e == null)
      return null;
    if (e instanceof AstExpInt)
      return ((AstExpInt) e).value;
    if (e instanceof AstExpExpr)
      return asInt(((AstExpExpr) e).exp);
    return null;
  }
}
