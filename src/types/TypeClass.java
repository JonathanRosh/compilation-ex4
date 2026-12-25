package types;

public class TypeClass extends Type
{
	/*********************************************************************/
	/* If this class does not extend a father class this should be null  */
	/*********************************************************************/
	public TypeClass father;

	/**************************************************/
	/* Gather up all data members in one place        */
	/* Note that data members coming from the AST are */
	/* packed together with the class methods         */
	/**************************************************/
	public TypeList dataMembers;
	
	/****************/
	/* CTROR(S) ... */
	/****************/
	public TypeClassVarDecList members;
	private TypeClassVarDecList membersTail;

	public TypeClass(TypeClass father, String name, TypeList dataMembers)
	{
		this.name = name;
		this.father = father;
		this.dataMembers = dataMembers;
	}

	@Override
	public boolean isClass() { return true; }

	public void addMember(String memberName, Type t)
	{
		TypeClassVarDecList node = new TypeClassVarDecList(new TypeClassVarDec(t, memberName), null);
		if (members == null)
		{
			members = node;
			membersTail = node;
		}
		else
		{
			membersTail.tail = node;
			membersTail = node;
		}
	}

	/****************************************************/
	/* Closest definition of name in this class or an   */
	/* ancestor. Null when the member does not exist.   */
	/****************************************************/
	public Type findMemberType(String memberName)
	{
		for (TypeClass c = this; c != null; c = c.father)
		{
			for (TypeClassVarDecList it = c.members; it != null; it = it.tail)
			{
				if (memberName.equals(it.head.name)) return it.head.t;
			}
		}
		return null;
	}
}
