package com.splitchatpeek;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarClientID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.config.ConfigManager;

/**
 * Determines whether the player is currently typing, allowing the peek hotkey
 * to be ignored if pressing it would also type text.
 * <p>
 * The game has no single "is typing" flag, and the Key Remapping plugin keeps
 * its own flag private, so this provides an educated guess.
 * <p>
 * Must be called on the client thread, since it reads widgets and varcs.
 */
@Singleton
class TypingDetector
{
	/**
	 * The name of the RuneLite config group.
	 */
	private static final String RUNELITE_CONFIG_GROUP = "runelite";

	/**
	 * The RuneLite config key storing whether Key Remapping is enabled, which
	 * is the plugin's class name in lowercase.
	 */
	private static final String KEY_REMAPPING_ENABLED_KEY = "keyremappingplugin";

	/**
	 * Text the Key Remapping plugin shows in the chatbox while chat is locked.
	 * When it's missing, the player has presumably pressed Enter and is typing.
	 */
	private static final String PRESS_ENTER_TO_CHAT = "Press Enter to Chat...";

	@Inject
	private Client client;

	@Inject
	private ConfigManager configManager;

	/**
	 * Returns whether keys pressed right now would be typed in the chatbox.
	 * <p>
	 * If any of these is true, the player is considered typing:
	 * <ul>
	 *     <li>An input prompt is open in the chatbox.</li>
	 *     <li>Key Remapping is on and the chatbox input doesn't show
	 *     {@link #PRESS_ENTER_TO_CHAT}, meaning chat is unlocked.</li>
	 *     <li>Key Remapping is off and a chat message has been started. Without
	 *     Key Remapping the chatbox is always unlocked, so this is the best
	 *     available signal.</li>
	 * </ul>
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
			Widget input = client.getWidget(InterfaceID.Chatbox.INPUT);
			return input != null && input.getText() != null && !input.getText().endsWith(PRESS_ENTER_TO_CHAT);
		}

		// Without Key Remapping the chatbox will always accept text
		String typed = client.getVarcStrValue(VarClientID.CHATINPUT);
		return typed != null && !typed.isEmpty();
	}

	/**
	 * Returns whether RuneLite's Key Remapping plugin is enabled.
	 */
	private boolean isKeyRemappingEnabled()
	{
		return Boolean.parseBoolean(configManager.getConfiguration(RUNELITE_CONFIG_GROUP, KEY_REMAPPING_ENABLED_KEY));
	}
}
