package com.privateplus;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Keybind;

@ConfigGroup(PrivatePlusConfig.GROUP)
public interface PrivatePlusConfig extends Config
{
	String GROUP = "privateplus";

	@ConfigItem(
		keyName = "indicatorStyle",
		name = "Unread indicator",
		description = "How the Private tab shows unread private messages",
		position = 0
	)
	default IndicatorStyle indicatorStyle()
	{
		return IndicatorStyle.FLASH;
	}

	@ConfigItem(
		keyName = "reflash",
		name = "Re-flash on new message",
		description = "Restart the flash for every new message, even if the Private tab is already lit",
		position = 1
	)
	default boolean reflash()
	{
		return true;
	}

	@ConfigItem(
		keyName = "peekHotkey",
		name = "Peek hotkey",
		description = "Hold to show split private chat. Avoid letters if not using the Key Remapping plugin",
		position = 2
	)
	default Keybind peekHotkey()
	{
		return Keybind.NOT_SET;
	}

	@ConfigItem(
		keyName = "disablePeekHotkeyWhileTyping",
		name = "Disable peek hotkey while typing",
		description = "Ignore the peek hotkey while typing in the chatbox or an input prompt",
		position = 3
	)
	default boolean disablePeekHotkeyWhileTyping()
	{
		return true;
	}
}
