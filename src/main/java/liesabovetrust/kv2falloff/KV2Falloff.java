package liesabovetrust.kv2falloff;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KV2Falloff implements ModInitializer {
	public static final String MOD_ID = "kv2falloff";

	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final Holder<Attribute> TERMINAL_VELOCITY = Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, id("terminal_velocity"), new RangedAttribute(
			"terminal_velocity",
			-1,        // Note: vanilla Minecraft's terminal velocity is 3.92 blocks per tick. Often it is a good place to start.
			-Double.MAX_VALUE, 	 // everything below zero is ignored so might as well allow every value below zero.
			Double.MAX_VALUE 	// values above 5 are not recommended, but why limit the creativity.
	).setSyncable(true).setSentiment(Attribute.Sentiment.NEUTRAL));

	public static final Holder<Attribute> LIMIT_FALL_DAMAGE = Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, id("limit_fall_damage"), new RangedAttribute(
			"limit_fall_damage",
			Double.MAX_VALUE,
			0,
			Double.MAX_VALUE
	).setSyncable(true).setSentiment(Attribute.Sentiment.NEGATIVE));

	@Override
	public void onInitialize() {
		LOGGER.info("Hello Fabric world!");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
