package lumien.custommainmenu.lib;

import java.lang.reflect.Field;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import lumien.custommainmenu.CustomMainMenu;
import lumien.custommainmenu.gui.GuiCustom;
import lumien.custommainmenu.util.ServerStatusCache;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.ForgeVersion;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;

public class StringReplacer
{
	static final String TIME_FORMAT = "HH:mm";
	static final SimpleDateFormat timeFormat = new SimpleDateFormat(TIME_FORMAT);

	private static final Pattern ELEMENT_PLACEHOLDER_PATTERN = Pattern.compile("#element_(pos_x|pos_y|width|height):([^#]+)#");
	private static final Pattern MOD_VERSION_PLACEHOLDER_PATTERN = Pattern.compile("#modversion:([^#]+)#");
	private static final Pattern SERVER_STATUS_PLACEHOLDER_PATTERN = Pattern.compile("#serverstatus:([^#]+)#");

	static Field mcpversionField;
	static Field mcversionField;
	
	public static String mcpversion;
	public static String mcversion;

	static
	{
		try
		{
			mcpversionField = Loader.class.getDeclaredField("mcpversion");
			mcpversionField.setAccessible(true);
			mcpversion = (String) mcpversionField.get(null);
			
			mcversionField = ForgeVersion.class.getDeclaredField("mcVersion");
			mcversion = (String) mcversionField.get(null);
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}

	public static String replacePlaceholders(String source)
	{
		int tModCount = Loader.instance().getModList().size();
		int aModCount = Loader.instance().getActiveModList().size();
		Calendar calendar = Calendar.getInstance();

		String clock = timeFormat.format(calendar.getTime());

		DateFormat formatter = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault());

		String date = formatter.format(new Date());

		String replaced = source.replace("#date#", date).replace("#time#", clock).replace("#mcversion#", mcversion).replace("#fmlversion#", Loader.instance().getFMLVersionString()).replace("#mcpversion#", mcpversion).replace("#modsloaded#", tModCount + "").replace("#modsactive#", aModCount + "").replace("#forgeversion#", ForgeVersion.getVersion()).replace("#modloadername#", "Forge").replace("#packversion#", getPackVersion()).replace("#username#", Minecraft.getMinecraft().getSession().getUsername());

		replaced = replaceModVersionPlaceholders(replaced);
		replaced = replaceElementPlaceholders(replaced);
		replaced = replaceServerStatusPlaceholders(replaced);

		return replaced;
	}

	private static String replaceServerStatusPlaceholders(String source)
	{
		if (!source.contains("#serverstatus:"))
		{
			return source;
		}

		Matcher matcher = SERVER_STATUS_PLACEHOLDER_PATTERN.matcher(source);
		StringBuffer buffer = new StringBuffer();

		while (matcher.find())
		{
			String status = ServerStatusCache.getStatus(matcher.group(1));
			matcher.appendReplacement(buffer, Matcher.quoteReplacement(status));
		}

		matcher.appendTail(buffer);
		return buffer.toString();
	}

	private static String getPackVersion()
	{
		try
		{
			Minecraft minecraft = Minecraft.getMinecraft();

			if (minecraft != null && minecraft.currentScreen instanceof GuiCustom)
			{
				GuiCustom screen = (GuiCustom) minecraft.currentScreen;

				if (screen.guiConfig != null && screen.guiConfig.packVersion != null)
				{
					return screen.guiConfig.packVersion;
				}
			}

			if (CustomMainMenu.INSTANCE != null && CustomMainMenu.INSTANCE.config != null)
			{
				GuiCustom mainMenu = CustomMainMenu.INSTANCE.config.getGUI("mainmenu");

				if (mainMenu != null && mainMenu.guiConfig != null && mainMenu.guiConfig.packVersion != null)
				{
					return mainMenu.guiConfig.packVersion;
				}
			}
		}
		catch (Exception e)
		{
			// Ignore and fall back to unknown
		}

		return "unknown";
	}

	private static String replaceModVersionPlaceholders(String source)
	{
		if (!source.contains("#modversion:"))
		{
			return source;
		}

		Matcher matcher = MOD_VERSION_PLACEHOLDER_PATTERN.matcher(source);
		StringBuffer buffer = new StringBuffer();

		while (matcher.find())
		{
			String modId = matcher.group(1);
			ModContainer mod = Loader.instance().getIndexedModList().get(modId);
			String replacement = mod != null ? mod.getVersion() : matcher.group(0);
			matcher.appendReplacement(buffer, Matcher.quoteReplacement(replacement));
		}

		matcher.appendTail(buffer);
		return buffer.toString();
	}

	private static String replaceElementPlaceholders(String source)
	{
		if (!source.contains("#element_"))
		{
			return source;
		}

		Minecraft minecraft = Minecraft.getMinecraft();
		GuiCustom screen = minecraft != null && minecraft.currentScreen instanceof GuiCustom ? (GuiCustom) minecraft.currentScreen : null;

		if (screen == null)
		{
			return source;
		}

		Matcher matcher = ELEMENT_PLACEHOLDER_PATTERN.matcher(source);
		StringBuffer buffer = new StringBuffer();

		while (matcher.find())
		{
			String type = matcher.group(1);
			String identifier = matcher.group(2);
			String value = screen.getElementPlaceholderValue(identifier, type);
			matcher.appendReplacement(buffer, Matcher.quoteReplacement(value != null ? value : matcher.group(0)));
		}

		matcher.appendTail(buffer);
		return buffer.toString();
	}
}
