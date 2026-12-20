package lumien.custommainmenu.util;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.Display;

import lumien.custommainmenu.CustomMainMenu;
import lumien.custommainmenu.configuration.GuiConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResource;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class WindowCustomizer
{
	private static String appliedTitle;
	private static String appliedIcon16;
	private static String appliedIcon32;
	private static String appliedIcon48;
	private static String appliedIcon64;
	private static String appliedIcon128;

	private WindowCustomizer()
	{
	}

	public static void apply(GuiConfig config)
	{
		if (config == null || !Display.isCreated())
		{
			return;
		}

		String title = config.windowTitle;
		String icon16 = config.windowIcon16;
		String icon32 = config.windowIcon32;
		String icon48 = config.windowIcon48;
		String icon64 = config.windowIcon64;
		String icon128 = config.windowIcon128;

		boolean titleChanged = title != null && !title.equals(appliedTitle);
		boolean iconsChanged = (icon16 != null && !icon16.equals(appliedIcon16))
				|| (icon32 != null && !icon32.equals(appliedIcon32))
				|| (icon48 != null && !icon48.equals(appliedIcon48))
				|| (icon64 != null && !icon64.equals(appliedIcon64))
				|| (icon128 != null && !icon128.equals(appliedIcon128));

		if (!titleChanged && !iconsChanged)
		{
			return;
		}

		try
		{
			if (titleChanged)
			{
				Display.setTitle(title);
				appliedTitle = title;
			}

			if (iconsChanged)
			{
				List<ByteBuffer> icons = new ArrayList<ByteBuffer>();

				addIcon(icons, icon16);
				addIcon(icons, icon32);
				addIcon(icons, icon48);
				addIcon(icons, icon64);
				addIcon(icons, icon128);

				if (!icons.isEmpty())
				{
					Display.setIcon(icons.toArray(new ByteBuffer[icons.size()]));
					appliedIcon16 = icon16;
					appliedIcon32 = icon32;
					appliedIcon48 = icon48;
					appliedIcon64 = icon64;
					appliedIcon128 = icon128;
				}
			}
		}
		catch (Exception e)
		{
			CustomMainMenu.INSTANCE.logger.warn("Unable to apply window customization", e);
			appliedTitle = title;
			appliedIcon16 = icon16;
			appliedIcon32 = icon32;
			appliedIcon48 = icon48;
			appliedIcon64 = icon64;
			appliedIcon128 = icon128;
		}
	}

	private static void addIcon(List<ByteBuffer> icons, String location) throws IOException
	{
		if (location != null)
		{
			icons.add(loadIcon(location));
		}
	}

	private static ByteBuffer loadIcon(String location) throws IOException
	{
		Minecraft mc = Minecraft.getMinecraft();
		IResource resource = mc.getResourceManager().getResource(new ResourceLocation(location));

		try (InputStream inputStream = resource.getInputStream())
		{
			BufferedImage image = ImageIO.read(inputStream);

			if (image == null)
			{
				throw new IOException("Unsupported icon image: " + location);
			}

			int width = image.getWidth();
			int height = image.getHeight();
			int[] pixels = new int[width * height];
			image.getRGB(0, 0, width, height, pixels, 0, width);

			ByteBuffer buffer = BufferUtils.createByteBuffer(pixels.length * 4);

			for (int pixel : pixels)
			{
				buffer.put((byte) ((pixel >> 16) & 0xFF));
				buffer.put((byte) ((pixel >> 8) & 0xFF));
				buffer.put((byte) (pixel & 0xFF));
				buffer.put((byte) ((pixel >> 24) & 0xFF));
			}

			buffer.flip();
			return buffer;
		}
	}
}
