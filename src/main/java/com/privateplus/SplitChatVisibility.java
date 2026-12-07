package com.privateplus;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;

@Singleton
class SplitChatVisibility
{
	@Inject
	private Client client;

	private boolean hiddenByPlugin;

	void update()
	{
		Widget splitChat = getSplitChat();
		if (splitChat == null)
		{
			hiddenByPlugin = false;
			return;
		}

		if (isHoveringPrivateTab())
		{
			restore();
		}
		else if (!splitChat.isSelfHidden())
		// isSelfHidden instead of isHidden to avoid overriding hiding via in-game settings
		{
			splitChat.setHidden(true);
			hiddenByPlugin = true;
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

	private Widget getSplitChat()
	{
		return client.getWidget(InterfaceID.PmChat.CONTAINER);
	}

	private Widget getPrivateTab()
	{
		return client.getWidget(InterfaceID.Chatbox.CHAT_PRIVATE);
	}
}
