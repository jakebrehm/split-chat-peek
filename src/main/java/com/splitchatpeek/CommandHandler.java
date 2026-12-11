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

/**
 * Handles the plugin's chat commands, which are defined in {@link Command}.
 * <p>
 * {@link SplitChatPeekPlugin} forwards every {@link CommandExecuted} event to
 * {@link #handle}, which looks up the command, enforces developer-only
 * commands, and dispatches to the corresponding implementation below.
 * <p>
 * Event handlers run on the client thread, so {@link Client} usage is safe.
 */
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

	/**
	 * Executes a command by routing to the corresponding implementation. If
	 * the name from the event does not match an alias, or if a developer-only
	 * command is triggered outside of developer mode, nothing happens.
	 *
	 * @param commandExecuted the RuneLite event fired when the player sends a
	 *                        chat message starting with "::"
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
	 * Implements the {@link Command#FAKE_INCOMING_MESSAGE} command. Parses the
	 * arguments to determine the sender's username and message. If the name or
	 * message is missing, usage instructions are sent.
	 * <p>
	 * The message that is received as a result of using this command is fake.
	 * Nothing is ever sent to the game server.
	 * <p>
	 * Currently, the sender must be one word since arguments are split on
	 * spaces.
	 *
	 * @param alias the alias that triggered the command, so the usage message
	 *              matches it
	 * @param arguments the words typed after the alias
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

	/**
	 * Implements the {@link Command#ALERT} command. Parses the subcommand from
	 * the command's arguments and starts or stops the Private tab's alert, or
	 * sends usage instructions if the subcommand is invalid.
	 *
	 * @param alias the alias that triggered the command, so the usage message
	 *              matches it
	 * @param arguments the words typed after the alias
	 */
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
	 * Shows a command's usage message in chat. The text is escaped so that
	 * angle brackets in the syntax display literally instead of being parsed
	 * as chat formatting tags.
	 *
	 * @param alias the alias that triggered the command, so the usage message
	 *              matches it
	 * @param syntax the expected arguments and their valid values
	 */
	private void sendUsage(String alias, String syntax)
	{
		String usage = "Usage: ::" + alias + " " + syntax;
		client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", Text.escapeJagex(usage), null);
	}
}
