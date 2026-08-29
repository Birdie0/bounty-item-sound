package com.birdie.bountyitemsound;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import net.runelite.client.externalplugins.ExternalPluginManager;
import net.runelite.api.gameval.ItemID;
import net.runelite.client.RuneLite;
import org.junit.Test;

public class BountyItemSoundPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(BountyItemSoundPlugin.class);
		RuneLite.main(args);
	}

	@Test
	public void testDefaultSound()
	{
		assertEquals(BountyItemSoundConfig.XP_LAMP_SOUND_ID, new BountyItemSoundConfig() {
		}.soundId());
		assertTrue(new BountyItemSoundConfig() {
		}.replaceSharkPaintSound());
	}

	@Test
	public void testBountyItems()
	{
		assertTrue(BountyItemSoundPlugin.isRewardItem(ItemID.SAILING_BULL_SHARK_JAW));
		assertTrue(BountyItemSoundPlugin.isRewardItem(ItemID.SAILING_VEILED_KRAKEN_INK_SAC));
		assertTrue(BountyItemSoundPlugin.isRewardItem(ItemID.SAILING_PAINT_SHARK));
		assertFalse(BountyItemSoundPlugin.isRewardItem(ItemID.BOTTLED_STORM));
	}
}
