package com.splitchatpeek;

import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;

/**
 * Hides split private chat and shows it while peeking. Only un-hides what it
 * hid itself, so the game's own hiding isn't overridden.
 */
@Singleton
class SplitChatVisibility
{
	@Inject
	private Client client;

	/**
	 * True while peeking with visible messages, as of the last update.
	 */
	@Getter
	private boolean peeking;

	private boolean hiddenByPlugin;

	/**
	 * Hides split chat, or shows it while the player is peeking.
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
	 * Shows split chat again if this class hid it. Safe to call every frame.
	 */
	private void restore()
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
	 * Shows split chat if this class hid it, and ends any peek.
	 */
	void reset()
	{
		restore();
		peeking = false;
	}

	private boolean isHoveringPrivateTab()
	{
		Widget privateTab = getPrivateTab();
		return privateTab != null
			&& !privateTab.isHidden()
			&& privateTab.contains(client.getMouseCanvasPosition());
	}

	/**
	 * Checks the lines' text, not their hidden state, since the game "hides"
	 * split chat by emptying its lines in some cases, like a collapsed chatbox.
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

	private Widget getSplitChat()
	{
		return client.getWidget(InterfaceID.PmChat.CONTAINER);
	}

	private Widget getPrivateTab()
	{
		return client.getWidget(InterfaceID.Chatbox.CHAT_PRIVATE);
	}
}
