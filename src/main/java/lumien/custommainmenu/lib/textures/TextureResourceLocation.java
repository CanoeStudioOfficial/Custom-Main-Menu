package lumien.custommainmenu.lib.textures;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

public class TextureResourceLocation extends ResourceLocation implements ITexture
{
	private final boolean smoothFilter;

	public TextureResourceLocation(String resourceString)
	{
		super(resourceString);
		int colon = resourceString.indexOf(':');
		String namespace = colon >= 0 ? resourceString.substring(0, colon) : "minecraft";
		smoothFilter = !"minecraft".equals(namespace);
	}

	@Override
	public void bind()
	{
		Minecraft.getMinecraft().renderEngine.bindTexture(this);

		if (smoothFilter)
		{
			GlStateManager.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
			GlStateManager.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
		}
	}
}
