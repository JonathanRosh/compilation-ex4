package ir;

public class Ir
{
	private IrCommand head=null;
	private IrCommandList tail=null;

	public void AddIrCommand(IrCommand cmd)
	{
		if ((head == null) && (tail == null))
		{
			this.head = cmd;
		}
		else if ((head != null) && (tail == null))
		{
			this.tail = new IrCommandList(cmd,null);
		}
		else
		{
			IrCommandList it = tail;
			while ((it != null) && (it.tail != null))
			{
				it = it.tail;
			}
			it.tail = new IrCommandList(cmd,null);
		}
	}

	private static Ir instance = null;

	protected Ir() {}

	public static Ir getInstance()
	{
		if (instance == null)
		{
			instance = new Ir();
		}
		return instance;
	}
}