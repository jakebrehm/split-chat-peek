package com.privateplus;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.events.CommandExecuted;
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
	private CommandHandler commandHandler;

	@Subscribe
	public void onCommandExecuted(CommandExecuted commandExecuted)
	{
		commandHandler.handle(commandExecuted);
	}

	@Provides
	PrivatePlusConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(PrivatePlusConfig.class);
	}
}
