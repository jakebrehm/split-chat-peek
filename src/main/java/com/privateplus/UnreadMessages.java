package com.privateplus;

import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.events.ChatMessage;

@Slf4j
@Singleton
class UnreadMessages
{
	@Inject
	private PrivatePlusConfig config;

	@Getter
	private int count;

	boolean handle(ChatMessage chatMessage)
	{
		if (!isCounted(chatMessage.getType()))
		{
			return false;
		}

		count++;
		log.debug("Unread messages: {}", count);
		return true;
	}

	void clear()
	{
		if (count == 0)
		{
			return;
		}

		count = 0;
		log.debug("Unread messages cleared");
	}

	private boolean isCounted(ChatMessageType type)
	{
		switch (type)
		{
			case PRIVATECHAT:
			case MODPRIVATECHAT:
				return true;
			case LOGINLOGOUTNOTIFICATION:
				return config.countLoginLogout();
			default:
				return false;
		}
	}
}
