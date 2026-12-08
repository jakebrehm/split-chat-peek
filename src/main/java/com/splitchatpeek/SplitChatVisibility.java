package com.splitchatpeek;

import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;

@Singleton
class SplitChatVisibility
{
	@Inject
	private Client client;

	@Getter
	private boolean peeking;

	private boolean hiddenByPlugin;

	void update(boolean hotkeyPeek)
	{
		Widget splitChat = getSplitChat();
		if (splitChat == null)
		{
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
			// isSelfHidden instead of isHidden to avoid overriding hiding via in-game settings
			if (!splitChat.isSelfHidden())
			{
				splitChat.setHidden(true);
				hiddenByPlugin = true;
			}
		}
	}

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

	private boolean isHoveringPrivateTab()
	{
		Widget privateTab = getPrivateTab();
		return privateTab != null
			&& !privateTab.isHidden()
			&& privateTab.contains(client.getMouseCanvasPosition());
	}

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
