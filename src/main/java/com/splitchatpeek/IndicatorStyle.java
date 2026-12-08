package com.splitchatpeek;

public enum IndicatorStyle
{
	FLASH("Flash"),
	NONE("None");

	private final String name;

	IndicatorStyle(String name)
	{
		this.name = name;
	}

	@Override
	public String toString()
	{
		// Show the more readable name in the plugin settings
		return name;
	}
}
