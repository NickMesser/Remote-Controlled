package net.messer.remote_controlled.item.custom;

import net.messer.remote_controlled.config.RemoteControlledConfig;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.util.List;

public class RemoteControl extends AbstractRemoteControl {

    public RemoteControl(Settings settings) {
        super(settings);
    }

    private static RemoteControlledConfig.RemoteConfig config() {
        return RemoteControlledConfig.REMOTE_CONFIG;
    }

    @Override
    protected List<? extends String> getBlockBlacklist() {
        return config().BLOCK_BLACKLIST.get();
    }

    @Override
    protected int getRange() {
        return config().RANGE_OF_REMOTE.get();
    }

    @Override
    protected boolean canAffordUse(PlayerEntity user, ItemStack stack) {
        int cost = config().XP_PER_USE.get();
        if (cost <= 0 || getTotalXp(user) >= cost)
            return true;
        sendMessage(user, Text.translatable("message.remote_controlled.not_enough_xp"));
        return false;
    }

    @Override
    protected void payForUse(PlayerEntity user, ItemStack stack) {
        int cost = config().XP_PER_USE.get();
        if (cost > 0)
            user.addExperience(-cost);
    }

    /**
     * PlayerEntity#totalExperience desyncs whenever levels are spent at enchanting tables
     * or anvils (vanilla never updates it there), so recompute from the level bar instead.
     */
    private static int getTotalXp(PlayerEntity player) {
        int level = player.experienceLevel;
        int levelXp;
        if (level <= 16) {
            levelXp = level * level + 6 * level;
        } else if (level <= 31) {
            levelXp = (int) (2.5 * level * level - 40.5 * level + 360);
        } else {
            levelXp = (int) (4.5 * level * level - 162.5 * level + 2220);
        }
        return levelXp + Math.round(player.experienceProgress * player.getNextLevelExperience());
    }
}
