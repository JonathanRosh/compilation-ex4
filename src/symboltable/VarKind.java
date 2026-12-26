package symboltable;

/**
 * Classification of a variable for later IR / codegen.
 * Indices are sequential 1-based within the relevant group
 * (globals / params-of-function / locals-of-function).
 * FIELD is recorded for class members but not indexed yet (ex4 prep).
 */
public enum VarKind {
  GLOBAL,
  PARAM,
  LOCAL,
  FIELD
}
