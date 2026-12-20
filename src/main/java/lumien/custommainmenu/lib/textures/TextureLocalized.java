package lumien.custommainmenu.lib.textures;

import java.io.IOException;
import java.io.InputStream;

import lumien.custommainmenu.CustomMainMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResource;
import net.minecraft.util.ResourceLocation;

public class TextureLocalized implements ITexture
{
	private static final String LANGUAGE_PLACEHOLDER = "#lang#";
	private static final String FALLBACK_LANGUAGE = "en_us";

	private final String template;

	private String resolvedLanguage;
	private ITexture resolvedTexture;

	public TextureLocalized(String template)
	{
		this.template = template;
	}

	@Override
	public void bind()
	{
		String language = getCurrentLanguageCode();

		if (resolvedTexture == null || !language.equals(resolvedLanguage))
		{
			resolvedLanguage = language;
			resolvedTexture = resolveTexture(language);
		}

		if (resolvedTexture != null)
		{
			resolvedTexture.bind();
		}
		else
		{
			CustomMainMenu.bindTransparent();
		}
	}

	private static String getCurrentLanguageCode()
	{
		try
		{
			String code = Minecraft.getMinecraft().getLanguageManager().getCurrentLanguage().getLanguageCode();
			if (code != null && !code.isEmpty())
			{
				return code.toLowerCase();
			}
		}
		catch (Exception e)
		{
			// Fall back to en_us below
		}

		return FALLBACK_LANGUAGE;
	}

	private ITexture resolveTexture(String language)
	{
		if (!template.contains(LANGUAGE_PLACEHOLDER))
		{
			return TextureCache.get(template);
		}

		String languagePath = template.replace(LANGUAGE_PLACEHOLDER, language);

		if (resourceExists(languagePath))
		{
			return TextureCache.get(languagePath);
		}

		if (!FALLBACK_LANGUAGE.equals(language))
		{
			return TextureCache.get(template.replace(LANGUAGE_PLACEHOLDER, FALLBACK_LANGUAGE));
		}

		return TextureCache.get(languagePath);
	}

	private static boolean resourceExists(String textureString)
	{
		if (textureString.startsWith("web:"))
		{
			return false;
		}

		try
		{
			IResource resource = Minecraft.getMinecraft().getResourceManager().getResource(new ResourceLocation(textureString));

			if (resource == null)
			{
				return false;
			}

			try (InputStream ignored = resource.getInputStream())
			{
				return true;
			}
		}
		catch (IOException e)
		{
			return false;
		}
		catch (RuntimeException e)
		{
			return false;
		}
	}
}
