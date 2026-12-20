package lumien.custommainmenu.lib.textures;

public interface ITexture
{
	public void bind();

	default void release()
	{
	}

	default boolean isReleased()
	{
		return false;
	}

	default boolean isFailed()
	{
		return false;
	}
}
