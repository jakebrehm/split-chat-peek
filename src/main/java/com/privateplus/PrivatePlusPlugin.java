package com.privateplus;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.BeforeRender;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.CommandExecuted;
import net.runelite.api.events.GameStateChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@Slf4j
@PluginDescriptor(
	name = "Private Plus"
)
public class PrivatePlusPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private PrivatePlusConfig config;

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

	private boolean hopping;

	@Override
	protected void shutDown() throws Exception
	{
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

	@Subscribe
	public void onBeforeRender(BeforeRender beforeRender)
	{
		splitChatVisibility.update();
		if (splitChatVisibility.isPeeking() && unreadMessages.getCount() > 0)
		{
			unreadMessages.clear();
			privateTabAlert.stop();
		}
	}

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



		// Only clear on logout; hopping worlds should not reset
		if (gameStateChanged.getGameState() == GameState.LOGIN_SCREEN)
		{
			unreadMessages.clear();
		}
	}

	@Subscribe
	public void onCommandExecuted(CommandExecuted commandExecuted)
	{
		commandHandler.handle(commandExecuted);
	}

	@Subscribe
	public void onChatMessage(ChatMessage chatMessage)
	{
		if (splitChatVisibility.isPeeking())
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

	@Provides
	PrivatePlusConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(PrivatePlusConfig.class);
	}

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
}
