package lumien.custommainmenu.handler;

import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import lumien.custommainmenu.lib.textures.TextureURL;

public class LoadTextureURL extends Thread
{
	TextureURL texture;

	public LoadTextureURL(TextureURL texture)
	{
		this.texture = texture;
		
		this.setDaemon(true);
	}

	@Override
	public void run()
	{
		BufferedImage bi = null;
		try
		{
			if (texture.getURL() != null)
			{
				bi = ImageIO.read(texture.getURL());
			}
		}
		catch (Exception e)
		{
			
		}

		if (bi != null)
		{
			texture.finishLoading(bi);
		}
		else
		{
			texture.markFailed();
		}
	}
}
