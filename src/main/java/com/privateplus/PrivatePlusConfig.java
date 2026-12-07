package com.privateplus;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("privateplus")
public interface PrivatePlusConfig extends Config
{
	@ConfigItem(
		keyName = "indicatorStyle",
		name = "Unread indicator",
		description = "How the Private tab shows unread private messages",
		position = 0
	)
	default IndicatorStyle indicatorStyle()
	{
		return IndicatorStyle.FLASH;
	}

	@ConfigItem(
		keyName = "reflash",
		name = "Re-flash on new message",
		description = "Restart the flash for every new message, even if the Private tab is already lit",
		position = 1
	)
	default boolean reflash()
	{
		return true;
	}
}
