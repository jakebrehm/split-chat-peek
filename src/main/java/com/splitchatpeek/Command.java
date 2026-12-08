package com.splitchatpeek;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

enum Command
{
	FAKE_MESSAGE(true, "scpin", "scpfake", "scpmock"),
	ALERT(true, "scpalert");

	private static final Map<String, Command> BY_ALIAS = new HashMap<>();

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

	static Command fromAlias(String alias)
	{
		return BY_ALIAS.get(alias.toLowerCase(Locale.ROOT));
	}
}
