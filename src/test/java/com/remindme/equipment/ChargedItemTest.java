package com.remindme.equipment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import java.util.HashSet;
import java.util.Set;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class ChargedItemTest
{
	@Test
	public void configKeysAreCamelCaseAndUnique()
	{
		assertEquals("ringOfRecoil", ChargedItem.RING_OF_RECOIL.getConfigKey());
		assertEquals("efaritaysAid", ChargedItem.EFARITAYS_AID.getConfigKey());
		Set<String> keys = new HashSet<>();
		for (ChargedItem item : ChargedItem.values())
		{
			assertTrue(keys.add(item.getConfigKey()));
		}
	}

	@Test
	public void shownItemIsFirstVariant()
	{
		assertEquals(ItemID.NZONE_SALVE_AMULET_E, ChargedItem.SALVE_AMULET.getItemId());
		assertEquals(ItemID.RING_OF_RECOIL, ChargedItem.RING_OF_RECOIL.getItemId());
	}

	@Test
	public void variantsAndAlternativesSatisfy()
	{
		assertTrue(ChargedItem.RING_OF_RECOIL.isSatisfiedBy(ItemID.RING_OF_RECOIL));
		assertTrue(ChargedItem.RING_OF_RECOIL.isSatisfiedBy(ItemID.ZENYTE_RING_ENCHANTED_RECOIL));
		assertFalse(ChargedItem.RING_OF_RECOIL.isVariant(ItemID.ZENYTE_RING_ENCHANTED_RECOIL));
		assertFalse(ChargedItem.RING_OF_RECOIL.isSatisfiedBy(ItemID.RING_OF_LIFE));
	}

	@Test
	public void slayerBraceletsStandInForEachOther()
	{
		assertTrue(ChargedItem.BRACELET_OF_SLAUGHTER.isSatisfiedBy(ItemID.EXPEDITIOUS_BRACELET));
		assertTrue(ChargedItem.EXPEDITIOUS_BRACELET.isSatisfiedBy(ItemID.BRACELET_OF_SLAUGHTER));
	}

	@Test
	public void onlyGogglesAreLookedForInBank()
	{
		for (ChargedItem item : ChargedItem.values())
		{
			assertEquals(item == ChargedItem.PRESCRIPTION_GOGGLES, item.isCheckBank());
		}
		assertTrue(ChargedItem.PRESCRIPTION_GOGGLES.isVariant(ItemID.MM_ALCHEMIST_HAT_ALT));
	}
}
