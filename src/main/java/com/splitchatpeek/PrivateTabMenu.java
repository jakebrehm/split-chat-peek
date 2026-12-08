package com.splitchatpeek;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.client.config.ConfigManager;

@Singleton
class PrivateTabMenu
{
	private static final String SHOW_OPTION = "Show split chat";
	private static final String HIDE_OPTION = "Hide split chat";

	@Inject
	private Client client;

	@Inject
	private SplitChatPeekConfig config;

	@Inject
	private ConfigManager configManager;

	void handle(MenuEntryAdded menuEntryAdded)
	{
		int widgetId = menuEntryAdded.getActionParam1();
		if (widgetId != InterfaceID.Chatbox.CHAT_PRIVATE)
		{
			return;
		}

		boolean hiding = config.hideSplitChat();
		String option = hiding ? SHOW_OPTION : HIDE_OPTION;

		// Ensure we're not adding the option multiple times
		for (MenuEntry entry : client.getMenu().getMenuEntries())
		{
			if (option.equals(entry.getOption()))
			{
				return;
			}
		}

		// NOTE: Menus are built from the bottom up
		client.getMenu().createMenuEntry(1)
			.setOption(option)
			.setTarget("")
			.setType(MenuAction.RUNELITE)
			.onClick(entry -> setHiding(!hiding));
	}

	private void setHiding(boolean hiding)
	{
		configManager.setConfiguration(SplitChatPeekConfig.GROUP, SplitChatPeekConfig.HIDE_SPLIT_CHAT_KEY, hiding);
	}
}
