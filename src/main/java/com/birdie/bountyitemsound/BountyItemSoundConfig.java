package com.birdie.bountyitemsound;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("bounty-item-sound")
public interface BountyItemSoundConfig extends Config
{
	int XP_LAMP_SOUND_ID = 2655;

	@ConfigItem(
		keyName = "soundId",
		name = "Replacement sound ID",
		description = "Sound effect ID to play for Sailing bounty items and Shark paint"
	)
	default int soundId()
	{
		return XP_LAMP_SOUND_ID;
	}

	@ConfigItem(
		keyName = "replaceSharkPaintSound",
		name = "Replace Shark paint sound",
		description = "Replace the sound played when receiving Shark paint"
	)
	default boolean replaceSharkPaintSound()
	{
		return true;
	}
}
