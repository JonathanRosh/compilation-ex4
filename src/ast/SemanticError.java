package ast;

public class SemanticError extends RuntimeException
{
	public final int line;

	public SemanticError(int line)
	{
		super("semantic error at line " + line);
		this.line = line;
	}
}
