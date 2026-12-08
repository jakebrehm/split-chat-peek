package com.splitchatpeek;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class PluginLauncher
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(SplitChatPeekPlugin.class);
		RuneLite.main(args);
	}
}
