package lumien.custommainmenu.lib.textures;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

import org.lwjgl.opengl.GL11;

import net.ellerton.japng.Png;
import net.ellerton.japng.argb8888.Argb8888Bitmap;
import net.ellerton.japng.argb8888.Argb8888BitmapSequence;
import net.ellerton.japng.argb8888.Argb8888BitmapSequence.Frame;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.util.ResourceLocation;

public class TextureApng implements ITexture
{
	ResourceLocation rl;
	private final String cacheKey;

	int[] frameTextureIds;
	int[] frameDelays;
	int frameCount;

	int currentFrame;

	boolean loaded;
	boolean errored;
	private volatile boolean released;

	long lastTimeStamp;
	int currentFrameDelay;

	public TextureApng(String textureString, String cacheKey)
	{
		rl = new ResourceLocation(textureString);
		this.cacheKey = cacheKey;
		errored = false;
	}

	@Override
	public void bind()
	{
		if (released)
		{
			GlStateManager.bindTexture(TextureUtil.MISSING_TEXTURE.getGlTextureId());
			return;
		}

		if (!loaded)
		{
			load();
			loaded = true;
		}

		if (errored || frameTextureIds == null || frameCount <= 0)
		{
			GlStateManager.bindTexture(TextureUtil.MISSING_TEXTURE.getGlTextureId());
			return;
		}

		while (System.currentTimeMillis() - lastTimeStamp >= currentFrameDelay)
		{
			currentFrame++;
			if (currentFrame >= frameCount)
			{
				currentFrame = 0;
			}

			this.lastTimeStamp += currentFrameDelay;
			this.currentFrameDelay = Math.max(1, frameDelays[currentFrame]);
		}

		GlStateManager.bindTexture(frameTextureIds[currentFrame]);
	}

	private void load()
	{
		try (InputStream inputStream = Minecraft.getMinecraft().getResourceManager().getResource(rl).getInputStream())
		{
			Argb8888BitmapSequence pngContainer = Png.readArgb8888BitmapSequence(inputStream);
			List<Frame> frames = pngContainer.getAnimationFrames();
			frameCount = frames.size();

			if (frameCount <= 0)
			{
				errored = true;
				return;
			}

			frameTextureIds = new int[frameCount];
			Arrays.fill(frameTextureIds, -1);
			frameDelays = new int[frameCount];

			BufferedImage canvas = new BufferedImage(pngContainer.defaultImage.width, pngContainer.defaultImage.height, BufferedImage.TYPE_INT_ARGB);
			Graphics2D graphics = canvas.createGraphics();
			graphics.setBackground(new Color(0, 0, 0, 0));

			BufferedImage frameBackup = new BufferedImage(pngContainer.defaultImage.width, pngContainer.defaultImage.height, BufferedImage.TYPE_INT_ARGB);
			Graphics2D graphicsBackup = frameBackup.createGraphics();
			graphicsBackup.setBackground(new Color(0, 0, 0, 0));

			try
			{
				for (int i = 0; i < frameCount; i++)
				{
					Frame f = frames.get(i);

					switch (f.control.blendOp)
					{
						case 0:
							graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC));
							break;
						case 1:
							graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER));
							break;
					}

					Argb8888Bitmap bitmap = f.bitmap;

					BufferedImage buffered = new BufferedImage(bitmap.width, bitmap.height, BufferedImage.TYPE_INT_ARGB);
					buffered.setRGB(0, 0, bitmap.width, bitmap.height, bitmap.getPixelArray(), 0, bitmap.width);

					graphicsBackup.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
					graphicsBackup.drawImage(canvas, 0, 0, canvas.getWidth(), canvas.getHeight(), null);

					graphics.drawImage(buffered, f.control.xOffset, f.control.yOffset, f.control.xOffset + f.control.width, f.control.yOffset + f.control.height, 0, 0, buffered.getWidth(), buffered.getHeight(), null);

					frameTextureIds[i] = TextureUtil.uploadTextureImageAllocate(GL11.glGenTextures(), canvas, true, false);

					float numerator = f.control.delayNumerator;
					float denominator = f.control.delayDenominator > 0 ? f.control.delayDenominator : 100;
					frameDelays[i] = Math.max(1, (int) ((numerator / denominator) * 1000));

					switch (f.control.disposeOp)
					{
						case 0:
							break;
						case 1:
							graphics.clearRect(f.control.xOffset, f.control.yOffset, f.control.width, f.control.height);
							break;
						case 2:
							graphics.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
							graphics.drawImage(frameBackup, 0, 0, canvas.getWidth(), canvas.getHeight(), null);
							break;
					}
				}
			}
			finally
			{
				graphics.dispose();
				graphicsBackup.dispose();
			}

			currentFrame = 0;
			currentFrameDelay = frameDelays[0];
			this.lastTimeStamp = System.currentTimeMillis();
		}
		catch (Exception e)
		{
			e.printStackTrace();
			errored = true;
			releaseFrames();
			TextureCache.markFailed(cacheKey, this);
		}
	}

	@Override
	public void release()
	{
		released = true;
		releaseFrames();
	}

	@Override
	public boolean isReleased()
	{
		return released;
	}

	@Override
	public boolean isFailed()
	{
		return errored;
	}

	private void releaseFrames()
	{
		if (frameTextureIds != null)
		{
			for (int id : frameTextureIds)
			{
				if (id != -1)
				{
					GL11.glDeleteTextures(id);
				}
			}
		}
		frameTextureIds = null;
		frameDelays = null;
		frameCount = 0;
		loaded = false;
	}
}
