package com.splitchatpeek;

import com.google.inject.Provides;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.events.BeforeRender;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.CommandExecuted;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.input.KeyManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

/**
 * Receives RuneLite's events and decides when each helper acts.
 */
@PluginDescriptor(
	name = "Split Chat Peek",
	description = "Hide split private messages and peek at them on hover or hotkey",
	tags = {"private", "message", "chat", "pm", "split", "hide", "peek", "fixed"}
)
public class SplitChatPeekPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private SplitChatPeekConfig config;

	@Inject
	private ClientThread clientThread;

	@Inject
	private UnreadMessages unreadMessages;

	@Inject
	private PrivateTabAlert privateTabAlert;

	@Inject
	private SplitChatVisibility splitChatVisibility;

	@Inject
	private CommandHandler commandHandler;

	@Inject
	private KeyManager keyManager;

	@Inject
	private PeekHotkey peekHotkey;

	@Inject
	private TypingDetector typingDetector;

	@Inject
	private PrivateTabMenu privateTabMenu;

	/**
	 * Tells a hop apart from a region load, since both set {@code LOGGED_IN}.
	 */
	private boolean hopping;

	@Override
	protected void startUp() throws Exception
	{
		keyManager.registerKeyListener(peekHotkey);
	}

	/**
	 * Resets all state, since the singleton helpers outlive the plugin. Only
	 * stops the alert if messages are unread, leaving the game's alerts alone.
	 */
	@Override
	protected void shutDown() throws Exception
	{
		keyManager.unregisterKeyListener(peekHotkey);
		clientThread.invoke(() ->
		{
			splitChatVisibility.reset();
			clearUnread();
		});
	}

	/**
	 * Runs every frame to hide or peek split chat and clear seen messages.
	 */
	@Subscribe
	public void onBeforeRender(BeforeRender beforeRender)
	{
		if (!isHidingActive())
		{
			splitChatVisibility.reset();
			return;
		}

		splitChatVisibility.update(isHotkeyPeeking());
		if (splitChatVisibility.isPeeking())
		{
			clearUnread();
		}
	}

	/**
	 * Clears unread messages on logout and re-flashes the Private tab post-hop.
	 */
	@Subscribe
	public void onGameStateChanged(GameStateChanged gameStateChanged)
	{
		switch (gameStateChanged.getGameState())
		{
			case LOGIN_SCREEN:
				hopping = false;
				unreadMessages.clear();
				break;
			case HOPPING:
				hopping = true;
				break;
			case LOGGED_IN:
				if (hopping)
				{
					hopping = false;
					relightAfterHop();
				}
				break;
		}
	}

	@Subscribe
	public void onCommandExecuted(CommandExecuted commandExecuted)
	{
		commandHandler.handle(commandExecuted);
	}

	/**
	 * Counts unread private messages and flashes the Private tab.
	 */
	@Subscribe
	public void onChatMessage(ChatMessage chatMessage)
	{
		if (!isHidingActive() || splitChatVisibility.isPeeking())
		{
			return;
		}

		if (!unreadMessages.handle(chatMessage) || config.indicatorStyle() != IndicatorStyle.FLASH)
		{
			return;
		}

		if (config.reflash() || !privateTabAlert.isActive())
		{
			privateTabAlert.start();
		}
	}

	/**
	 * Clears unread messages when split chat is disabled in-game.
	 */
	@Subscribe
	public void onVarbitChanged(VarbitChanged varbitChanged)
	{
		if (varbitChanged.getVarpId() != VarPlayerID.OPTION_PM || isSplitChatEnabled())
		{
			return;
		}

		clearUnread();
	}

	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded menuEntryAdded)
	{
		privateTabMenu.handle(menuEntryAdded);
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged configChanged)
	{
		if (!configChanged.getGroup().equals(SplitChatPeekConfig.GROUP))
		{
			return;
		}

		switch (configChanged.getKey())
		{
			case SplitChatPeekConfig.INDICATOR_STYLE_KEY:
				onIndicatorStyleChanged();
				break;
			case SplitChatPeekConfig.HIDE_SPLIT_CHAT_KEY:
				onHideSplitChatChanged();
				break;
		}
	}

	/**
	 * Re-flashes or clears the Private tab for the new style.
	 */
	private void onIndicatorStyleChanged()
	{
		IndicatorStyle style = config.indicatorStyle();
		clientThread.invoke(() ->
		{
			if (unreadMessages.getCount() == 0)
			{
				return;
			}

			if (style == IndicatorStyle.FLASH)
			{
				privateTabAlert.start();
			}
			else
			{
				privateTabAlert.stop();
			}
		});
	}

	private void onHideSplitChatChanged()
	{
		if (config.hideSplitChat())
		{
			return;
		}

		clientThread.invoke(this::clearUnread);
	}

	private boolean isSplitChatEnabled()
	{
		return client.getVarpValue(VarPlayerID.OPTION_PM) == 1;
	}

	/**
	 * Whether hiding is on in both the plugin's settings and in-game.
	 */
	private boolean isHidingActive()
	{
		return config.hideSplitChat() && isSplitChatEnabled();
	}

	/**
	 * Tries flashing each client tick until the Private tab loads post-hop.
	 */
	private void relightAfterHop()
	{
		clientThread.invokeLater(() ->
		{
			if (unreadMessages.getCount() == 0 || config.indicatorStyle() != IndicatorStyle.FLASH)
			{
				return true;
			}

			return privateTabAlert.start();
		});
	}

	private boolean isHotkeyPeeking()
	{
		if (!peekHotkey.isHeld())
		{
			return false;
		}

		return !config.disablePeekHotkeyWhileTyping() || !typingDetector.isTyping();
	}

	/**
	 * Clears unread messages and stops the alert, if any messages are unread.
	 */
	private void clearUnread()
	{
		if (unreadMessages.getCount() == 0)
		{
			return;
		}

		unreadMessages.clear();
		privateTabAlert.stop();
	}

	@Provides
	SplitChatPeekConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(SplitChatPeekConfig.class);
	}
}
