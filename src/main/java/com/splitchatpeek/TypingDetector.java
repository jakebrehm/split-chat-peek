package com.splitchatpeek;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarClientID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.config.ConfigManager;

@Singleton
class TypingDetector
{
	// Shown in the chatbox input by the Key Remapping plugin while chat is locked
	private static final String PRESS_ENTER_TO_CHAT = "Press Enter to Chat...";

	@Inject
	private Client client;

	@Inject
	private ConfigManager configManager;

	boolean isTyping()
	{
		// An input prompt is open in the chatbox
		if (client.getVarcIntValue(VarClientID.MESLAYERMODE) != 0)
		{
			return true;
		}

		if (isKeyRemappingEnabled())
		{
			Widget input = client.getWidget(InterfaceID.Chatbox.INPUT);
			return input != null && input.getText() != null && !input.getText().contains(PRESS_ENTER_TO_CHAT);
		}

		// Without Key Remapping the chatbox will always accept text
		String typed = client.getVarcStrValue(VarClientID.CHATINPUT);
		return typed != null && !typed.isEmpty();
	}

	private boolean isKeyRemappingEnabled()
	{
		return Boolean.parseBoolean(configManager.getConfiguration("runelite", "keyremappingplugin"));
	}
}
