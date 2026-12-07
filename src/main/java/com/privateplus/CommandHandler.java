package com.privateplus;

import java.util.Arrays;
import javax.inject.Inject;
import javax.inject.Named;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.events.CommandExecuted;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarClientID;
import net.runelite.api.widgets.Widget;

@Slf4j
class CommandHandler
{
	@Inject
	private Client client;

	@Inject
	@Named("developerMode")
	private boolean developerMode;

	private static final int CHAT_ALERT_SCRIPT = 182;
	private static final int PRIVATE_TAB_INDEX = 3;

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
			String usage = "Usage: ::" + alias + " <name> <message>";
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", usage, null);
			return;
		}

		// NOTE: This currently only supports usernames without spaces
		String sender = arguments[0];
		String message = String.join(" ", Arrays.copyOfRange(arguments, 1, arguments.length));
		client.addChatMessage(ChatMessageType.PRIVATECHAT, sender, message, null);
	}

	private void setPrivateAlert(String alias, String[] arguments)
	{
		if (arguments.length < 1)
		{
			String usage = "Usage: ::" + alias + " [start | stop]";
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", usage, null);
			return;
		}

		// Start flash script
		if (arguments[0].equalsIgnoreCase("start"))
		{
			runPrivateAlert(249);
			return;
		}

		if (arguments[0].equalsIgnoreCase("stop"))
		{
			runPrivateAlert(0);
			return;
		}
	}

	private void runPrivateAlert(int value)
	{
		Widget privateTabGraphic = client.getWidget(InterfaceID.Chatbox.CHAT_PRIVATE_GRAPHIC);
		if (privateTabGraphic == null)
		{
			return;
		}

		client.setVarcIntValue(VarClientID.CHAT_ALERT_PRIVATE, value);
		privateTabGraphic.setOnTimerListener(CHAT_ALERT_SCRIPT, PRIVATE_TAB_INDEX);
		privateTabGraphic.setHasListener(true);
	}
}
