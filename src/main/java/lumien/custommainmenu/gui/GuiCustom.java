package lumien.custommainmenu.gui;

import static org.lwjgl.opengl.GL11.GL_QUADS;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_2D;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_HEIGHT;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_WIDTH;
import static org.lwjgl.opengl.GL11.glBegin;
import static org.lwjgl.opengl.GL11.glColor3f;
import static org.lwjgl.opengl.GL11.glEnd;
import static org.lwjgl.opengl.GL11.glGetTexLevelParameteri;
import static org.lwjgl.opengl.GL11.glVertex3f;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.Project;

import lumien.custommainmenu.CustomMainMenu;
import lumien.custommainmenu.configuration.Alignment;
import lumien.custommainmenu.configuration.Config;
import lumien.custommainmenu.configuration.GuiConfig;
import lumien.custommainmenu.configuration.elements.Background;
import lumien.custommainmenu.configuration.elements.Button;
import lumien.custommainmenu.configuration.elements.Element;
import lumien.custommainmenu.configuration.elements.Image;
import lumien.custommainmenu.configuration.elements.Label;
import lumien.custommainmenu.configuration.elements.Panorama;
import lumien.custommainmenu.configuration.elements.SplashText;
import lumien.custommainmenu.lib.MODE;
import lumien.custommainmenu.lib.actions.ActionOpenLink;
import lumien.custommainmenu.lib.textures.ITexture;
import lumien.custommainmenu.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiLabel;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiYesNoCallback;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.client.event.GuiScreenEvent.ActionPerformedEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class GuiCustom extends GuiScreen implements GuiYesNoCallback
{
	public static Config config;

	int buttonCounter;
	float panoramaTimer;

	ArrayList<GuiCustomLabel> textLabels;

	private ITexture[] titlePanoramaPaths;

	public Object beingChecked;

	public GuiConfig guiConfig;

	Random rand;

	// Main Menu Features
	protected DynamicTexture viewportTexture;
	protected ResourceLocation field_110351_G;
	protected String splashText;
	protected int field_92024_r;
	protected int field_92023_s;
	protected int field_92022_t;
	protected int field_92021_u;
	protected int field_92020_v;
	protected int field_92019_w;

	private boolean loadedSplashText;

	private long openedAt;
	private boolean isOpen;

	private int fixedEventButton = -1;
	private long fixedLastMouseEvent;
	private int fixedTouchValue;

	public GuiCustom(GuiConfig guiConfig)
	{
		super();

		this.guiConfig = guiConfig;
		this.rand = new Random();
		this.loadedSplashText = false;
	}

	@Override
	public void onGuiClosed()
	{
		this.isOpen = false;
		super.onGuiClosed();
	}

	public float getElapsedSeconds()
	{
		if (this.openedAt <= 0L)
		{
			return 0.0F;
		}

		return (System.currentTimeMillis() - this.openedAt) / 1000.0F;
	}

	public float getFadeAlpha(float delay, float duration)
	{
		if (delay <= 0.0F && duration <= 0.0F)
		{
			return 1.0F;
		}

		float elapsed = (System.currentTimeMillis() - this.openedAt) / 1000.0F;

		if (elapsed < delay)
		{
			return 0.0F;
		}

		if (duration <= 0.0F)
		{
			return 1.0F;
		}

		float alpha = (elapsed - delay) / duration;
		return alpha > 1.0F ? 1.0F : (alpha < 0.0F ? 0.0F : alpha);
	}

	public List<GuiButton> getButtonList()
	{
		return this.buttonList;
	}

	private void loadSplashTexts()
	{
		if (guiConfig.splashText != null)
		{
			String texts = guiConfig.splashText.texts.get();

			String[] seperateLines = texts.split("\n");

			this.splashText = (String) seperateLines[(rand.nextInt(seperateLines.length))];
		}
	}

	private boolean hasFixedGuiLayout()
	{
		return guiConfig != null && guiConfig.fixedGuiWidth > 0 && guiConfig.fixedGuiHeight > 0;
	}

	private float[] getFixedLayoutTransform()
	{
		ScaledResolution scaledResolution = new ScaledResolution(this.mc);
		float viewWidth = (float) scaledResolution.getScaledWidth_double();
		float viewHeight = (float) scaledResolution.getScaledHeight_double();
		float designWidth = this.width;
		float designHeight = this.height;

		float scaleX;
		float scaleY;

		if ("stretch".equalsIgnoreCase(guiConfig.fixedGuiMode))
		{
			scaleX = viewWidth / designWidth;
			scaleY = viewHeight / designHeight;
		}
		else
		{
			float contain = Math.min(viewWidth / designWidth, viewHeight / designHeight);
			float cover = Math.max(viewWidth / designWidth, viewHeight / designHeight);
			float scale = "cover".equalsIgnoreCase(guiConfig.fixedGuiMode) ? cover : contain;
			scaleX = scale;
			scaleY = scale;
		}

		float offsetX = (viewWidth - designWidth * scaleX) / 2.0F;
		float offsetY = (viewHeight - designHeight * scaleY) / 2.0F;
		return new float[] { scaleX, scaleY, offsetX, offsetY, viewWidth, viewHeight };
	}

	private int mapFixedMouseX(int mouseX)
	{
		float[] transform = getFixedLayoutTransform();
		float glX = mouseX * transform[4] / (float) this.mc.displayWidth;
		return (int) Math.floor((glX - transform[2]) / transform[0]);
	}

	private int mapFixedMouseY(int mouseY)
	{
		float[] transform = getFixedLayoutTransform();
		float glY = transform[5] - mouseY * transform[5] / (float) this.mc.displayHeight - 1.0F;
		return (int) Math.floor((glY - transform[3]) / transform[1]);
	}

	@Override
	public void handleMouseInput() throws IOException
	{
		if (!hasFixedGuiLayout())
		{
			super.handleMouseInput();
			return;
		}

		int i = mapFixedMouseX(Mouse.getEventX());
		int j = mapFixedMouseY(Mouse.getEventY());
		int k = Mouse.getEventButton();

		if (Mouse.getEventButtonState())
		{
			if (this.mc.gameSettings.touchscreen && this.fixedTouchValue++ > 0)
			{
				return;
			}

			this.fixedEventButton = k;
			this.fixedLastMouseEvent = Minecraft.getSystemTime();
			this.mouseClicked(i, j, this.fixedEventButton);
		}
		else if (k != -1)
		{
			if (this.mc.gameSettings.touchscreen && --this.fixedTouchValue > 0)
			{
				return;
			}

			this.fixedEventButton = -1;
			this.mouseReleased(i, j, k);
		}
		else if (this.fixedEventButton != -1 && this.fixedLastMouseEvent > 0L)
		{
			long l = Minecraft.getSystemTime() - this.fixedLastMouseEvent;
			this.mouseClickMove(i, j, this.fixedEventButton, l);
		}
	}

	@Override
	public void setWorldAndResolution(Minecraft mc, int width, int height)
	{
		if (guiConfig != null)
		{
			if (guiConfig.fixedGuiWidth > 0 && guiConfig.fixedGuiHeight > 0)
			{
				width = guiConfig.fixedGuiWidth;
				height = guiConfig.fixedGuiHeight;
			}
			else if (guiConfig.forceGuiScale > 0)
			{
				width = MathHelper.ceil((double) mc.displayWidth / guiConfig.forceGuiScale);
				height = MathHelper.ceil((double) mc.displayHeight / guiConfig.forceGuiScale);
			}
		}

		super.setWorldAndResolution(mc, width, height);
	}

	@Override
	public void initGui()
	{
		if (!this.isOpen)
		{
			this.openedAt = System.currentTimeMillis();
			this.isOpen = true;
		}

		GlStateManager.disableTexture2D();
		GlStateManager.enableBlend();
		GlStateManager.disableAlpha();
		GlStateManager.shadeModel(7425);
		GlStateManager.shadeModel(7424);
		GlStateManager.disableBlend();
		GlStateManager.enableAlpha();
		GlStateManager.enableTexture2D();

		if (!loadedSplashText && guiConfig.splashText != null)
		{
			if (guiConfig.splashText.synced)
			{
				this.splashText = CustomMainMenu.INSTANCE.config.getGUI("mainmenu").splashText;
			}
			else
			{
				loadSplashTexts();
			}

			loadedSplashText = true;
		}

		textLabels = new ArrayList<GuiCustomLabel>();
		buttonCounter = 0;
		this.viewportTexture = new DynamicTexture(256, 256);
		this.field_110351_G = this.mc.getTextureManager().getDynamicTextureLocation("background", this.viewportTexture);
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(new Date());

		if (calendar.get(2) + 1 == 11 && calendar.get(5) == 9)
		{
			this.splashText = "Happy birthday, ez!";
		}
		else if (calendar.get(2) + 1 == 6 && calendar.get(5) == 1)
		{
			this.splashText = "Happy birthday, Notch!";
		}
		else if (calendar.get(2) + 1 == 12 && calendar.get(5) == 24)
		{
			this.splashText = "Merry X-mas!";
		}
		else if (calendar.get(2) + 1 == 1 && calendar.get(5) == 1)
		{
			this.splashText = "Happy new year!";
		}
		else if (calendar.get(2) + 1 == 10 && calendar.get(5) == 31)
		{
			this.splashText = "OOoooOOOoooo! Spooky!";
		}

		int idCounter = 6000;

		// Add Custom Buttons
		for (Button b : guiConfig.customButtons)
		{
			if (b.wrappedButtonID != -1)
			{
				this.buttonList.add(alignButton(b, new GuiCustomWrappedButton(b.wrappedButtonID, b.wrappedButtonID, b)));
			}
			else
			{
				this.buttonList.add(alignButton(b, new GuiCustomButton(idCounter, b, this)));
				idCounter++;
			}
		}

		// Add Labels
		for (Label t : guiConfig.customLabels)
		{
			int[] position = getElementPosition(t);
			textLabels.add(new GuiCustomLabel(this, t, position[0], position[1]));
		}
	}

	private GuiCustomButton alignButton(Button configButton, GuiCustomButton guiButton)
	{
		if (configButton != null)
		{
			int[] position = getElementPosition(configButton);
			guiButton.x = position[0];
			guiButton.y = position[1];
		}

		return guiButton;
	}

	private int[] getOwnElementPosition(Element element)
	{
		int posX = 0;
		int posY = 0;
		Alignment alignment = null;

		if (element instanceof Button)
		{
			Button button = (Button) element;
			posX = button.posX;
			posY = button.posY;
			alignment = button.alignment;
		}
		else if (element instanceof Label)
		{
			Label label = (Label) element;
			posX = label.posX;
			posY = label.posY;
			alignment = label.alignment;
		}
		else if (element instanceof Image)
		{
			Image image = (Image) element;
			posX = image.posX;
			posY = image.posY;
			alignment = image.alignment;
		}
		else if (element instanceof SplashText)
		{
			SplashText splash = (SplashText) element;
			posX = splash.posX;
			posY = splash.posY;
			alignment = splash.alignment;
		}

		if (alignment == null)
		{
			alignment = guiConfig.getAlignment("top_left");
		}

		return new int[] { modX(posX, alignment), modY(posY, alignment), posX, posY };
	}

	private int[] getElementPosition(Element element, Set<String> visiting)
	{
		if (element == null)
		{
			return new int[] { 0, 0 };
		}

		int[] own = getOwnElementPosition(element);
		String ownId = element.identifier;
		int scrollOffset = element.scrollSpeed != 0.0F ? Math.round(getElapsedSeconds() * element.scrollSpeed) : 0;

		if (ownId != null && !visiting.add(ownId))
		{
			return new int[] { own[0], own[1] - scrollOffset };
		}

		try
		{
			if (element.anchorElement != null && !element.anchorElement.isEmpty() && !element.anchorElement.equals(ownId))
			{
				Element target = guiConfig.getElementByIdentifier(element.anchorElement);

				if (target != null)
				{
					int[] targetPosition = getElementPosition(target, visiting);
					return new int[] { targetPosition[0] + own[2], targetPosition[1] + own[3] - scrollOffset };
				}
			}

			return new int[] { own[0], own[1] - scrollOffset };
		}
		finally
		{
			if (ownId != null)
			{
				visiting.remove(ownId);
			}
		}
	}

	public int[] getElementPosition(Element element)
	{
		return getElementPosition(element, new HashSet<String>());
	}

	public String getElementPlaceholderValue(String identifier, String type)
	{
		if (guiConfig == null)
		{
			return null;
		}

		Element element = guiConfig.getElementByIdentifier(identifier);

		if (element == null)
		{
			return null;
		}

		if ("width".equals(type))
		{
			return String.valueOf(getElementWidth(element));
		}
		else if ("height".equals(type))
		{
			return String.valueOf(getElementHeight(element));
		}

		int[] position = getElementPosition(element);

		if ("pos_x".equals(type))
		{
			return String.valueOf(position[0]);
		}
		else if ("pos_y".equals(type))
		{
			return String.valueOf(position[1]);
		}

		return null;
	}

	private int getElementWidth(Element element)
	{
		if (element instanceof Button)
		{
			return ((Button) element).width;
		}
		else if (element instanceof Image)
		{
			return ((Image) element).width;
		}
		else if (element instanceof Label)
		{
			String text = ((Label) element).text.get();
			if (text.contains("\n"))
			{
				text = text.split("\n")[0];
			}
			return this.fontRenderer.getStringWidth(text);
		}

		return 0;
	}

	private int getElementHeight(Element element)
	{
		if (element instanceof Button)
		{
			return ((Button) element).height;
		}
		else if (element instanceof Image)
		{
			return ((Image) element).height;
		}
		else if (element instanceof Label)
		{
			return this.fontRenderer.FONT_HEIGHT;
		}

		return 0;
	}

	public void confirmClicked(boolean result, int id)
	{
		if (result)
		{
			String link = null;

			if (beingChecked instanceof Button)
			{
				Button button = (Button) beingChecked;
				if (button.action != null && button.action instanceof ActionOpenLink)
				{
					link = ((ActionOpenLink) button.action).getLink();
				}
			}
			else if (beingChecked instanceof Label)
			{
				Label text = (Label) beingChecked;
				if (text.action != null && text.action instanceof ActionOpenLink)
				{
					link = ((ActionOpenLink) text.action).getLink();
				}
			}

			if (link != null)
			{
				try
				{
					Class oclass = Class.forName("java.awt.Desktop");
					Object object = oclass.getMethod("getDesktop", new Class[0]).invoke((Object) null, new Object[0]);
					oclass.getMethod("browse", new Class[] { URI.class }).invoke(object, new Object[] { new URI(link) });
				}
				catch (Throwable throwable)
				{
					CustomMainMenu.INSTANCE.logger.error("Couldn\'t open link", throwable);
				}
			}
		}

		this.mc.displayGuiScreen(this);
	}

	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException
	{
		super.mouseClicked(mouseX, mouseY, mouseButton);

		if (mouseButton == 0)
		{
			for (GuiCustomLabel label : textLabels)
			{
				label.mouseClicked(mouseX, mouseY, mouseButton);
			}
		}
	}

	public void drawScreen(int mouseX, int mouseY, float partialTicks)
	{
		boolean fixedLayout = hasFixedGuiLayout();
		boolean forcedGuiScale = !fixedLayout && guiConfig != null && guiConfig.forceGuiScale > 0;
		boolean fullscreenBackgroundDrawn = false;
		boolean scissorEnabled = false;

		if (fixedLayout)
		{
			float[] transform = getFixedLayoutTransform();

			if (guiConfig.panorama == null && guiConfig.background != null && guiConfig.background != Background.OPTIONS_BACKGROUND)
			{
				ScaledResolution scaledResolution = new ScaledResolution(this.mc);
				drawBackgroundFullscreen(partialTicks, scaledResolution.getScaledWidth(), scaledResolution.getScaledHeight());
				fullscreenBackgroundDrawn = true;
			}

			mouseX = mapFixedMouseX(Mouse.getX());
			mouseY = mapFixedMouseY(Mouse.getY());

			GlStateManager.pushMatrix();
			GlStateManager.translate(transform[2], transform[3], 0.0F);
			GlStateManager.scale(transform[0], transform[1], 1.0F);

			ScaledResolution scissorResolution = new ScaledResolution(this.mc);
			double fbPerLogicalX = (double) this.mc.displayWidth / scissorResolution.getScaledWidth_double();
			double fbPerLogicalY = (double) this.mc.displayHeight / scissorResolution.getScaledHeight_double();
			int scissorX = (int) Math.floor(transform[2] * fbPerLogicalX);
			int scissorY = (int) Math.floor((scissorResolution.getScaledHeight_double() - (transform[3] + this.height * transform[1])) * fbPerLogicalY);
			int scissorWidth = (int) Math.ceil(this.width * transform[0] * fbPerLogicalX);
			int scissorHeight = (int) Math.ceil(this.height * transform[1] * fbPerLogicalY);

			GL11.glEnable(GL11.GL_SCISSOR_TEST);
			GL11.glScissor(scissorX, scissorY, scissorWidth, scissorHeight);
			scissorEnabled = true;
		}
		else if (forcedGuiScale)
		{
			ScaledResolution scaledResolution = new ScaledResolution(this.mc);
			mouseX = Mouse.getX() * this.width / this.mc.displayWidth;
			mouseY = this.height - Mouse.getY() * this.height / this.mc.displayHeight - 1;

			GlStateManager.pushMatrix();
			GlStateManager.scale((float) (scaledResolution.getScaledWidth_double() / this.width), (float) (scaledResolution.getScaledHeight_double() / this.height), 1.0F);
		}

		GlStateManager.enableBlend();
		GlStateManager.enableAlpha();
		GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

		Panorama panorama = guiConfig.panorama;
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder vertexBuffer = tessellator.getBuffer();
		if (panorama != null)
		{
			if (guiConfig.panorama != null)
			{
				if (guiConfig.panorama.synced)
				{
					GuiCustom mainMenu = CustomMainMenu.INSTANCE.config.getGUI("mainmenu");
					this.panoramaTimer = mainMenu.panoramaTimer;

					if (mainMenu.guiConfig.panorama.animate)
					{
						this.panoramaTimer += mainMenu.guiConfig.panorama.animationSpeed * partialTicks;
					}
					else
					{
						this.panoramaTimer = mainMenu.guiConfig.panorama.position;
					}

					mainMenu.panoramaTimer = this.panoramaTimer;
				}
				else
				{
					if (guiConfig.panorama.animate)
					{
						this.panoramaTimer += guiConfig.panorama.animationSpeed * partialTicks;
					}
					else
					{
						this.panoramaTimer = guiConfig.panorama.position;
					}
				}
			}
			
			
			titlePanoramaPaths = panorama.locations;
			GlStateManager.disableAlpha();
			this.renderSkybox(mouseX, mouseY, partialTicks);
			GlStateManager.enableAlpha();

			if (panorama.gradient)
			{
				this.drawGradientRect(0, 0, this.width, this.height, -2130706433, 16777215);
				this.drawGradientRect(0, 0, this.width, this.height, 0, Integer.MIN_VALUE);
			}
		}
		else if (!fullscreenBackgroundDrawn)
		{
			glBegin(GL_QUADS);

			glColor3f(0, 0, 0);
			glVertex3f(0, 0, 0);

			glColor3f(0, 0, 0);
			glVertex3f(0, this.height, 0);

			glColor3f(0, 0, 0);
			glVertex3f(this.width, this.height, 0);

			glColor3f(0, 0, 0);
			glVertex3f(this.width, 0, 0);

			glEnd();
		}
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

		Background background = guiConfig.background;
		GlStateManager.enableTexture2D();

		GlStateManager.disableBlend();

		if (background != null && !fullscreenBackgroundDrawn)
		{
			if (background == Background.OPTIONS_BACKGROUND)
			{
				this.drawDefaultBackground();
			}
			else if (!background.ichBinEineSlideshow)
			{
				background.image.bind();
				drawBackground(background.mode);
			}
			else
			{
				background.slideShow.getCurrentResource1().bind();
				drawBackground(background.mode);

				if (background.slideShow.fading())
				{
					GlStateManager.enableBlend();
					background.slideShow.getCurrentResource2().bind();

					GlStateManager.color(1.0F, 1.0F, 1.0F, background.slideShow.getAlphaFade(partialTicks));
					drawBackground(background.mode);
					GlStateManager.disableBlend();

					GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
				}
			}
		}

		GlStateManager.enableBlend();
		GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

		// Images
		for (Image i : guiConfig.customImages)
		{
			float fadeAlpha = getFadeAlpha(i.fadeInDelay, i.fadeInDuration);
			if (fadeAlpha <= 0.0F)
			{
				continue;
			}

			int[] position = getElementPosition(i);
			int posX = position[0];
			int posY = position[1];

			if (i.ichBinEineSlideshow)
			{
				GlStateManager.color(1.0F, 1.0F, 1.0F, fadeAlpha);
				i.slideShow.getCurrentResource1().bind();
				RenderUtil.drawCompleteImage(posX, posY, i.width, i.height);

				if (i.slideShow.fading())
				{
					i.slideShow.getCurrentResource2().bind();

					GlStateManager.color(1.0F, 1.0F, 1.0F, fadeAlpha * i.slideShow.getAlphaFade(partialTicks));
					RenderUtil.drawCompleteImage(posX, posY, i.width, i.height);
				}
			}
			else
			{
				GlStateManager.color(1.0F, 1.0F, 1.0F, fadeAlpha);

				if (i.hoverImage != null && fadeAlpha >= 1.0F && mouseX >= posX && mouseX <= posX + i.width && mouseY >= posY && mouseY <= posY + i.height)
				{
					i.hoverImage.bind();
				}
				else
				{
					i.image.bind();
				}

				RenderUtil.drawCompleteImage(posX, posY, i.width, i.height);
			}

			GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		}
		GlStateManager.disableBlend();

		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		SplashText splashText = guiConfig.splashText;
		if (splashText != null)
		{
			int[] splashPosition = getElementPosition(splashText);
			GlStateManager.pushMatrix();
			GlStateManager.translate(splashPosition[0], splashPosition[1], 0.0F);
			GlStateManager.rotate(-20.0F, 0.0F, 0.0F, 1.0F);
			float f1 = 1.8F - MathHelper.abs(MathHelper.sin((float) (Minecraft.getSystemTime() % 1000L) / 1000.0F * (float) Math.PI * 2.0F) * 0.1F);
			f1 = f1 * 100.0F / (float) (this.fontRenderer.getStringWidth(this.splashText) + 32);
			GlStateManager.scale(f1, f1, f1);
			this.drawCenteredString(this.fontRenderer, this.splashText, 0, -8, splashText.color);
			GlStateManager.popMatrix();
		}

		// Text
		// net.minecraftforge.client.ForgeHooksClient.renderMainMenu(this,
		// this.fontRendererObj, this.width, this.height); TODO

		for (GuiCustomLabel label : textLabels)
		{
			label.drawLabel(mc, mouseX, mouseY);
		}

		int w;

		for (GuiButton button : this.buttonList)
		{
			if (button instanceof GuiCustomButton)
			{
				GuiCustomButton customButton = (GuiCustomButton) button;

				if (customButton.b != null)
				{
					int[] position = getElementPosition(customButton.b);
					customButton.x = position[0];
					customButton.y = position[1];
				}
			}
		}

		for (w = 0; w < this.buttonList.size(); ++w)
		{
			((GuiButton) this.buttonList.get(w)).drawButton(this.mc, mouseX, mouseY, partialTicks);
		}

		for (Object o : this.buttonList)
		{
			if (o instanceof GuiCustomButton)
			{
				((GuiCustomButton) o).drawTooltip(this.mc, mouseX, mouseY);
			}
		}

		for (w = 0; w < this.labelList.size(); ++w)
		{
			((GuiLabel) this.labelList.get(w)).drawLabel(this.mc, mouseX, mouseY);
		}

		if (fixedLayout || forcedGuiScale)
		{
			GlStateManager.popMatrix();
		}

		if (scissorEnabled)
		{
			GL11.glDisable(GL11.GL_SCISSOR_TEST);
		}
	}

	private void drawImageWithMode(MODE mode, int x, int y, int width, int height)
	{
		int imageWidth = glGetTexLevelParameteri(GL_TEXTURE_2D, 0, GL_TEXTURE_WIDTH);
		int imageHeight = glGetTexLevelParameteri(GL_TEXTURE_2D, 0, GL_TEXTURE_HEIGHT);

		int drawWidth = 0;
		int drawHeight = 0;

		float factorWidth = width / (float) imageWidth;
		float factorHeight = height / (float) imageHeight;

		switch (mode)
		{
			case FILL:
				if (factorWidth > factorHeight)
				{
					drawWidth = (int) (imageWidth * factorWidth);
					drawHeight = (int) (imageHeight * factorWidth);
				}
				else
				{
					drawWidth = (int) (imageWidth * factorHeight);
					drawHeight = (int) (imageHeight * factorHeight);
				}

				RenderUtil.drawPartialImage(x, y, 0, 0, drawWidth, drawHeight, imageWidth, imageHeight);
				break;
			case STRETCH:
				RenderUtil.drawCompleteImage(x, y, width, height);
				break;
			case CENTER:
				RenderUtil.drawCompleteImage(x + (int) (width / 2F - imageWidth / 2F), y + (int) (height / 2F - imageHeight / 2F), imageWidth, imageHeight);
				break;
			case TILE:
				int countX = (int) Math.ceil(width / (float) imageWidth);
				int countY = (int) Math.ceil(height / (float) imageHeight);

				for (int cX = 0; cX < countX; cX++)
				{
					for (int cY = 0; cY < countY; cY++)
					{
						RenderUtil.drawCompleteImage(x + cX * imageWidth, y + cY * imageHeight, imageWidth, imageHeight);
					}
				}
				break;
		}
	}

	private void drawBackground(MODE mode)
	{
		drawImageWithMode(mode, 0, 0, width, height);
	}

	private void drawBackgroundFullscreen(float partialTicks, int viewWidth, int viewHeight)
	{
		Background background = guiConfig.background;
		GlStateManager.enableTexture2D();
		GlStateManager.enableAlpha();
		GlStateManager.disableBlend();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

		if (!background.ichBinEineSlideshow)
		{
			background.image.bind();
			drawImageWithMode(background.mode, 0, 0, viewWidth, viewHeight);
		}
		else
		{
			background.slideShow.getCurrentResource1().bind();
			drawImageWithMode(background.mode, 0, 0, viewWidth, viewHeight);

			if (background.slideShow.fading())
			{
				GlStateManager.enableBlend();
				GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
				background.slideShow.getCurrentResource2().bind();
				GlStateManager.color(1.0F, 1.0F, 1.0F, background.slideShow.getAlphaFade(partialTicks));
				drawImageWithMode(background.mode, 0, 0, viewWidth, viewHeight);
				GlStateManager.disableBlend();
				GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
			}
		}
	}

	protected void renderSkybox(int mouseX, int mouseY, float partialTicks)
	{
		this.mc.getFramebuffer().unbindFramebuffer();
		GlStateManager.viewport(0, 0, 256, 256);
		this.drawPanorama(mouseX, mouseY, partialTicks);
		this.rotateAndBlurSkybox(partialTicks);
		this.rotateAndBlurSkybox(partialTicks);
		this.rotateAndBlurSkybox(partialTicks);
		this.rotateAndBlurSkybox(partialTicks);
		this.rotateAndBlurSkybox(partialTicks);
		this.rotateAndBlurSkybox(partialTicks);
		this.rotateAndBlurSkybox(partialTicks);
		this.mc.getFramebuffer().bindFramebuffer(true);
		GlStateManager.viewport(0, 0, this.mc.displayWidth, this.mc.displayHeight);
		float f = this.width > this.height ? 120.0F / (float) this.width : 120.0F / (float) this.height;
		float f1 = (float) this.height * f / 256.0F;
		float f2 = (float) this.width * f / 256.0F;
		int i = this.width;
		int j = this.height;
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder vertexBuffer = tessellator.getBuffer();
		vertexBuffer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
		vertexBuffer.pos(0.0D, (double) j, (double) this.zLevel).tex((double) (0.5F - f1), (double) (0.5F + f2)).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
		vertexBuffer.pos((double) i, (double) j, (double) this.zLevel).tex((double) (0.5F - f1), (double) (0.5F - f2)).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
		vertexBuffer.pos((double) i, 0.0D, (double) this.zLevel).tex((double) (0.5F + f1), (double) (0.5F - f2)).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
		vertexBuffer.pos(0.0D, 0.0D, (double) this.zLevel).tex((double) (0.5F + f1), (double) (0.5F + f2)).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
		tessellator.draw();
	}

	private void drawPanorama(int mouseX, int mouseY, float partialTicks)
	{
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder vertexBuffer = tessellator.getBuffer();
		GlStateManager.matrixMode(5889);
		GlStateManager.pushMatrix();
		GlStateManager.loadIdentity();
		Project.gluPerspective(120.0F, 1.0F, 0.05F, 10.0F);
		GlStateManager.matrixMode(5888);
		GlStateManager.pushMatrix();
		GlStateManager.loadIdentity();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
		GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
		GlStateManager.enableBlend();
		GlStateManager.disableAlpha();
		GlStateManager.disableCull();
		GlStateManager.depthMask(false);
		GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
		int i = 8;

		for (int j = 0; j < 64; ++j)
		{
			GlStateManager.pushMatrix();
			float f = ((float) (j % i) / (float) i - 0.5F) / 64.0F;
			float f1 = ((float) (j / i) / (float) i - 0.5F) / 64.0F;
			float f2 = 0.0F;
			GlStateManager.translate(f, f1, 0.0F);
			GlStateManager.rotate(MathHelper.sin(this.panoramaTimer / 400.0F) * 25.0F + 20.0F, 1.0F, 0.0F, 0.0F);
			GlStateManager.rotate(-this.panoramaTimer * 0.1F, 0.0F, 1.0F, 0.0F);

			for (int k = 0; k < 6; ++k)
			{
				GlStateManager.pushMatrix();

				if (k == 1)
				{
					GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
				}

				if (k == 2)
				{
					GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
				}

				if (k == 3)
				{
					GlStateManager.rotate(-90.0F, 0.0F, 1.0F, 0.0F);
				}

				if (k == 4)
				{
					GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
				}

				if (k == 5)
				{
					GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
				}

				titlePanoramaPaths[k].bind();
				vertexBuffer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
				int l = 255 / (j + 1);
				float f3 = 0.0F;
				vertexBuffer.pos(-1.0D, -1.0D, 1.0D).tex(0.0D, 0.0D).color(255, 255, 255, l).endVertex();
				vertexBuffer.pos(1.0D, -1.0D, 1.0D).tex(1.0D, 0.0D).color(255, 255, 255, l).endVertex();
				vertexBuffer.pos(1.0D, 1.0D, 1.0D).tex(1.0D, 1.0D).color(255, 255, 255, l).endVertex();
				vertexBuffer.pos(-1.0D, 1.0D, 1.0D).tex(0.0D, 1.0D).color(255, 255, 255, l).endVertex();
				tessellator.draw();
				GlStateManager.popMatrix();
			}

			GlStateManager.popMatrix();
			GlStateManager.colorMask(true, true, true, false);
		}

		vertexBuffer.setTranslation(0.0D, 0.0D, 0.0D);
		GlStateManager.colorMask(true, true, true, true);
		GlStateManager.matrixMode(5889);
		GlStateManager.popMatrix();
		GlStateManager.matrixMode(5888);
		GlStateManager.popMatrix();
		GlStateManager.depthMask(true);
		GlStateManager.enableCull();
		GlStateManager.enableDepth();
	}

	public void updateScreen()
	{
		for (Image i : guiConfig.customImages)
		{
			if (i.ichBinEineSlideshow)
			{
				i.slideShow.update();
			}
		}

		if (guiConfig.background != null && guiConfig.background.ichBinEineSlideshow)
		{
			guiConfig.background.slideShow.update();
		}

		if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) && Keyboard.isKeyDown(Keyboard.KEY_R))
		{
			CustomMainMenu.INSTANCE.reload();

			if (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT))
			{
				mc.refreshResources();
			}
			mc.displayGuiScreen(new GuiMainMenu());
		}
	}

	private void rotateAndBlurSkybox(float partialTicks)
	{
		this.mc.getTextureManager().bindTexture(this.field_110351_G);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
		GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, 256, 256);
		GlStateManager.enableBlend();
		GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
		GlStateManager.colorMask(true, true, true, false);
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder vertexBuffer = tessellator.getBuffer();
		vertexBuffer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
		GlStateManager.disableAlpha();
		int i = 3;

		if (guiConfig.panorama.blur)
		{
			for (int j = 0; j < i; ++j)
			{
				float f = 1.0F / (float) (j + 1);
				int k = this.width;
				int l = this.height;
				float f1 = (float) (j - i / 2) / 256.0F;
				vertexBuffer.pos((double) k, (double) l, (double) this.zLevel).tex((double) (0.0F + f1), 1.0D).color(1.0F, 1.0F, 1.0F, f).endVertex();
				vertexBuffer.pos((double) k, 0.0D, (double) this.zLevel).tex((double) (1.0F + f1), 1.0D).color(1.0F, 1.0F, 1.0F, f).endVertex();
				vertexBuffer.pos(0.0D, 0.0D, (double) this.zLevel).tex((double) (1.0F + f1), 0.0D).color(1.0F, 1.0F, 1.0F, f).endVertex();
				vertexBuffer.pos(0.0D, (double) l, (double) this.zLevel).tex((double) (0.0F + f1), 0.0D).color(1.0F, 1.0F, 1.0F, f).endVertex();
			}
		}

		tessellator.draw();
		GlStateManager.enableAlpha();
		GlStateManager.colorMask(true, true, true, true);
	}

	private int modX(int posX, Alignment alignment)
	{
		return (int) (posX + (width * alignment.factorX));
	}

	private int modY(int posY, Alignment alignment)
	{
		return (int) (posY + (height * alignment.factorY));
	}

	@Override
	protected void actionPerformed(GuiButton button) throws IOException
	{
		if (button instanceof GuiCustomWrappedButton && this.guiConfig.name.equals("mainmenu"))
		{
			GuiCustomWrappedButton wrapped = (GuiCustomWrappedButton) button;
			if (wrapped.wrappedButton != null)
			{
				ActionPerformedEvent.Pre event = new ActionPerformedEvent.Pre(new GuiFakeMain(), wrapped.wrappedButton, new ArrayList<GuiButton>());
				if (MinecraftForge.EVENT_BUS.post(event))
				{
					return;
				}
				event.getButton().playPressSound(this.mc.getSoundHandler());
				if (this.equals(this.mc.currentScreen))
				{
					MinecraftForge.EVENT_BUS.post(new ActionPerformedEvent.Post(new GuiFakeMain(), wrapped.wrappedButton, new ArrayList<GuiButton>()));
				}
			}
		}
		else if (button.id >= 6000 && button instanceof GuiCustomButton)
		{
			GuiCustomButton custom = (GuiCustomButton) button;
			// It's one of mine :o
			if (custom.b.action != null)
			{
				custom.b.action.perform(custom.b, this);
			}
		}
	}

	public void tick()
	{
		this.guiConfig.tick();
	}
}
