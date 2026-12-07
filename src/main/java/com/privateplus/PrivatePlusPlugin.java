package com.privateplus;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.events.BeforeRender;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.CommandExecuted;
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
	private SplitChatVisibility splitChatVisibility;

	@Inject
	private CommandHandler commandHandler;

	@Override
	protected void shutDown() throws Exception
	{
		clientThread.invoke(() ->
		{
			splitChatVisibility.restore();
			unreadMessages.clear();
		});
	}

	@Subscribe
	public void onBeforeRender(BeforeRender beforeRender)
	{
		splitChatVisibility.update();
		if (splitChatVisibility.isPeeking())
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

		unreadMessages.handle(chatMessage);
	}

	@Provides
	PrivatePlusConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(PrivatePlusConfig.class);
	}
}
