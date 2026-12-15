package com.splitchatpeek;

import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;

/**
 * Hides split private chat, and shows it again while the player peeks.
 * <p>
 * Only split chat that this class hid is ever shown again (tracked by
 * {@link #hiddenByPlugin}). In other words, if the game hid it, this class will
 * not override it.
 * <p>
 * Called every frame on the client thread.
 */
@Singleton
class SplitChatVisibility
{
	@Inject
	private Client client;

	/**
	 * Whether the player is peeking and can actually see messages (as of the
	 * last {@link #update}).
	 */
	@Getter
	private boolean peeking;

	/**
	 * Whether this class is hiding the split chat.
	 */
	private boolean hiddenByPlugin;

	/**
	 * Hides split chat, or shows it if the player is hovering the Private tab
	 * or holding the peek hotkey. Meant to be called every frame.
	 *
	 * @param hotkeyPeek whether the peek hotkey counts as peeking this frame
	 */
	void update(boolean hotkeyPeek)
	{
		Widget splitChat = getSplitChat();
		if (splitChat == null)
		{
			// Not loaded (login screen, etc.), reset state
			hiddenByPlugin = false;
			peeking = false;
			return;
		}

		if (hotkeyPeek || isHoveringPrivateTab())
		{
			restore();
			peeking = hasVisibleMessages(splitChat);
		}
		else
		{
			peeking = false;
			// Only claim the container's own hidden flag if it isn't already
			// set, so restore() won't clear a flag the game already set.
			if (!splitChat.isSelfHidden())
			{
				splitChat.setHidden(true);
				hiddenByPlugin = true;
			}
		}
	}

	/**
	 * Shows split chat again if this class hid it, and does nothing otherwise.
	 * Safe to call every frame.
	 */
	void restore()
	{
		if (!hiddenByPlugin)
		{
			return;
		}

		Widget splitChat = getSplitChat();
		if (splitChat != null)
		{
			splitChat.setHidden(false);
		}
		hiddenByPlugin = false;
	}

	/**
	 * Returns whether the mouse is over the Private tab.
	 */
	private boolean isHoveringPrivateTab()
	{
		Widget privateTab = getPrivateTab();
		return privateTab != null
			&& !privateTab.isHidden()
			&& privateTab.contains(client.getMouseCanvasPosition());
	}

	/**
	 * Returns whether split chat is showing at least one message.
	 * <p>
	 * When the game "hides" split chat, such as when the "hide private chat
	 * when chatbox is hidden" setting is on with the chatbox collapsed, it only
	 * empties each message line. Therefore, visibility is based on the lines'
	 * text, not on whether they're hidden.
	 *
	 * @param splitChat the split chat container
	 */
	private boolean hasVisibleMessages(Widget splitChat)
	{
		if (splitChat.isHidden())
		{
			return false;
		}

		for (Widget line : splitChat.getDynamicChildren())
		{
			if (line != null && !line.isHidden() && line.getText() != null && !line.getText().isEmpty())
			{
				return true;
			}
		}

		return false;
	}

	/**
	 * Returns the split chat container, or {@code null} if it isn't loaded.
	 */
	private Widget getSplitChat()
	{
		return client.getWidget(InterfaceID.PmChat.CONTAINER);
	}

	/**
	 * Returns the Private tab, or {@code null} if it isn't loaded.
	 */
	private Widget getPrivateTab()
	{
		return client.getWidget(InterfaceID.Chatbox.CHAT_PRIVATE);
	}
}
