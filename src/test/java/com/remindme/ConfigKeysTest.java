package com.remindme;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class ConfigKeysTest
{
	@Test
	public void camelCaseJoinsWords()
	{
		assertEquals("ringOfRecoil", ConfigKeys.camelCase("RING_OF_RECOIL"));
	}

	@Test
	public void camelCaseKeepsOneWord()
	{
		assertEquals("facemask", ConfigKeys.camelCase("FACEMASK"));
	}

	@Test
	public void capitalizeUppercasesFirstLetterOnly()
	{
		assertEquals("RingOfRecoilEquip", ConfigKeys.capitalize("ringOfRecoilEquip"));
	}

	@Test
	public void capitalizeLeavesEmptyText()
	{
		assertEquals("", ConfigKeys.capitalize(""));
	}
}
