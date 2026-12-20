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

		boolean titleChanged = title != null && !title.equals(appliedTitle);
		boolean icon16Changed = icon16 != null && !icon16.equals(appliedIcon16);
		boolean icon32Changed = icon32 != null && !icon32.equals(appliedIcon32);

		if (!titleChanged && !icon16Changed && !icon32Changed)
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

			if (icon16Changed || icon32Changed)
			{
				List<ByteBuffer> icons = new ArrayList<ByteBuffer>();

				if (icon16 != null)
				{
					icons.add(loadIcon(icon16));
				}

				if (icon32 != null)
				{
					icons.add(loadIcon(icon32));
				}

				if (!icons.isEmpty())
				{
					Display.setIcon(icons.toArray(new ByteBuffer[icons.size()]));
					appliedIcon16 = icon16;
					appliedIcon32 = icon32;
				}
			}
		}
		catch (Exception e)
		{
			CustomMainMenu.INSTANCE.logger.warn("Unable to apply window customization", e);
			appliedTitle = title;
			appliedIcon16 = icon16;
			appliedIcon32 = icon32;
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
