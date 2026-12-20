package lumien.custommainmenu.gui;

import java.util.Iterator;
import java.util.List;

import lumien.custommainmenu.configuration.elements.Button;
import lumien.custommainmenu.lib.StringReplacer;
import lumien.custommainmenu.lib.textures.ITexture;
import lumien.custommainmenu.util.LogicUtil;
import lumien.custommainmenu.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound.AttenuationType;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;

public class GuiCustomButton extends GuiButton
{
	public Button b;
	ITexture texture;
	int normalText;
	int hoverText;
	private final GuiCustom parentScreen;

	public GuiCustomButton(int buttonId, Button b)
	{
		this(buttonId, b, null);
	}

	public GuiCustomButton(int buttonId, Button b, GuiCustom parentScreen)
	{
		super(buttonId, b.posX, b.posY, b.width, b.height, b.text instanceof lumien.custommainmenu.lib.texts.TextLocalized ? b.text.get() : I18n.translateToLocal(b.text.get()));

		this.texture = b.texture;
		this.normalText = b.normalTextColor;
		this.hoverText = b.hoverTextColor;
		this.b = b;
		this.parentScreen = parentScreen;
	}

	@Override
	public boolean mousePressed(Minecraft mc, int mouseX, int mouseY)
	{
		if (this.parentScreen != null && this.parentScreen.getFadeAlpha(b.fadeInDelay, b.fadeInDuration) < 1.0F)
		{
			return false;
		}

		return super.mousePressed(mc, mouseX, mouseY);
	}

	public void drawTooltip(Minecraft mc, int mouseX, int mouseY)
	{
		FontRenderer fontrenderer = mc.fontRenderer;
		if (hovered && this.b.tooltip != null)
		{
			this.drawHoveringText(mc, LogicUtil.getTooltip(this.b.tooltip), mouseX, mouseY, fontrenderer);
		}
	}

	public void func_191745_a(Minecraft mc, int mouseX, int mouseY, float partialTicks)
	{
		if (this.visible)
		{
			float fadeAlpha = this.parentScreen != null ? this.parentScreen.getFadeAlpha(b.fadeInDelay, b.fadeInDuration) : 1.0F;

			if (this.b.name.equals("language") && this.texture == null)
			{
				mc.getTextureManager().bindTexture(GuiButton.BUTTON_TEXTURES);
				GlStateManager.color(1.0F, 1.0F, 1.0F, fadeAlpha);
				boolean hovering = fadeAlpha >= 1.0F && mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
				int k = 106;

				if (hovering)
				{
					k += this.height;
				}

				this.drawTexturedModalRect(this.x, this.y, 0, k, this.width, this.height);
				GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
				return;
			}
			FontRenderer fontrenderer = mc.fontRenderer;
			GlStateManager.color(1.0F, 1.0F, 1.0F, fadeAlpha);

			boolean newHovered = fadeAlpha >= 1.0F && mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;

			if (newHovered && !this.hovered && b.hoverSound != null)
			{
				Minecraft.getMinecraft().getSoundHandler().playSound(new PositionedSoundRecord(new ResourceLocation(b.hoverSound), SoundCategory.MASTER, 1F, 1F, false, 0, AttenuationType.NONE, 0, 0, 0));
			}

			this.hovered = newHovered;
			int k = this.getHoverState(this.hovered);
			GlStateManager.enableBlend();
			GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
			GlStateManager.blendFunc(770, 771);

			boolean separateTextures = b.hoverTexture != null || b.disabledTexture != null;
			ITexture stateTexture = this.texture;

			if (separateTextures)
			{
				if (!this.enabled && b.disabledTexture != null)
				{
					stateTexture = b.disabledTexture;
				}
				else if (this.enabled && this.hovered && b.hoverTexture != null)
				{
					stateTexture = b.hoverTexture;
				}
			}

			if (stateTexture != null)
			{
				stateTexture.bind();

				if (separateTextures)
				{
					RenderUtil.drawCompleteImage(this.x, this.y, b.width, b.height);
				}
				else
				{
					int frame = k == 0 ? 2 : k - 1;
					RenderUtil.drawPartialImage(this.x, this.y, 0, frame * b.imageHeight, b.width, b.height, b.imageWidth, b.imageHeight);
				}
			}
			else
			{
				mc.getTextureManager().bindTexture(BUTTON_TEXTURES);
				this.drawTexturedModalRect(this.x, this.y, 0, 46 + k * 20, this.width / 2, this.height);
				this.drawTexturedModalRect(this.x + this.width / 2, this.y, 200 - this.width / 2, 46 + k * 20, this.width / 2, this.height);
			}

			this.mouseDragged(mc, mouseX, mouseY);
			int l = normalText;

			if (packedFGColour != 0)
			{
				l = packedFGColour;
			}
			else if (!this.enabled)
			{
				l = 10526880;
			}
			else if (this.hovered)
			{
				l = hoverText;
			}
			
			int alpha = (int) (fadeAlpha * 255.0F + 0.5F);
			if (alpha > 255)
			{
				alpha = 255;
			}

			if (alpha > 0)
			{
				int textColor = (l & 0xFFFFFF) | (alpha << 24);
				String displayText = hovered ? localizeText(b.hoverText) : localizeText(b.text);
				int textWidth = fontrenderer.getStringWidth(displayText);
				float textScale = 1.0F;

				if (textWidth > this.width && textWidth > 0)
				{
					textScale = Math.max(0.25F, (this.width - 1.0F) / (float) textWidth);
				}

				GlStateManager.pushMatrix();
				GlStateManager.translate(this.x + this.width / 2.0F + b.textOffsetX, this.y + (this.height - 8) / 2.0F + b.textOffsetY, 0.0F);
				GlStateManager.scale(textScale, textScale, 1.0F);
				fontrenderer.drawString(displayText, -textWidth / 2.0F, 0.0F, textColor, b.shadow);
				GlStateManager.popMatrix();
			}

			GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		}
	}

	private String localizeText(lumien.custommainmenu.lib.texts.IText text)
	{
		String replaced = StringReplacer.replacePlaceholders(text.get());
		if (text instanceof lumien.custommainmenu.lib.texts.TextLocalized)
		{
			return replaced;
		}
		return I18n.translateToLocal(replaced);
	}

	protected void drawHoveringText(Minecraft mc, List textLines, int x, int y, FontRenderer font)
	{
		if (!textLines.isEmpty())
		{
			int width = mc.currentScreen.width;
			int height = mc.currentScreen.height;
			GlStateManager.disableDepth();
			int k = 0;
			Iterator iterator = textLines.iterator();

			while (iterator.hasNext())
			{
				String s = (String) iterator.next();
				int l = font.getStringWidth(s);

				if (l > k)
				{
					k = l;
				}
			}

			int j2 = x + 12;
			int k2 = y - 12;
			int i1 = 8;

			if (textLines.size() > 1)
			{
				i1 += 2 + (textLines.size() - 1) * 10;
			}

			if (j2 + k > width)
			{
				j2 -= 28 + k;
			}

			if (k2 + i1 + 6 > height)
			{
				k2 = this.height - i1 - 6;
			}

			this.zLevel = 300.0F;
			int j1 = -267386864;
			this.drawGradientRect(j2 - 3, k2 - 4, j2 + k + 3, k2 - 3, j1, j1);
			this.drawGradientRect(j2 - 3, k2 + i1 + 3, j2 + k + 3, k2 + i1 + 4, j1, j1);
			this.drawGradientRect(j2 - 3, k2 - 3, j2 + k + 3, k2 + i1 + 3, j1, j1);
			this.drawGradientRect(j2 - 4, k2 - 3, j2 - 3, k2 + i1 + 3, j1, j1);
			this.drawGradientRect(j2 + k + 3, k2 - 3, j2 + k + 4, k2 + i1 + 3, j1, j1);
			int k1 = 1347420415;
			int l1 = (k1 & 16711422) >> 1 | k1 & -16777216;
			this.drawGradientRect(j2 - 3, k2 - 3 + 1, j2 - 3 + 1, k2 + i1 + 3 - 1, k1, l1);
			this.drawGradientRect(j2 + k + 2, k2 - 3 + 1, j2 + k + 3, k2 + i1 + 3 - 1, k1, l1);
			this.drawGradientRect(j2 - 3, k2 - 3, j2 + k + 3, k2 - 3 + 1, k1, k1);
			this.drawGradientRect(j2 - 3, k2 + i1 + 2, j2 + k + 3, k2 + i1 + 3, l1, l1);

			for (int i2 = 0; i2 < textLines.size(); ++i2)
			{
				String s1 = (String) textLines.get(i2);
				font.drawStringWithShadow(s1, j2, k2, -1);

				if (i2 == 0)
				{
					k2 += 2;
				}

				k2 += 10;
			}

			this.zLevel = 0.0F;
			GlStateManager.enableDepth();
		}
	}

	public void drawCenteredString(FontRenderer fontRendererIn, String text, int x, int y, int color, boolean shadow)
	{
		if (shadow)
		{
			fontRendererIn.drawStringWithShadow(text, (float) (x - fontRendererIn.getStringWidth(text) / 2), (float) y, color);
		}
		else
		{
			fontRendererIn.drawString(text, (float) (x - fontRendererIn.getStringWidth(text) / 2), (float) y, color, false);
		}
	}

	@Override
	public void playPressSound(SoundHandler soundHandlerIn)
	{
		if (b.pressSound != null)
		{
			soundHandlerIn.playSound(new PositionedSoundRecord(new ResourceLocation(b.pressSound), SoundCategory.MASTER, 1F, 1F, false, 0, AttenuationType.NONE, 0, 0, 0));
		}
		else
		{
			super.playPressSound(soundHandlerIn);
		}
	}
}
