package lumien.custommainmenu.lib.textures;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;

import lumien.custommainmenu.CustomMainMenu;
import lumien.custommainmenu.handler.LoadTextureURL;
import lumien.custommainmenu.lib.StringReplacer;

import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.Level;
import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureUtil;

public class TextureURL implements ITexture
{
	URL url;
	volatile int textureID;
	private volatile BufferedImage bi;
	private final String cacheKey;
	private volatile boolean released;
	private volatile boolean failed;

	public TextureURL(String url, String cacheKey)
	{
		this.textureID = -1;
		this.cacheKey = cacheKey;
		try
		{
			this.url = new URL(StringReplacer.replacePlaceholders(url));
		}
		catch (MalformedURLException e)
		{
			CustomMainMenu.INSTANCE.logger.log(Level.ERROR, "Invalid URL: " + url);
			e.printStackTrace();
			failed = true;
			return;
		}

		new LoadTextureURL(this).start();
	}

	@Override
	public void bind()
	{
		if (released)
		{
			CustomMainMenu.bindTransparent();
			return;
		}

		if (this.textureID != -1)
		{
			GlStateManager.bindTexture(this.textureID);
		}
		else
		{
			BufferedImage image = bi;
			if (image != null)
			{
				synchronized (this)
				{
					if (this.textureID == -1 && !released)
					{
						setTextureID(TextureUtil.uploadTextureImageAllocate(GL11.glGenTextures(), image, true, false));
						bi = null;
					}
				}
				if (this.textureID != -1)
				{
					GlStateManager.bindTexture(this.textureID);
					return;
				}
			}
			CustomMainMenu.bindTransparent();
		}
	}

	@Override
	public void release()
	{
		synchronized (this)
		{
			released = true;
			bi = null;
			if (textureID != -1)
			{
				GL11.glDeleteTextures(textureID);
				textureID = -1;
			}
		}
	}

	@Override
	public boolean isReleased()
	{
		return released;
	}

	@Override
	public boolean isFailed()
	{
		return failed;
	}

	public void finishLoading(BufferedImage bi)
	{
		if (released)
		{
			return;
		}

		this.bi = bi;
	}

	public void markFailed()
	{
		failed = true;
		TextureCache.markFailed(cacheKey, this);
	}

	public URL getURL()
	{
		return url;
	}

	public void setTextureID(int textureID)
	{
		this.textureID = textureID;
	}

}
