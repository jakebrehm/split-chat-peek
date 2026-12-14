package com.splitchatpeek;

import java.awt.event.KeyEvent;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import net.runelite.client.config.Keybind;
import net.runelite.client.input.KeyListener;

/**
 * Tracks whether the peek hotkey is being held.
 * <p>
 * RuneLite's {@code HotkeyListener} isn't used because it consumes matching
 * keys. Instead, observing key events allows for a more natural keybinding
 * experience, especially if conflicts occur. For example, with Key Remapping's
 * WASD camera, a peek hotkey on W would peek but not turn the camera if it were
 * consumed. By not consuming, W does both.
 * <p>
 * This class only updates {@link #held}, which is read by the plugin once per
 * frame. The game is never touched. Note that this value is written on the
 * Event Dispatch Thread (EDT) and read on the client thread, which is why it's
 * marked volatile.
 */
@Singleton
class PeekHotkey implements KeyListener
{
	@Inject
	private SplitChatPeekConfig config;

	/**
	 * Whether the peek hotkey is currently held down.
	 */
	@Getter
	private volatile boolean held;

	/**
	 * Unused, but required by {@link KeyListener}.
	 *
	 * @param e the event to be processed
	 */
	@Override
	public void keyTyped(KeyEvent e)
	{
	}

	/**
	 * Marks the hotkey as held when the pressed key and modifiers match the
	 * keybind. Note that holding a hotkey sends repeated press events, which
	 * is harmless in this context.
	 *
	 * @param e the event to match, which is never consumed
	 */
	@Override
	public void keyPressed(KeyEvent e)
	{
		if (config.peekHotkey().matches(e))
		{
			held = true;
		}
	}

	/**
	 * Marks the hotkey as released when the keybind's key or one of its
	 * modifiers is released.
	 * <p>
	 * Modifiers are checked separately because
	 * {@link Keybind#matches(KeyEvent)} only matches the bound key. Without
	 * this, e.g., releasing Shift before C in Shift+C would leave peeking stuck
	 * on.
	 *
	 * @param e the event to match, which is never consumed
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

	/**
	 * Returns whether the event's key is one of the keybind's modifier keys.
	 *
	 * @param keybind the keybind whose modifiers to check against
	 * @param e the key event to check
	 */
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
	 * Marks the hotkey as released when the client window loses focus, since
	 * the key's release event would never arrive.
	 */
	@Override
	public void focusLost()
	{
		held = false;
	}
}
