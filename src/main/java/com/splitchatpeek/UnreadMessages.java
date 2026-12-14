package com.splitchatpeek;

import javax.inject.Singleton;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.events.ChatMessage;

/**
 * Counts private messages that arrived while split chat was hidden.
 * <p>
 * This class only keeps the count. {@link SplitChatPeekPlugin} decides when to
 * record messages and when to clear them (peeking, logging out, or turning
 * hiding off).
 */
@Slf4j
@Singleton
class UnreadMessages
{
	/**
	 * The number of unread private messages. Only accessed on the client
	 * thread, so it doesn't need to be volatile.
	 */
	@Getter
	private int count;

	/**
	 * Counts the message if it's an incoming private message.
	 *
	 * @param chatMessage the RuneLite event fired for each new chat message
	 * @return {@code true} if the message was counted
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

	/**
	 * Resets the count to zero. Does nothing if it's already zero.
	 */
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
	 * Returns whether a message type is an incoming private message, which is
	 * the only chat type that counts as unread. Login/logout notices are
	 * excluded because the game can time them out of split chat.
	 *
	 * @param type the message's type
	 */
	private boolean isCounted(ChatMessageType type)
	{
		return type == ChatMessageType.PRIVATECHAT || type == ChatMessageType.MODPRIVATECHAT;
	}
}
