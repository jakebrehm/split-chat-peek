package com.privateplus;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("privateplus")
public interface PrivatePlusConfig extends Config
{
	@ConfigItem(
		keyName = "countOutgoing",
		name = "Count sent messages",
		description = "Your own sent private messages also count as unread",
		position = 1
	)
	default boolean countOutgoing()
	{
		return false;
	}

	@ConfigItem(
		keyName = "countLoginLogout",
		name = "Count login/logout notices",
		description = "Friends' login/logout notices also count as unread",
		position = 2
	)
	default boolean countLoginLogout()
	{
		return false;
	}
}
