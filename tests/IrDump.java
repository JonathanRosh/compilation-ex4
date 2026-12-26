import ast.AstProg;
import ir.*;
import java.io.FileReader;

public class IrDump {
  public static void main(String[] args) throws Exception {
    AstProg ast = (AstProg) new Parser(new Lexer(new FileReader(args[0]))).parse().value;
    ast.semantMe();
    Ir.reset();
    ast.irMe();
    System.out.println("===== IR =====");
    for (IrCommand c : Ir.getInstance().commands()) {
      System.out.println(c);
    }
  }
}
