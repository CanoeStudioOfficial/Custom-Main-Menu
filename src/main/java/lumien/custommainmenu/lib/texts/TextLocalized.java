package lumien.custommainmenu.lib.texts;

import net.minecraft.client.resources.I18n;

public class TextLocalized implements IText
{
	private final String key;

	public TextLocalized(String key)
	{
		this.key = key;
	}

	@Override
	public String get()
	{
		return I18n.format(key).replace("\\n", "\n");
	}

	public String getKey()
	{
		return key;
	}
}
