package com.remindme;

import net.runelite.client.plugins.Plugin;

/**
 * A reminder, or a group of them, driven by the plugin: started and stopped with it, re-evaluated every game
 * tick and animated every client tick. The plugin also registers each one on the event bus, for those that
 * track game events.
 */
public interface Reminder
{
	void startUp(Plugin plugin);

	void shutDown();

	/**
	 * Re-evaluates the reminder. Called on the client thread, once per game tick.
	 */
	void update();

	/**
	 * Advances the flash animation. Called on the client thread, every client tick.
	 */
	void animate();

	/**
	 * Hides the reminder and forgets what it tracked, e.g. on logout.
	 */
	void hide();
}
