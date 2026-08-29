package com.birdie.bountyitemsound;

import com.google.inject.Provides;
import java.util.Set;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.PostClientTick;
import net.runelite.api.events.SoundEffectPlayed;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ServerNpcLoot;
import net.runelite.client.game.ItemStack;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@PluginDescriptor(
	name = "Bounty Item Sound",
	description = "Replaces the sound played for Sailing bounty items",
	tags = {"sailing", "bounty", "sound"}
)
public class BountyItemSoundPlugin extends Plugin
{
	private static final int PENDING_TICKS = 2;
	private static final Set<Integer> BOUNTY_ITEM_IDS = Set.of(
		ItemID.SAILING_ALBATROSS_BEAK,
		ItemID.SAILING_ALBATROSS_FEATHER,
		ItemID.SAILING_ARMOURED_KRAKEN_INK_SAC,
		ItemID.SAILING_ARMOURED_KRAKEN_TENTACLE,
		ItemID.SAILING_BULL_SHARK_JAW,
		ItemID.SAILING_BULL_SHARK_LIVER,
		ItemID.SAILING_BUTTERFLY_RAY_FIN,
		ItemID.SAILING_BUTTERFLY_RAY_SKIN,
		ItemID.SAILING_EAGLE_RAY_FIN,
		ItemID.SAILING_EAGLE_RAY_SKIN,
		ItemID.SAILING_FRIGATEBIRD_BEAK,
		ItemID.SAILING_FRIGATEBIRD_FEATHER,
		ItemID.SAILING_GREAT_WHITE_SHARK_JAW,
		ItemID.SAILING_GREAT_WHITE_SHARK_LIVER,
		ItemID.SAILING_HAMMERHEAD_SHARK_JAW,
		ItemID.SAILING_HAMMERHEAD_SHARK_LIVER,
		ItemID.SAILING_MANTA_RAY_FIN,
		ItemID.SAILING_MANTA_RAY_SKIN,
		ItemID.SAILING_OSPREY_BEAK,
		ItemID.SAILING_OSPREY_FEATHER,
		ItemID.SAILING_PYGMY_KRAKEN_INK_SAC,
		ItemID.SAILING_PYGMY_KRAKEN_TENTACLE,
		ItemID.SAILING_SPINED_KRAKEN_INK_SAC,
		ItemID.SAILING_SPINED_KRAKEN_TENTACLE,
		ItemID.SAILING_STINGRAY_FIN,
		ItemID.SAILING_STINGRAY_SKIN,
		ItemID.SAILING_TERN_BEAK,
		ItemID.SAILING_TERN_FEATHER,
		ItemID.SAILING_TIGER_SHARK_JAW,
		ItemID.SAILING_TIGER_SHARK_LIVER,
		ItemID.SAILING_VAMPYRE_KRAKEN_INK_SAC,
		ItemID.SAILING_VAMPYRE_KRAKEN_TENTACLE,
		ItemID.SAILING_VEILED_KRAKEN_INK_SAC,
		ItemID.SAILING_VEILED_KRAKEN_TENTACLE
	);

	@Inject
	private Client client;

	@Inject
	private BountyItemSoundConfig config;

	private boolean pendingRewardSound;
	private boolean sharkPaintPresent;
	private int pendingUntilTick;

	@Provides
	BountyItemSoundConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(BountyItemSoundConfig.class);
	}

	@Override
	protected void shutDown()
	{
		pendingRewardSound = false;
		sharkPaintPresent = false;
	}

	@Subscribe
	public void onServerNpcLoot(ServerNpcLoot event)
	{
		if (event.getItems().stream().anyMatch(item -> isRewardItem(item.getId())))
		{
			armReplacement();
		}
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() != InventoryID.INV)
		{
			return;
		}

		boolean paintPresent = event.getItemContainer().contains(ItemID.SAILING_PAINT_SHARK);
		if (paintPresent && !sharkPaintPresent && config.replaceSharkPaintSound())
		{
			armReplacement();
		}
		sharkPaintPresent = paintPresent;
	}

	@Subscribe
	public void onSoundEffectPlayed(SoundEffectPlayed event)
	{
		if (!pendingRewardSound || client.getTickCount() > pendingUntilTick)
		{
			return;
		}

		pendingRewardSound = false;
		event.consume();
		if (config.soundId() > 0)
		{
			client.playSoundEffect(config.soundId());
		}
	}

	@Subscribe
	public void onPostClientTick(PostClientTick event)
	{
		if (pendingRewardSound && client.getTickCount() > pendingUntilTick)
		{
			pendingRewardSound = false;
		}
	}

	private void armReplacement()
	{
		pendingRewardSound = true;
		pendingUntilTick = client.getTickCount() + PENDING_TICKS;
	}

	static boolean isRewardItem(int itemId)
	{
		return BOUNTY_ITEM_IDS.contains(itemId) || itemId == ItemID.SAILING_PAINT_SHARK;
	}

}
