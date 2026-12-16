package com.splitchatpeek;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarClientID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.config.ConfigManager;

/**
 * Guesses whether the player is typing, so the peek hotkey can be ignored.
 * Neither the game nor Key Remapping exposes an "is typing" flag.
 */
@Singleton
class TypingDetector
{
	private static final String RUNELITE_CONFIG_GROUP = "runelite";

	/**
	 * Key Remapping's on/off state, stored under its class name in lowercase.
	 */
	private static final String KEY_REMAPPING_ENABLED_KEY = "keyremappingplugin";

	/**
	 * Shown in the chatbox input by Key Remapping while chat is locked.
	 */
	private static final String PRESS_ENTER_TO_CHAT = "Press Enter to Chat...";

	@Inject
	private Client client;

	@Inject
	private ConfigManager configManager;

	/**
	 * Returns whether keys pressed right now would be typed as text.
	 */
	boolean isTyping()
	{
		// An input prompt is open in the chatbox
		if (client.getVarcIntValue(VarClientID.MESLAYERMODE) != 0)
		{
			return true;
		}

		if (isKeyRemappingEnabled())
		{
			// Locked chat ends with the prompt; typed text ends with a cursor
			Widget input = client.getWidget(InterfaceID.Chatbox.INPUT);
			return input != null && input.getText() != null && !input.getText().endsWith(PRESS_ENTER_TO_CHAT);
		}

		// Without Key Remapping the chatbox will always accept text
		String typed = client.getVarcStrValue(VarClientID.CHATINPUT);
		return typed != null && !typed.isEmpty();
	}

	private boolean isKeyRemappingEnabled()
	{
		return Boolean.parseBoolean(configManager.getConfiguration(RUNELITE_CONFIG_GROUP, KEY_REMAPPING_ENABLED_KEY));
	}
}
