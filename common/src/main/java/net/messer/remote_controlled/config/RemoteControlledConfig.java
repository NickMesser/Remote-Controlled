package net.messer.remote_controlled.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.ArrayList;
import java.util.List;

public class RemoteControlledConfig{
    public static class RemoteConfig{
        public final ModConfigSpec.ConfigValue<Integer> XP_PER_USE;
        public final ModConfigSpec.ConfigValue<Integer> RANGE_OF_REMOTE;
        public final ModConfigSpec.ConfigValue<List<? extends String>> BLOCK_BLACKLIST;

        RemoteConfig(ModConfigSpec.Builder builder){
            builder.push("Remote");
            XP_PER_USE = builder
                .comment("How much xp per use does the remote take? Default: 7. Set to -1 to disable the xp cost.")
                .defineInRange("xpPerUse", 7, -1, Integer.MAX_VALUE);
            RANGE_OF_REMOTE = builder
                .comment("How far can the remote work? Default is unlimited at -1. Anything over will also lock the remote to the dimension of the block.")
                .defineInRange("rangeOfRemote", -1, -1, Integer.MAX_VALUE);
            BLOCK_BLACKLIST = builder
                .comment("What blocks can the remote not control?")
                .defineList("blockBlackList", new ArrayList<>(), o -> o instanceof String);

            builder.pop();
        }
    }

    public static class EnergyRemoteConfig{
        public final ModConfigSpec.ConfigValue<Integer> ENERGY_PER_USE;
        public final ModConfigSpec.ConfigValue<Integer> RANGE_OF_REMOTE;
        public final ModConfigSpec.ConfigValue<List<? extends String>> BLOCK_BLACKLIST;
        public final ModConfigSpec.ConfigValue<Long> ENERGY_REMOTE_CAPACITY;
        public final ModConfigSpec.ConfigValue<Long> ENERGY_MAX_IO;

        EnergyRemoteConfig(ModConfigSpec.Builder builder){
            builder.push("EnergyRemote");
            ENERGY_PER_USE = builder
                .comment("How much energy per use does the remote take? Default: 4000")
                .defineInRange("energyPerUse", 4000, 0, Integer.MAX_VALUE);
            RANGE_OF_REMOTE = builder
                .comment("How far can the remote work? Default is unlimited at -1. Anything over will also lock the remote to the dimension of the block.")
                .defineInRange("rangeOfRemote", -1, -1, Integer.MAX_VALUE);
            BLOCK_BLACKLIST = builder
                .comment("What blocks can the remote not control?")
                .defineList("blockBlackList", new ArrayList<>(), o -> o instanceof String);
            ENERGY_REMOTE_CAPACITY = builder
                .comment("How much energy can the remote hold?")
                .defineInRange("energyRemoteCapacity", 200000L, 1L, Long.MAX_VALUE);
            ENERGY_MAX_IO = builder
                .comment("Maximum energy transfer rate into/out of the remote.")
                .defineInRange("energyMaxIO", 4000L, 1L, Long.MAX_VALUE);

            builder.pop();
        }
    }
    public static class GeneralConfig{
        public final ModConfigSpec.ConfigValue<Integer> MAX_CHANNELS;
        public final ModConfigSpec.ConfigValue<Boolean> REQUIRE_LOADED_CHUNK;

        GeneralConfig(ModConfigSpec.Builder builder){
            builder.push("General");
            MAX_CHANNELS = builder
                .comment("How many binding channels can a remote be upgraded to with Channel Upgrades?")
                .defineInRange("maxChannels", 5, 1, 64);
            REQUIRE_LOADED_CHUNK = builder
                .comment("If true, remotes only work while the bound block's chunk is already loaded (prevents remotes from force-loading chunks).")
                .define("requireLoadedChunk", false);

            builder.pop();
        }
    }

    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final RemoteConfig REMOTE_CONFIG = new RemoteConfig(BUILDER);
    public static final EnergyRemoteConfig ENERGY_REMOTE_CONFIG = new EnergyRemoteConfig(BUILDER);
    public static final GeneralConfig GENERAL_CONFIG = new GeneralConfig(BUILDER);
    public static final ModConfigSpec CONFIG = BUILDER.build();
}
