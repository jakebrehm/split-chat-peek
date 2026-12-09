package com.splitchatpeek;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarClientID;
import net.runelite.api.widgets.Widget;

/**
 * Drives the game's native alert animation on the chatbox's Private tab.
 * <p>
 * The game tracks the alert with the varc {@link VarClientID#CHAT_ALERT_PRIVATE}.
 * When a private message arrives, it sets the varc to {@code 249} and attaches
 * client script {@code 182} as the timer listener of the Private tab's graphic.
 * The script decrements the varc by one every client tick (~20 ms) and redraws
 * the tab, so it flashes until the value reaches {@code 25}. The script then
 * detaches itself and the tab stays solid until the alert is cleared, which
 * sets the varc to {@code 0}.
 * <p>
 * Setting the varc alone does nothing visible because no script is running to
 * animate it, so this class sets the varc <em>and</em> re-attaches the script.
 * <p>
 * Note that these values were found using RuneLite's Var and Script Inspectors
 * and may change without warning when the game updates.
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
	 * Starts the alert, which flashes the Private tab and then leaves it solid.
	 *
	 * @return {@code true} if the alert was applied; {@code false} if the
	 *         Private tab hasn't loaded yet
	 */
	boolean start()
	{
		return run(ALERT_START);
	}

	/**
	 * Clears the alert and returns the Private tab to its normal appearance.
	 *
	 * @return {@code true} if the alert was applied; {@code false} if the
	 *         Private tab hasn't loaded yet
	 */
	boolean stop()
	{
		return run(ALERT_STOP);
	}

	/**
	 * Returns whether the Private tab is flashing or solid from an alert.
	 */
	boolean isActive()
	{
		return client.getVarcIntValue(VarClientID.CHAT_ALERT_PRIVATE) != ALERT_STOP;
	}

	/**
	 * Sets the alert varc and re-attaches the game's alert script to the
	 * Private tab.
	 * <p>
	 * The script detaches itself once the alert settles so it has to be
	 * re-attached on every call, including when clearing. Otherwise, the tab
	 * is never redrawn.
	 *
	 * @param value the alert varc value; {@link #ALERT_START} starts a flash
	 *              and {@link #ALERT_STOP} clears it
	 * @return {@code true} if the alert was applied; {@code false} if the
	 *         Private tab hasn't loaded yet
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
