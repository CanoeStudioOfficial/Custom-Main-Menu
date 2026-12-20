package lumien.custommainmenu.lib.textures;

import java.lang.ref.SoftReference;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import lumien.custommainmenu.CustomMainMenu;

public final class TextureCache
{
	private static final Map<String, SoftReference<ITexture>> CACHE = new HashMap<String, SoftReference<ITexture>>();
	private static final Set<String> FAILED = new HashSet<String>();

	private static final ITexture MISSING = new ITexture()
	{
		@Override
		public void bind()
		{
			CustomMainMenu.bindTransparent();
		}
	};

	private TextureCache()
	{
	}

	public static synchronized ITexture get(String textureString)
	{
		if (FAILED.contains(textureString))
		{
			return MISSING;
		}

		SoftReference<ITexture> reference = CACHE.get(textureString);
		ITexture cached = reference != null ? reference.get() : null;

		if (cached != null && !cached.isReleased())
		{
			if (cached.isFailed())
			{
				FAILED.add(textureString);
				CACHE.remove(textureString);
				return MISSING;
			}
			return cached;
		}

		ITexture created = create(textureString);
		if (created.isFailed())
		{
			FAILED.add(textureString);
			return MISSING;
		}

		CACHE.put(textureString, new SoftReference<ITexture>(created));

		if (CACHE.size() > 64)
		{
			prune();
		}

		return created;
	}

	public static synchronized void markFailed(String textureString, ITexture texture)
	{
		SoftReference<ITexture> reference = CACHE.get(textureString);
		if (reference != null && reference.get() == texture)
		{
			FAILED.add(textureString);
			CACHE.remove(textureString);
		}
	}

	public static synchronized void clear()
	{
		CACHE.clear();
		FAILED.clear();
	}

	private static void prune()
	{
		Iterator<Map.Entry<String, SoftReference<ITexture>>> iterator = CACHE.entrySet().iterator();
		while (iterator.hasNext())
		{
			ITexture texture = iterator.next().getValue().get();
			if (texture == null || texture.isReleased())
			{
				iterator.remove();
			}
		}
	}

	private static ITexture create(String textureString)
	{
		if (textureString.startsWith("lang:"))
		{
			return new TextureLocalized(textureString.substring(5));
		}
		else if (textureString.startsWith("web:"))
		{
			return new TextureURL(textureString.substring(4, textureString.length()), textureString);
		}
		else if (textureString.endsWith("apng"))
		{
			return new TextureApng(textureString, textureString);
		}
		else
		{
			return new TextureResourceLocation(textureString);
		}
	}
}
