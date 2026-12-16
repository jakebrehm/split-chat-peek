package com.splitchatpeek;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.events.CommandExecuted;
import net.runelite.client.util.Text;

/**
 * Runs the commands defined in {@link Command}.
 */
@Slf4j
@Singleton
class CommandHandler
{
	@Inject
	private Client client;

	@Inject
	@Named("developerMode")
	private boolean developerMode;

	@Inject
	private PrivateTabAlert privateTabAlert;

	/**
	 * Dispatches commands, ignoring developer-only ones outside developer mode.
	 */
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
			case FAKE_INCOMING_MESSAGE:
				receiveFakeMessage(executedCommand, arguments);
				break;
			case ALERT:
				setPrivateAlert(executedCommand, arguments);
				break;
			default:
				log.debug("Unhandled command: {}", command);
		}
	}

	/**
	 * Adds a fake incoming private message locally. Sender must be one word.
	 */
	private void receiveFakeMessage(String alias, String[] arguments)
	{
		if (arguments.length < 2)
		{
			sendUsage(alias, "<name> <message>");
			return;
		}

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

	/**
	 * Shows usage in chat, escaped so angle brackets aren't parsed as tags.
	 */
	private void sendUsage(String alias, String syntax)
	{
		String usage = "Usage: ::" + alias + " " + syntax;
		client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", Text.escapeJagex(usage), null);
	}
}
