package com.splitchatpeek;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Keybind;

/**
 * The plugin's settings. Never change {@link #GROUP} or a key after release
 * without a migration, or players' saved settings will reset.
 */
@ConfigGroup(SplitChatPeekConfig.GROUP)
public interface SplitChatPeekConfig extends Config
{
	/**
	 * The config group every setting is saved under.
	 */
	String GROUP = "splitchatpeek";

	// Setting keys, for code that reads or writes a setting by key
	String HIDE_SPLIT_CHAT_KEY = "hideSplitChat";
	String INDICATOR_STYLE_KEY = "indicatorStyle";
	String REFLASH_KEY = "reflash";
	String PEEK_HOTKEY_KEY = "peekHotkey";
	String DISABLE_WHILE_TYPING_KEY = "disablePeekHotkeyWhileTyping";

	@ConfigItem(
		keyName = HIDE_SPLIT_CHAT_KEY,
		name = "Hide split chat",
		description = "Hide split private chat until you peek. "
			+ "Also toggled from the Private tab's right-click menu",
		position = 0
	)
	default boolean hideSplitChat()
	{
		return true;
	}

	@ConfigItem(
		keyName = INDICATOR_STYLE_KEY,
		name = "Unread indicator",
		description = "How the Private tab shows unread private messages",
		position = 1
	)
	default IndicatorStyle indicatorStyle()
	{
		return IndicatorStyle.FLASH;
	}

	@ConfigItem(
		keyName = REFLASH_KEY,
		name = "Re-flash on new message",
		description = "Restart the flash for every new message, even if the Private tab is already lit",
		position = 2
	)
	default boolean reflash()
	{
		return true;
	}

	@ConfigItem(
		keyName = PEEK_HOTKEY_KEY,
		name = "Peek hotkey",
		description = "Hold to show split private chat. Avoid letters if not using the Key Remapping plugin",
		position = 3
	)
	default Keybind peekHotkey()
	{
		return Keybind.NOT_SET;
	}

	@ConfigItem(
		keyName = DISABLE_WHILE_TYPING_KEY,
		name = "Disable peek hotkey while typing",
		description = "Ignore the peek hotkey while typing in the chatbox or an input prompt",
		position = 4
	)
	default boolean disablePeekHotkeyWhileTyping()
	{
		return true;
	}
}
