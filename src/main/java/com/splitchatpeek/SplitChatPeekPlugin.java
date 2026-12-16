package com.splitchatpeek;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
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
 * Coordinates the plugin. Receives RuneLite's events and decides when each
 * helper acts.
 */
@Slf4j
@PluginDescriptor(
	name = "Split Chat Peek"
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
	 * Whether world hopping is in progress. {@code LOGGED_IN} also fires after
	 * every region load (e.g., teleports), so this enables telling them apart.
	 */
	private boolean hopping;

	/**
	 * Registers the peek hotkey listener.
	 */
	@Override
	protected void startUp() throws Exception
	{
		keyManager.registerKeyListener(peekHotkey);
	}

	/**
	 * Unregisters the peek hotkey listener and resets all state.
	 * <p>
	 * The helpers are singletons that survive the plugin being disabled, so
	 * their state must be reset here.
	 * <p>
	 * Only stops the alert if there were unread messages, so an alert triggered
	 * by the game will be left alone.
	 */
	@Override
	protected void shutDown() throws Exception
	{
		keyManager.unregisterKeyListener(peekHotkey);
		clientThread.invoke(() ->
		{
			if (unreadMessages.getCount() > 0)
			{
				privateTabAlert.stop();
			}
			splitChatVisibility.restore();
			unreadMessages.clear();
		});
	}

	/**
	 * Hides split chat or shows it while peeking, and clears unread messages
	 * once the player has seen them. When hiding is off, nothing happens. Runs
	 * every frame.
	 *
	 * @param beforeRender the RuneLite event fired before each frame is drawn
	 */
	@Subscribe
	public void onBeforeRender(BeforeRender beforeRender)
	{
		if (!config.hideSplitChat())
		{
			splitChatVisibility.restore();
			return;
		}

		splitChatVisibility.update(isHotkeyPeeking());
		if (splitChatVisibility.isPeeking() && unreadMessages.getCount() > 0)
		{
			unreadMessages.clear();
			privateTabAlert.stop();
		}
	}

	/**
	 * Clears unread messages on logout, and re-triggers a Private tab flash
	 * after a world hop.
	 *
	 * @param gameStateChanged the RuneLite event fired when the game state
	 *                         changes, e.g., logging in or hopping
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

	/**
	 * Forwards chat commands to {@link CommandHandler}.
	 *
	 * @param commandExecuted the RuneLite event fired when the player sends a
	 *                        chat message starting with "::"
	 */
	@Subscribe
	public void onCommandExecuted(CommandExecuted commandExecuted)
	{
		commandHandler.handle(commandExecuted);
	}

	/**
	 * Counts incoming private messages as unread and flashes the Private tab
	 * when appropriate.
	 *
	 * @param chatMessage the RuneLite event fired for each new chat message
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
	 * Clears unread messages when split chat is turned off in the game's
	 * settings.
	 *
	 * @param varbitChanged the RuneLite event fired when a varbit or varp
	 *                      changes
	 */
	@Subscribe
	public void onVarbitChanged(VarbitChanged varbitChanged)
	{
		if (varbitChanged.getVarpId() != VarPlayerID.OPTION_PM || isSplitChatEnabled())
		{
			return;
		}

		if (unreadMessages.getCount() > 0)
		{
			unreadMessages.clear();
			privateTabAlert.stop();
		}
	}

	/**
	 * Forwards new menu entries to {@link PrivateTabMenu}.
	 *
	 * @param menuEntryAdded the RuneLite event fired for each entry the game
	 *                       adds to a menu
	 */
	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded menuEntryAdded)
	{
		privateTabMenu.handle(menuEntryAdded);
	}

	/**
	 * Reacts to changes in the plugin's settings.
	 *
	 * @param configChanged the RuneLite event fired when any setting changes
	 */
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
	 * Re-flashes or clears the Private tab to match the new indicator style.
	 * Retains unread messages.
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

	/**
	 * Clears unread messages when hiding is turned off.
	 */
	private void onHideSplitChatChanged()
	{
		if (config.hideSplitChat())
		{
			return;
		}

		clientThread.invoke(() ->
		{
			if (unreadMessages.getCount() > 0)
			{
				unreadMessages.clear();
				privateTabAlert.stop();
			}
		});
	}

	/**
	 * Returns whether split chat is turned on in the game's settings.
	 */
	private boolean isSplitChatEnabled()
	{
		return client.getVarpValue(VarPlayerID.OPTION_PM) == 1;
	}

	/**
	 * Returns whether the plugin should act, i.e., hiding is on in the plugin's
	 * settings and split chat is on in the game's settings.
	 */
	private boolean isHidingActive()
	{
		return config.hideSplitChat() && isSplitChatEnabled();
	}

	/**
	 * Re-flashes the Private tab after a hop if messages are still unread.
	 * <p>
	 * The tab may not be loaded yet directly after hopping, so this retries
	 * every client tick until the alert is applied.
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

	/**
	 * Returns whether the peek hotkey counts as peeking this frame, i.e., the
	 * hotkey is held and the player isn't typing (if appropriate).
	 */
	private boolean isHotkeyPeeking()
	{
		if (!peekHotkey.isHeld())
		{
			return false;
		}

		return !config.disablePeekHotkeyWhileTyping() || !typingDetector.isTyping();
	}

	/**
	 * Tells RuneLite how to create {@link SplitChatPeekConfig}.
	 */
	@Provides
	SplitChatPeekConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(SplitChatPeekConfig.class);
	}
}
