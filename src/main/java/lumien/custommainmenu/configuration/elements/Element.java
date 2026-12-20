package lumien.custommainmenu.configuration.elements;

import lumien.custommainmenu.configuration.GuiConfig;

public abstract class Element
{
	GuiConfig parent;

	public String identifier;
	public String anchorElement;
	public float scrollSpeed;

	public Element(GuiConfig parent)
	{
		this.parent = parent;
	}
}
