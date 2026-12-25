package types;

public class TypeArray extends Type
{
	public Type elementType;

	/* True for the type of a `new T[e]` expression, which is compatible
	   with any named array type whose element type is T. */
	public boolean fresh;

	public TypeArray(String name, Type elementType)
	{
		this.name = name;
		this.elementType = elementType;
		this.fresh = false;
	}

	public static TypeArray fresh(Type elementType)
	{
		String ename = elementType != null && elementType.name != null ? elementType.name : "?";
		TypeArray t = new TypeArray(ename + "[]", elementType);
		t.fresh = true;
		return t;
	}

	@Override
	public boolean isArray() { return true; }
}
