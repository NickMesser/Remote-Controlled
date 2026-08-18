package net.messer.remote_controlled.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.ArrayList;
import java.util.List;

public class RemoteControlledConfig{
    public static class RemoteConfig{
        public final ForgeConfigSpec.ConfigValue<Integer> XP_PER_USE;
        public final ForgeConfigSpec.ConfigValue<Integer> RANGE_OF_REMOTE;
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> BLOCK_BLACKLIST;

        RemoteConfig(ForgeConfigSpec.Builder builder){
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
        public final ForgeConfigSpec.ConfigValue<Integer> ENERGY_PER_USE;
        public final ForgeConfigSpec.ConfigValue<Integer> RANGE_OF_REMOTE;
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> BLOCK_BLACKLIST;
        public final ForgeConfigSpec.ConfigValue<Long> ENERGY_REMOTE_CAPACITY;
        public final ForgeConfigSpec.ConfigValue<Long> ENERGY_MAX_IO;

        EnergyRemoteConfig(ForgeConfigSpec.Builder builder){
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
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final RemoteConfig REMOTE_CONFIG = new RemoteConfig(BUILDER);
    public static final EnergyRemoteConfig ENERGY_REMOTE_CONFIG = new EnergyRemoteConfig(BUILDER);
    public static final ForgeConfigSpec CONFIG = BUILDER.build();
}
