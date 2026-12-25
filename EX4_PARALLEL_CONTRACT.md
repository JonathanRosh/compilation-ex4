# Ex4 parallel contract (frozen)

This file replaces a kickoff meeting. Read it, take your package, and start.
Do not change a signature in this file without writing the change here first.

Team:

- Amit: IR generation (`irMe`, `TEMP`, `IR`, `VarId`)
- Lev: CFG + generic chaotic-iteration engine
- Yonatan: uninitialized analysis, `Main`, tests, submission

Due: 7/1/2027 before 23:59.

---

## 0. Repo setup (whoever opens the repo first)

1. Download the official Ex4 skeleton from Moodle into `ex4/`.
2. Copy from `ex3/`: `jflex/`, `cup/`, `src/ast/`, `src/types/`, `src/symboltable/`, `external_jars/`, `manifest/`, `ids.txt`.
3. Keep **our** lexer, parser, and AST. The skeleton AST is partial; use it only as a reference for `irMe`.
4. Makefile must produce `ex4/ANALYZER` (no `.jar` suffix). Usage: `java -jar ANALYZER input.txt output.txt`.
5. If the skeleton already defines a class named in this contract, keep the skeleton class name and add the methods listed here. The **behavior** below is frozen; spelling of a skeleton class may follow the skeleton.

Git: one branch per package: `ex4-ir`, `ex4-cfg`, `ex4-dfa`. Merge only through these interfaces.

---

## 1. What the analyzer must do

Subset of L:

- global `int` declarations
- at most one `void main()`
- `int` locals
- `PrintInt`

Pipeline:

```text
parse -> semantMe() -> irMe() -> linear IR -> CFG -> chaotic iterations -> report
```

Output:

- lexical error: `ERROR`
- syntax / semantic error: `ERROR(line)` (same as Ex3)
- no used-before-set: `!OK`
- otherwise: source variable names, lexicographically sorted, one per line, no duplicates

Self-check expected files have **no trailing newline**:

- TEST_1 expected bytes: `g\ny`
- TEST_2 expected bytes: `!OK`

Write with `PrintWriter.print`, not `println`, unless you add a newline only between names.

Used-before-set means: a source variable is used, and on some path it was never assigned, or its most recent assignment used an uninitialized value. Assigning an uninitialized expression taints the destination. Temporaries carry taint; printed names are only high-level variables. The analysis is conservative: do not drop paths because a condition looks always true or always false.

Execution order:

- All global initializers run before `main`, in source order, including globals written after `main`.
- A local initializer runs when execution reaches that declaration.
- A local declared inside a loop is fresh on every iteration.

Identify variables by `(VarKind, varIndex)` from Ex3 annotations. Names are for output only. Fig. 4: global `x` and local `x` are different variables; the printed name is still `x`.

---

## 2. Frozen design decisions

1. Variable identity is `VarId` = kind + index/serial. Never key analysis state by name.
2. IR is three-address: every expression result lives in a `Temp`. Loads and stores are explicit.
3. `AstExp.irMe()` returns the `Temp` holding the value. Statements and declarations append commands and return nothing.
4. Program IR order: all global initializers / uninits in source order, then `main` if it exists.
5. Every declaration with no initializer emits `IrUninit`. That re-taints a loop-local on every iteration.
6. `and` / `or` evaluate both sides (conservative).
7. Comparisons produce 0/1 in a temp. `if` / `while` use `IrJumpIfEqToZero`.
8. CFG is instruction-level: one IR command = one node.
9. Analysis is forward may-uninitialized. State = set of `VarId`s that may be uninit. Merge = union.
10. At CFG entry every source variable and temp starts uninitialized.
11. Report a name only when a **source** `VarId` is **used** and is in the **in**-state of that node.
12. Collect names in a `TreeSet<String>`.
13. Success output is `!OK`. Ex3 success was `OK`; do not reuse that string.

---

## 3. Shared types

### 3.1 `VarId` (Amit owns the class; Lev and Yonatan only call it)

```java
public final class VarId {
    public enum Kind { GLOBAL, LOCAL, TEMP }

    public static VarId global(int index, String name);
    public static VarId local(int index, String name);
    public static VarId temp(int serial);

    public Kind kind();
    public int index();
    public boolean isTemp();
    public String sourceName();   // null for TEMP

    // equals/hashCode: Kind + index/serial. Name is ignored.
}
```

Mapping from Ex3 annotations:

- global decl/use: `VarId.global(varIndex, name)`
- local decl/use: `VarId.local(varIndex, name)`
- temp: `VarId.temp(temp.getSerialNumber())`

`varIndex` is the 1-based index already stored on `AstDecVar`, `AstVarSimple`, `AstExpVar`.

### 3.2 Temps (Amit)

Follow the skeleton:

- class representing a temporary
- `getFreshTEMP()` returns a never-before-used temp
- each temp has a unique serial number

### 3.3 IR commands (Amit owns the classes; Lev and Yonatan only call the query methods)

```java
public abstract class IrCommand {
    public abstract Set<VarId> uses();
    public abstract Set<VarId> defs();

    public abstract boolean isLabel();
    public abstract String labelName();          // valid iff isLabel()

    public abstract boolean isUnconditionalJump();
    public abstract boolean isConditionalJump();
    public abstract String jumpTarget();         // valid for both jump kinds
}

public final class IrProgram {
    public static void reset();
    public static void add(IrCommand c);
    public static List<IrCommand> commands();    // globals first, then main
}
```

If the skeleton uses `IRcommand` / `IR`, keep those names and add the query methods.

Required commands:

| Command                                    | Meaning                  | uses    | defs    |
| ------------------------------------------ | ------------------------ | ------- | ------- |
| `IrConstInt(Temp dst, int v)`              | `dst := v`               | empty   | `{dst}` |
| `IrLoad(Temp dst, VarId src)`              | `dst := x`               | `{src}` | `{dst}` |
| `IrStore(VarId dst, Temp src)`             | `x := dst`               | `{src}` | `{dst}` |
| `IrBinop(Temp dst, Temp a, Op op, Temp b)` | `dst := a op b`          | `{a,b}` | `{dst}` |
| `IrUninit(VarId x)`                        | decl with no initializer | empty   | `{x}`   |
| `IrPrintInt(Temp t)`                       | `PrintInt(t)`            | `{t}`   | empty   |
| `IrLabel(String L)`                        | label                    | empty   | empty   |
| `IrJump(String L)`                         | `goto L`                 | empty   | empty   |
| `IrJumpIfEqToZero(Temp t, String L)`       | `if t==0 goto L`         | `{t}`   | empty   |

`Op` covers `+ - * / < > = and or`. For this analysis every binop is the same: destination is uninit iff either operand is uninit.

Labels are unique strings, e.g. `L0`, `L1`, ...

### 3.4 CFG (Lev)

```java
public final class CfgNode {
    public int id();
    public IrCommand command();
    public List<CfgNode> successors();
    public List<CfgNode> predecessors();
}

public final class ControlFlowGraph {
    public static ControlFlowGraph build(List<IrCommand> commands);
    public CfgNode entry();
    public List<CfgNode> nodes();   // same order as the IR list
}
```

Edge rules:

- ordinary command or label: fall through to the next command, if any
- `IrJump`: only the node of the target label
- `IrJumpIfEqToZero`: target label **and** fall through, if any
- last command: no fall through
- `entry()` is the first command; empty program is allowed (no globals, no main)

### 3.5 Generic dataflow engine (Lev)

```java
public enum Direction { FORWARD, BACKWARD }

public interface DataflowAnalysis<S> {
    Direction direction();
    S boundary();                 // IN of entry for FORWARD
    S join(S a, S b);
    boolean equals(S a, S b);
    S transfer(CfgNode node, S in);
}

public final class ChaoticIterations {
    public static <S> Map<CfgNode, S> run(ControlFlowGraph cfg,
                                          DataflowAnalysis<S> analysis);
}
```

For this exercise only `FORWARD` is required. `run` returns the **in**-state of every node.

Worklist algorithm:

- IN[entry] = boundary; IN[other] = join identity (empty uninit-set)
- OUT[n] = transfer(n, IN[n])
- IN[n] = join of OUT[p] for predecessors p; entry also joins with boundary
- repeat until no IN changes

Ex5 liveness should be able to reuse this engine with `BACKWARD`. Implement `BACKWARD` if it is cheap; otherwise leave a stub and a comment.

### 3.6 Uninitialized analysis (Yonatan)

```java
public final class UninitState {
    public static UninitState allUninit(Set<VarId> universe);
    public static UninitState empty();
    public UninitState union(UninitState other);
    public boolean mayBeUninit(VarId v);
    public UninitState apply(IrCommand c);
    public boolean equalsState(UninitState other);
}

public final class UninitAnalysis implements DataflowAnalysis<UninitState> {
    public UninitAnalysis(ControlFlowGraph cfg);
    public Set<String> reportedNames(ControlFlowGraph cfg,
                                     Map<CfgNode, UninitState> inStates);
}
```

`universe` = every `VarId` that appears in any `uses()` or `defs()`.

Transfer `apply`:

- `IrUninit(x)`: add `x`
- command with a single def `d` that is an assignment (`IrConstInt`, `IrLoad`, `IrStore`, `IrBinop`):
  - if any used `VarId` may be uninit: add `d`
  - else: remove `d`
- `IrPrintInt`, labels, jumps: state unchanged

Reporting:

```text
for each node n:
  for each VarId v in n.command.uses():
    if !v.isTemp() && in[n].mayBeUninit(v):
      report v.sourceName()
```

---

## 4. IR lowering recipes (Amit)

After a successful `semantMe()`, call `ast.irMe()`.

### Expressions (`irMe` returns `Temp`)

- int literal `k`: `t = fresh; IrConstInt(t, k); return t`
- variable `x`: `t = fresh; IrLoad(t, VarId of x); return t`
- `(e)`: return `e.irMe()`
- `e1 op e2`: `a = e1.irMe(); b = e2.irMe(); t = fresh; IrBinop(t, a, op, b); return t`
- `PrintInt` is a statement, not an expression, in this subset

### Declarations

Global or local `int x;`:

- `IrUninit(VarId of x)`

Global or local `int x := e;`:

- `t = e.irMe(); IrStore(VarId of x, t)`

### Statements

- `x := e`: `t = e.irMe(); IrStore(VarId of x, t)`
- `PrintInt(e)`: `t = e.irMe(); IrPrintInt(t)`
- `if (c) { S }`:
  ```text
  t = c.irMe()
  IrJumpIfEqToZero(t, Lend)
  S.irMe()
  IrLabel(Lend)
  ```
- `if (c) { S1 } else { S2 }`:
  ```text
  t = c.irMe()
  IrJumpIfEqToZero(t, Lelse)
  S1.irMe()
  IrJump(Lend)
  IrLabel(Lelse)
  S2.irMe()
  IrLabel(Lend)
  ```
- `while (c) { S }`:
  ```text
  IrLabel(Lstart)
  t = c.irMe()
  IrJumpIfEqToZero(t, Lend)
  S.irMe()
  IrJump(Lstart)
  IrLabel(Lend)
  ```
- statement list: lower each statement in order
- `return` does not appear in this subset; ignore or emit a no-op if it shows up

### Program

Walk top-level declarations in source order:

- global var decl: lower it immediately
- `main`: remember the function node, do not lower it yet
- after the walk: lower `main` body

This implements “globals after `main` still initialize before `main` runs”.

---

## 5. Independent test fakes

Until integration, do not wait for the other packages.

### Amit tests IR alone

Print `IrProgram.commands()` for PDF Figures 1–5. Check:

- globals appear before `main`
- every used variable is a `VarId` with the Ex3 index
- shadowing in Fig. 4: two different `VarId`s both named `x`
- `int x;` emits `IrUninit`
- `if` / `while` labels match the recipes

### Lev tests CFG + engine alone

Hand-write IR lists:

- straight line
- if without else
- if-else
- while
- nested while
- jump to a label that is not the next command

For the engine, use a dummy analysis: state = set of integers, transfer adds the node id, join = union. On a diamond CFG the join node must contain ids from both branches.

### Yonatan tests analysis alone

Hand-build CFGs for PDF Figures 1–5 and the extra cases in section 6. Expected outputs are in the PDF.

---

## 6. Extra tests Yonatan owns

Must pass, in addition to the PDF figures and the two self-check tests:

1. Global declared after `main` still has its initializer analyzed/executed before the program ends. Example: `int a; void main() {} int b := a;` → `a`. A use of a global before its declaration remains an Ex3 semantic error.
2. Fig. 4 shadowing → `x`
3. Loop local:
   ```c
   void main() {
       int y := 1;
       while (y > 0) {
           int x;
           PrintInt(x);
           x := 1;
           y := y - 1;
       }
   }
   ```
   → `x`
4. Initializer taint: Fig. 2
5. Unused uninitialized local is **not** reported
6. No `main`, only `int g;` → `!OK`
7. No `main`, `int g; int h := g;` → `g`
8. Ex3 lexical / syntax / semantic errors still print `ERROR` / `ERROR(line)`
9. Fig. 3 with `int y := 10;` still reports `x` and `g` (loop body may be skipped; do not infer feasibility). `y` is initialized, so `y` is not reported.

---

## 7. Integration order (async, no meeting)

1. Amit pushes IR printer output for Figures 1–5.
2. Lev builds CFG from Amit’s IR lists and dumps nodes/edges.
3. Yonatan runs analysis on Lev’s CFGs and matches the PDF.
4. Yonatan wires `Main`: Ex3 error path, then IR → CFG → analysis → output.
5. Run local tests, then `self-check.py` on `nova`.

If a signature is blocking you, code against the fake in section 5 and keep going.

---

## 8. `Main` sketch (Yonatan)

Keep Ex3 error handling. On successful `semantMe()`:

```text
IrProgram.reset();
TEMP reset / fresh counters reset;
ast.irMe();
cfg = ControlFlowGraph.build(IrProgram.commands());
analysis = new UninitAnalysis(cfg);
in = ChaoticIterations.run(cfg, analysis);
names = analysis.reportedNames(cfg, in);
if names is empty: write "!OK"
else: write names one per line, no trailing newline after the last name
```

On any Ex3-style failure, write the Ex3 error string and do not run analysis.
