package lumien.custommainmenu.configuration;

import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Set;

import lumien.custommainmenu.gui.GuiCustom;
import lumien.custommainmenu.lib.textures.ITexture;

public class Config
{
	HashMap<String, GuiEntry> guis;

	public Config()
	{
		guis = new HashMap<String, GuiEntry>();
	}

	public void addGui(String name, GuiCustom gc)
	{
		GuiEntry entry = guis.get(name);

		if (entry == null)
		{
			entry = new GuiEntry();
			guis.put(name, entry);
		}
		
		int scale = gc.guiConfig.guiScale;

		if (scale == -1)
		{
			entry.standard = gc;
		}
		else if (scale == 0)
		{
			entry.auto = gc;
		}
		else if (scale == 1)
		{
			entry.small = gc;
		}
		else if (scale == 2)
		{
			entry.normal = gc;
		}
		else if (scale == 3)
		{
			entry.large = gc;
		}
	}

	public GuiCustom getGUI(String name)
	{
		GuiEntry entry = guis.get(name);
		return entry != null ? entry.getCurrentGUI() : null;
	}

	public void tick()
	{
		guis.values().forEach((ge) -> ge.getCurrentGUI().tick());
	}

	public Set<ITexture> collectTextures()
	{
		Set<ITexture> textures = Collections.newSetFromMap(new IdentityHashMap<ITexture, Boolean>());

		for (GuiEntry entry : guis.values())
		{
			collectGuiTextures(entry.standard, textures);
			collectGuiTextures(entry.auto, textures);
			collectGuiTextures(entry.small, textures);
			collectGuiTextures(entry.normal, textures);
			collectGuiTextures(entry.large, textures);
		}

		return textures;
	}

	private void collectGuiTextures(GuiCustom gui, Set<ITexture> textures)
	{
		if (gui != null && gui.guiConfig != null)
		{
			gui.guiConfig.collectTextures(textures);
		}
	}
}
