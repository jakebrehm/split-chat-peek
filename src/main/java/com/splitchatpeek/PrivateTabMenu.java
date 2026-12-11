package com.splitchatpeek;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.client.config.ConfigManager;

/**
 * Adds a right-click menu option to the Private tab that toggles split chat
 * hiding.
 * <p>
 * The purpose of the plugin is to hide the split private chat until the player
 * is ready to read it, so it is hidden by default. However, a player may want
 * to temporarily show the split private chat without needing to peek (e.g.,
 * when being social), so an option exists to essentially disable the plugin's
 * hiding functionality.
 * <p>
 * In order to avoid confusion for the player, the option reads and writes the
 * same {@link SplitChatPeekConfig#hideSplitChat()} setting shown in the
 * plugin's settings, so the two always agree.
 * <p>
 * Note that the added menu option is client-only. Nothing is sent to the
 * server.
 */
@Singleton
class PrivateTabMenu
{
	/**
	 * Text to display in the right-click menu of the Private tab while hiding
	 * is on.
	 */
	private static final String SHOW_OPTION = "Show split chat";

	/**
	 * Text to display in the right-click menu of the Private tab while hiding
	 * is off.
	 */
	private static final String HIDE_OPTION = "Hide split chat";

	@Inject
	private Client client;

	@Inject
	private SplitChatPeekConfig config;

	@Inject
	private ConfigManager configManager;

	/**
	 * Adds the appropriate entry to the right-click menu of the Private tab
	 * based on the value of {@link SplitChatPeekConfig#hideSplitChat()}. The
	 * entry will always be added second from the bottom on the menu, above the
	 * "Cancel" option.
	 * <p>
	 * {@link MenuEntryAdded} events fire once per entry, so this will run
	 * multiple times for the Private tab. Logic is included to ensure the entry
	 * is only added once.
	 *
	 * @param menuEntryAdded the RuneLite event fired for each entry the game
	 *                       adds to a menu
	 */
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

		// Menus are built from the bottom up: 0 is "Cancel", last is left-click
		client.getMenu().createMenuEntry(1)
			.setOption(option)
			.setTarget("")
			.setType(MenuAction.RUNELITE)
			.onClick(entry -> setHiding(!hiding));
	}

	/**
	 * Saves the {@link SplitChatPeekConfig#hideSplitChat()} setting. RuneLite
	 * then fires {@code ConfigChanged}, which {@link SplitChatPeekPlugin}
	 * handles just as if the player had changed the setting in the plugin's
	 * settings.
	 *
	 * @param hiding {@code true} to hide split private chat; {@code false} to
	 *               show it as normal
	 */
	private void setHiding(boolean hiding)
	{
		configManager.setConfiguration(SplitChatPeekConfig.GROUP, SplitChatPeekConfig.HIDE_SPLIT_CHAT_KEY, hiding);
	}
}
