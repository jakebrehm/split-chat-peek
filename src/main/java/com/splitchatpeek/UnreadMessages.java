package com.splitchatpeek;

import javax.inject.Singleton;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.events.ChatMessage;

/**
 * Counts private messages that arrived while split chat was hidden.
 */
@Slf4j
@Singleton
class UnreadMessages
{
	@Getter
	private int count;

	/**
	 * Counts incoming private messages. Returns whether the message counted.
	 */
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

	/**
	 * Only incoming private messages count. Login/logout notices are excluded,
	 * since the game can time them out of split chat.
	 */
	private boolean isCounted(ChatMessageType type)
	{
		return type == ChatMessageType.PRIVATECHAT || type == ChatMessageType.MODPRIVATECHAT;
	}
}
