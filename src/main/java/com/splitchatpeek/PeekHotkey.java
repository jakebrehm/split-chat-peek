package com.splitchatpeek;

import java.awt.event.KeyEvent;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import net.runelite.client.config.Keybind;
import net.runelite.client.input.KeyListener;

/**
 * Tracks whether the peek hotkey is held. Keys are never consumed, unlike with
 * RuneLite's {@code HotkeyListener}, so they keep their normal function.
 */
@Singleton
class PeekHotkey implements KeyListener
{
	@Inject
	private SplitChatPeekConfig config;

	/**
	 * Volatile because it's written on the EDT and read on the client thread.
	 */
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

	/**
	 * Also checks modifiers, since {@code Keybind.matches} only matches the key
	 * itself (releasing Shift before C in Shift+C would leave the peek stuck).
	 */
	@Override
	public void keyReleased(KeyEvent e)
	{
		Keybind keybind = config.peekHotkey();
		if (keybind.matches(e) || isKeybindModifier(keybind, e))
		{
			held = false;
		}
	}

	private boolean isKeybindModifier(Keybind keybind, KeyEvent e)
	{
		// The key's modifier bit flag, or null if it isn't a modifier
		Integer modifier = Keybind.getModifierForKeyCode(e.getKeyCode());
		if (modifier == null)
		{
			return false;
		}

		return (keybind.getModifiers() & modifier) != 0;
	}

	/**
	 * The key's release event never arrives once the window loses focus.
	 */
	@Override
	public void focusLost()
	{
		held = false;
	}
}
