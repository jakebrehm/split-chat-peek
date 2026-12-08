package com.splitchatpeek;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import javax.inject.Inject;
import javax.inject.Named;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.events.CommandExecuted;
import net.runelite.client.util.Text;

@Slf4j
class CommandHandler
{
	@Inject
	private Client client;

	@Inject
	@Named("developerMode")
	private boolean developerMode;

	@Inject
	private PrivateTabAlert privateTabAlert;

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
			case ALERT:
				setPrivateAlert(executedCommand, arguments);
				break;
			default:
				log.debug("Unhandled command: {}", command);
		}
	}

	private void sendFakeMessage(String alias, String[] arguments)
	{
		if (arguments.length < 2)
		{
			sendUsage(alias, "<name> <message>");
			return;
		}

		// NOTE: This currently only supports usernames without spaces
		String sender = arguments[0];
		String message = String.join(" ", Arrays.copyOfRange(arguments, 1, arguments.length));
		client.addChatMessage(ChatMessageType.PRIVATECHAT, sender, message, null);
	}

	private void setPrivateAlert(String alias, String[] arguments)
	{
		Map<String, Runnable> subcommands = Map.of(
			"start", privateTabAlert::start,
			"stop", privateTabAlert::stop
		);

		String subcommand = arguments.length > 0 ? arguments[0].toLowerCase(Locale.ROOT) : "";
		Runnable action = subcommands.get(subcommand);
		if (action == null)
		{
			// TreeSet sorts names so the usage order is stable
			String options = String.join(" | ", new TreeSet<>(subcommands.keySet()));
			sendUsage(alias, "<" + options + ">");
			return;
		}

		action.run();
	}

	private void sendUsage(String alias, String syntax)
	{
		String usage = "Usage: ::" + alias + " " + syntax;
		client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", Text.escapeJagex(usage), null);
	}
}
