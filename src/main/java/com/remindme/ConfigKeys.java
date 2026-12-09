package com.remindme;

/**
 * Builds setting keys from enum constants.
 */
public final class ConfigKeys
{
	private ConfigKeys()
	{
	}

	/**
	 * An enum constant's name in camel case, e.g. "ringOfRecoil" for RING_OF_RECOIL.
	 */
	public static String camelCase(String constant)
	{
		StringBuilder key = new StringBuilder();
		for (String word : constant.toLowerCase().split("_"))
		{
			key.append(key.length() == 0 ? word : capitalize(word));
		}
		return key.toString();
	}

	public static String capitalize(String text)
	{
		return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
	}
}
