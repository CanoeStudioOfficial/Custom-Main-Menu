package lumien.custommainmenu.configuration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import lumien.custommainmenu.CustomMainMenu;
import lumien.custommainmenu.gui.GuiCustom;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;

public class ConfigurationLoader
{
	Config config;

	public ConfigurationLoader(Config config)
	{
		this.config = config;
	}

	public void load() throws Exception
	{
		JsonParser jsonParser = new JsonParser();

		File configFolder = new File(CustomMainMenu.INSTANCE.configFolder, "CustomMainMenu");
		if (!configFolder.exists())
		{
			configFolder.mkdir();
		}

		File mainmenuConfig = new File(configFolder, "mainmenu.json");
		if (!mainmenuConfig.exists())
		{
			InputStream resource = getClass().getResourceAsStream("/assets/custommainmenu/mainmenu_default.json");
			if (resource == null)
			{
				resource = getClass().getResourceAsStream("/custommainmenu/mainmenu_default.json");
			}
			try (InputStream input = resource)
			{
				if (input != null)
				{
					// 资源本身为 UTF-8，按字节原样复制即可保持 UTF-8 编码
					Files.copy(input, mainmenuConfig.toPath(), StandardCopyOption.REPLACE_EXISTING);
				}
			}
			catch (IOException e)
			{
				e.printStackTrace();
			}
		}

		File[] jsonFiles = configFolder.listFiles();

		
		// Preload Main Menu so that other menus can rely on it
		
		for (File guiFile : jsonFiles)
		{
			if (guiFile.getName().equals("mainmenu.json"))
			{
				GuiConfig guiConfig = new GuiConfig();
				String name = guiFile.getName().replace(".json", "");

				JsonReader reader = null;
				try
				{
					reader = new JsonReader(Files.newBufferedReader(guiFile.toPath(), StandardCharsets.UTF_8));
				}
				catch (IOException e)
				{
					e.printStackTrace();
				}
				try
				{
					JsonElement jsonElement = jsonParser.parse(reader);
					JsonObject jsonObject = jsonElement.getAsJsonObject();

					guiConfig.load(name, jsonObject);
				}
				catch (Exception e)
				{
					try
					{
						reader.close();
					}
					catch (IOException io)
					{
						io.printStackTrace();
					}
					throw e;
				}

				try
				{
					reader.close();
				}
				catch (IOException io)
				{
					io.printStackTrace();
				}

				this.config.addGui(guiConfig.name, new GuiCustom(guiConfig));
			}
		}

		for (File guiFile : jsonFiles)
		{
			if (!guiFile.getName().equals("mainmenu.json") && guiFile.getName().endsWith(".json"))
			{
				GuiConfig guiConfig = new GuiConfig();
				String name = guiFile.getName().replace(".json", "");

				JsonReader reader = null;
				try
				{
					reader = new JsonReader(Files.newBufferedReader(guiFile.toPath(), StandardCharsets.UTF_8));
				}
				catch (IOException e)
				{
					e.printStackTrace();
				}
				try
				{
					JsonElement jsonElement = jsonParser.parse(reader);
					JsonObject jsonObject = jsonElement.getAsJsonObject();

					guiConfig.load(name, jsonObject);
				}
				catch (Exception e)
				{
					try
					{
						reader.close();
					}
					catch (IOException io)
					{
						io.printStackTrace();
					}
					throw e;
				}

				try
				{
					reader.close();
				}
				catch (IOException io)
				{
					io.printStackTrace();
				}

				this.config.addGui(guiConfig.name, new GuiCustom(guiConfig));
			}
		}
	}
}
