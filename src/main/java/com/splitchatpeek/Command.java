package com.splitchatpeek;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Chat commands typed as "::alias args". Aliases must be lowercase and unique
 * (duplicates throw on load). Handle new commands in {@link CommandHandler}.
 */
enum Command
{
	/**
	 * Mocks an incoming private message locally.
	 * <p>
	 * Usage: {@code ::scpin <name> <message>}
	 */
	FAKE_INCOMING_MESSAGE(true, "scpin"),

	/**
	 * Starts or stops the Private tab's native alert.
	 * <p>
	 * Usage: {@code ::scpalert <start | stop>}
	 */
	ALERT(true, "scpalert");

	private static final Map<String, Command> BY_ALIAS = new HashMap<>();

	// Runs once on load, throws on duplicate aliases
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

	final boolean devOnly;

	private final Set<String> aliases;

	Command(boolean devOnly, String... aliases)
	{
		this.devOnly = devOnly;
		this.aliases = Set.of(aliases);
	}

	/**
	 * Looks up a command by alias, ignoring case, or {@code null} if not found.
	 */
	static Command fromAlias(String alias)
	{
		return BY_ALIAS.get(alias.toLowerCase(Locale.ROOT));
	}
}
