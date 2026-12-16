package com.splitchatpeek;

/**
 * How the Private tab signals unread private messages.
 */
public enum IndicatorStyle
{
	/**
	 * The game's native flash, which settles into a solid highlight.
	 */
	FLASH("Flash"),

	/**
	 * No indicator. Unread messages are still tracked.
	 */
	NONE("None");

	private final String displayName;

	IndicatorStyle(String displayName)
	{
		this.displayName = displayName;
	}

	/**
	 * Shown in the settings dropdown instead of the constant's name.
	 */
	@Override
	public String toString()
	{
		return displayName;
	}
}
