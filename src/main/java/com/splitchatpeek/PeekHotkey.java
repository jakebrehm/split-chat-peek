package com.splitchatpeek;

import java.awt.event.KeyEvent;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import net.runelite.client.config.Keybind;
import net.runelite.client.input.KeyListener;

@Singleton
class PeekHotkey implements KeyListener
{
	@Inject
	private SplitChatPeekConfig config;

	@Getter
	private volatile boolean held;

	@Override
	public void keyTyped(KeyEvent e)
	{
	}

	@Override
	public void keyPressed(KeyEvent e)
	{
		if (config.peekHotkey().matches(e))
		{
			held = true;
		}
	}

	@Override
	public void keyReleased(KeyEvent e)
	{
		Keybind keybind = config.peekHotkey();
		Integer releasedModifier = Keybind.getModifierForKeyCode(e.getKeyCode());
		boolean releasedKeybindModifier = releasedModifier != null && (keybind.getModifiers() & releasedModifier) != 0;

		if (keybind.matches(e) || releasedKeybindModifier)
		{
			held = false;
		}
	}

	@Override
	public void focusLost()
	{
		held = false;
	}
}
