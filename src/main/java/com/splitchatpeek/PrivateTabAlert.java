package com.splitchatpeek;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarClientID;
import net.runelite.api.widgets.Widget;

@Singleton
class PrivateTabAlert
{
	// Game script that animates a chat tab's alert while CHAT_ALERT_PRIVATE counts down
	private static final int CHAT_ALERT_SCRIPT = 182; // Found using script inspector
	private static final int PRIVATE_TAB_INDEX = 3;
	private static final int ALERT_START = 249; // Found using var inspector
	private static final int ALERT_STOP = 0;

	@Inject
	private Client client;

	boolean start()
	{
		return run(ALERT_START);
	}

	boolean stop()
	{
		return run(ALERT_STOP);
	}

	boolean isActive()
	{
		return client.getVarcIntValue(VarClientID.CHAT_ALERT_PRIVATE) != ALERT_STOP;
	}

	private boolean run(int value)
	{
		Widget privateTabGraphic = client.getWidget(InterfaceID.Chatbox.CHAT_PRIVATE_GRAPHIC);
		if (privateTabGraphic == null)
		{
			return false;
		}

		client.setVarcIntValue(VarClientID.CHAT_ALERT_PRIVATE, value);
		privateTabGraphic.setOnTimerListener(CHAT_ALERT_SCRIPT, PRIVATE_TAB_INDEX);
		privateTabGraphic.setHasListener(true);
		return true;
	}
}
