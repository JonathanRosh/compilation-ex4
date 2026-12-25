package types;

public abstract class Type
{
	/******************************/
	/*  Every type has a name ... */
	/******************************/
	public String name;

	/*************/
	/* isClass() */
	/*************/
	public boolean isClass(){ return false;}

	/*************/
	/* isArray() */
	/*************/
	public boolean isArray(){ return false;}

	/*********************/
	/* src <: dst ?      */
	/* nil and fresh     */
	/* arrays are not    */
	/* covered here      */
	/*********************/
	public static boolean isSubtype(Type src, Type dst)
	{
		if (src == null || dst == null) return false;
		if (src == dst) return true;
		if (src.isClass() && dst.isClass())
		{
			for (TypeClass c = (TypeClass) src; c != null; c = c.father)
			{
				if (c == dst) return true;
			}
		}
		return false;
	}

	/***********************************************/
	/* Can a value of type src be stored in dst?   */
	/***********************************************/
	public static boolean canAssign(Type src, Type dst)
	{
		if (src == null || dst == null) return false;
		if (src instanceof TypeNil)
		{
			return dst.isClass() || dst.isArray();
		}
		if (src == TypeVoid.getInstance()) return false;
		if (isSubtype(src, dst)) return true;
		if (src.isArray() && dst.isArray())
		{
			TypeArray a = (TypeArray) src;
			TypeArray b = (TypeArray) dst;
			return a.fresh && a.elementType == b.elementType;
		}
		return false;
	}

	/********************************************************/
	/* Types that may be compared with the equality operator */
	/********************************************************/
	public static boolean comparable(Type a, Type b)
	{
		if (a == null || b == null) return false;
		if (a == TypeInt.getInstance() && b == TypeInt.getInstance()) return true;
		if (a == TypeString.getInstance() && b == TypeString.getInstance()) return true;
		if (a instanceof TypeNil && b instanceof TypeNil) return true;
		boolean aRef = a.isClass() || a.isArray() || a instanceof TypeNil;
		boolean bRef = b.isClass() || b.isArray() || b instanceof TypeNil;
		if (aRef && bRef) return canAssign(a, b) || canAssign(b, a);
		return false;
	}

	public static boolean sameParams(TypeList a, TypeList b)
	{
		while (a != null && b != null)
		{
			if (a.head != b.head) return false;
			a = a.tail;
			b = b.tail;
		}
		return a == null && b == null;
	}
}
