package lumien.custommainmenu.util;

import java.util.ArrayList;

import lumien.custommainmenu.lib.StringReplacer;
import lumien.custommainmenu.lib.texts.IText;
import lumien.custommainmenu.lib.texts.TextLocalized;
import net.minecraft.util.text.translation.I18n;

public class LogicUtil
{
	public static ArrayList<String> getTooltip(String tooltipString)
	{
		ArrayList<String> tooltip = new ArrayList<String>();

		String[] split = tooltipString.split("\n");

		for (String s : split)
		{
			tooltip.add(I18n.translateToLocal(StringReplacer.replacePlaceholders(s)));
		}

		return tooltip;
	}

	public static ArrayList<String> getTooltip(IText tooltipText)
	{
		if (tooltipText instanceof TextLocalized)
		{
			ArrayList<String> tooltip = new ArrayList<String>();
			for (String s : tooltipText.get().split("\n"))
			{
				tooltip.add(StringReplacer.replacePlaceholders(s));
			}
			return tooltip;
		}

		return getTooltip(tooltipText.get());
	}
}
