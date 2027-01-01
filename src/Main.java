import ast.*;
import cfg.ControlFlowGraph;
import dfa.ChaoticIterations;
import dfa.UninitAnalysis;
import dfa.UninitState;
import ir.Ir;
import java.io.*;
import java.util.Map;
import java.util.Set;
import cfg.CfgNode;

public class Main {
  static public void main(String argv[]) {
    String inputFileName = argv[0];
    String outputFileName = argv[1];

    try {
      SymbolTableReset();
      PrintWriter fileWriter = new PrintWriter(outputFileName);
      Lexer l = new Lexer(new FileReader(inputFileName));
      Parser p = new Parser(l);

      AstProg ast = null;
      String result = null;
      try {
        ast = (AstProg) p.parse().value;
        ast.semantMe();
        result = analyze(ast);
      } catch (SemanticError e) {
        result = "ERROR(" + e.line + ")";
      } catch (Lexer.LexicalError e) {
        result = "ERROR";
      } catch (Exception e) {
        SemanticError sem = semanticCause(e);
        if (sem != null) {
          result = "ERROR(" + sem.line + ")";
        } else if (lexicalCause(e)) {
          result = "ERROR";
        } else if (p.errorLine != -1) {
          result = "ERROR(" + p.errorLine + ")";
        } else {
          e.printStackTrace();
          result = "ERROR";
        }
      }

      fileWriter.print(result);
      fileWriter.close();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  private static String analyze(AstProg ast) {
    Ir.reset();
    ast.irMe();
    ControlFlowGraph cfg = ControlFlowGraph.build(Ir.commands());
    UninitAnalysis analysis = new UninitAnalysis(cfg);
    Map<CfgNode, UninitState> in = ChaoticIterations.run(cfg, analysis);
    Set<String> names = analysis.reportedNames(cfg, in);
    return format(names);
  }

  private static String format(Set<String> names) {
    if (names == null || names.isEmpty()) return "!OK";
    StringBuilder sb = new StringBuilder();
    boolean first = true;
    for (String name : names) {
      if (!first) sb.append('\n');
      sb.append(name);
      first = false;
    }
    return sb.toString();
  }

  private static void SymbolTableReset() {
    symboltable.SymbolTable.reset();
  }

  private static SemanticError semanticCause(Throwable e) {
    while (e != null) {
      if (e instanceof SemanticError) return (SemanticError) e;
      e = e.getCause();
    }
    return null;
  }

  private static boolean lexicalCause(Throwable e) {
    while (e != null) {
      if (e instanceof Lexer.LexicalError) return true;
      e = e.getCause();
    }
    return false;
  }
}
