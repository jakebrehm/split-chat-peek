package com.splitchatpeek;

/**
 * How the Private tab signals unread private messages, controlled by
 * {@link SplitChatPeekConfig#indicatorStyle()}.
 */
public enum IndicatorStyle
{
	/**
	 * The game's native Private tab flash, which settles into a solid highlight.
	 */
	FLASH("Flash"),

	/**
	 * No indicator. Unread messages are still tracked and cleared normally, but
	 * there is no visual indication that they exist.
	 */
	NONE("None");

	private final String displayName;

	IndicatorStyle(String displayName)
	{
		this.displayName = displayName;
	}

	/**
	 * Returns the display name, which RuneLite shows in the settings dropdown.
	 * <p>
	 * Without this override, the dropdown would show the constant's name
	 * (e.g., "FLASH" instead of "Flash").
	 */
	@Override
	public String toString()
	{
		return displayName;
	}
}
