package com.splitchatpeek;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarClientID;
import net.runelite.api.widgets.Widget;

/**
 * Triggers the game's own Private tab alert. When a private message arrives,
 * the game sets {@link VarClientID#CHAT_ALERT_PRIVATE} to 249 and attaches
 * script 182 to the tab, which counts it down each client tick (flashing) until
 * 25 (solid). Since the varc alone does nothing, both are set here. Found with
 * RuneLite's inspectors, so a game update could break this.
 */
@Singleton
class PrivateTabAlert
{
	private static final int CHAT_ALERT_SCRIPT = 182;
	private static final int PRIVATE_TAB_INDEX = 3;
	private static final int ALERT_START = 249;
	private static final int ALERT_STOP = 0;

	@Inject
	private Client client;

	/**
	 * Flashes the Private tab, then leaves it solid. False if it isn't loaded.
	 */
	boolean start()
	{
		return run(ALERT_START);
	}

	/**
	 * Returns the Private tab to normal. False if it isn't loaded.
	 */
	boolean stop()
	{
		return run(ALERT_STOP);
	}

	/**
	 * Whether the Private tab is flashing or solid from an alert.
	 */
	boolean isActive()
	{
		return client.getVarcIntValue(VarClientID.CHAT_ALERT_PRIVATE) != ALERT_STOP;
	}

	/**
	 * Re-attaches the script every time, since it detaches itself once solid.
	 */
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
