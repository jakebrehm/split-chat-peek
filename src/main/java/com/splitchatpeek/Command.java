package com.splitchatpeek;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The plugin's chat commands, each triggered by one or more aliases.
 * <p>
 * RuneLite treats any chat message starting with "::" as a command. The word
 * after "::" is the command name, and anything after that is arguments
 * (separated by spaces). Players can type aliases in any case.
 * <p>
 * To add a command:
 * <ul>
 *     <li>Add a constant here. Aliases must be lowercase and unique across all
 *     commands. A duplicated alias will throw when the plugin loads.</li>
 *     <li>Handle the new constant in {@link CommandHandler}, which dispatches
 *     commands and implements their behavior.</li>
 * </ul>
 */
enum Command
{
	/**
	 * Mocks an incoming private message for testing purposes. The message is
	 * fake, meaning it is local-only and never gets sent to the server.
	 * <p>
	 * Usage: {@code ::scpin <name> <message>}
	 */
	FAKE_MESSAGE(true, "scpin", "scpfake", "scpmock"),

	/**
	 * Starts or stops the Private tab's native alert for testing purposes.
	 * <p>
	 * Usage: {@code ::scpalert <start | stop>}
	 */
	ALERT(true, "scpalert");

	/**
	 * Maps every alias to its command. Supports {@link #fromAlias}.
	 */
	private static final Map<String, Command> BY_ALIAS = new HashMap<>();

	// Builds the alias lookup and throws when encountering duplicate aliases.
	// Runs once when the enum loads, after all constants exist.
	static
	{
		for (Command command : values())
		{
			for (String alias : command.aliases)
			{
				if (BY_ALIAS.put(alias, command) != null)
				{
					throw new IllegalStateException("Duplicate command alias: " + alias);
				}
			}
		}
	}

	/**
	 * Whether the command only works in developer mode.
	 */
	final boolean devOnly;

	/**
	 * The lowercase names that trigger this command.
	 */
	private final Set<String> aliases;

	Command(boolean devOnly, String... aliases)
	{
		this.devOnly = devOnly;
		this.aliases = Set.of(aliases);
	}

	/**
	 * Looks up a command by alias, ignoring case.
	 *
	 * @param alias the command name typed after "::"
	 * @return the matching command, or {@code null} if the alias doesn't
	 *         belong to this plugin
	 */
	static Command fromAlias(String alias)
	{
		return BY_ALIAS.get(alias.toLowerCase(Locale.ROOT));
	}
}
