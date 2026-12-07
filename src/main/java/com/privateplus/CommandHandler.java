package com.privateplus;

import java.util.Arrays;
import javax.inject.Inject;
import javax.inject.Named;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.events.CommandExecuted;

@Slf4j
class CommandHandler
{
	@Inject
	private Client client;

	@Inject
	@Named("developerMode")
	private boolean developerMode;

	void handle(CommandExecuted commandExecuted)
	{
		String executedCommand = commandExecuted.getCommand();
		Command command = Command.fromAlias(executedCommand);
		if (command == null)
		{
			return;
		}

		if (command.devOnly && !developerMode)
		{
			return;
		}

		String[] arguments = commandExecuted.getArguments();
		switch (command)
		{
			case FAKE_MESSAGE:
				sendFakeMessage(executedCommand, arguments);
				break;
			default:
				log.debug("Unhandled command: {}", command);
		}
	}

	private void sendFakeMessage(String alias, String[] arguments)
	{
		if (arguments.length < 2)
		{
			String usage = "Usage: ::" + alias + " <name> <message>";
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", usage, null);
			return;
		}

		// NOTE: This currently only supports usernames without spaces
		String sender = arguments[0];
		String message = String.join(" ", Arrays.copyOfRange(arguments, 1, arguments.length));
		client.addChatMessage(ChatMessageType.PRIVATECHAT, sender, message, null);
	}
}
