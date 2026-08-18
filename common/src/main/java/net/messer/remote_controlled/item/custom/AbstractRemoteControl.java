package net.messer.remote_controlled.item.custom;

import net.messer.remote_controlled.config.RemoteControlledConfig;
import net.messer.remote_controlled.util.InteractionGuards;
import net.messer.remote_controlled.util.ModAdvancements;
import net.messer.remote_controlled.util.RemoteScreenUser;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;
import java.util.Objects;

/**
 * Shared behavior for remotes: sneak + use binds the active channel to the targeted block,
 * use opens the bound block's screen (or activates it) from anywhere the config allows.
 */
public abstract class AbstractRemoteControl extends Item {

    private static final int BIND_RAYCAST_DISTANCE = 10;

    protected AbstractRemoteControl(Settings settings) {
        super(settings);
    }

    /** Registry id strings of blocks this remote may not control. */
    protected abstract List<? extends String> getBlockBlacklist();

    /** Maximum distance from the bound block, or -1 for unlimited. */
    protected abstract int getRange();

    /** Whether the user can pay this remote's cost; sends a failure message if not. */
    protected abstract boolean canAffordUse(PlayerEntity user, ItemStack stack);

    /** Deducts this remote's cost. Only called for non-creative players after canAffordUse passed. */
    protected abstract void payForUse(PlayerEntity user, ItemStack stack);

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        var stackInHand = user.getStackInHand(hand);
        if (world.isClient)
            return user.isSneaking() ? TypedActionResult.success(stackInHand) : TypedActionResult.pass(stackInHand);

        if (user.isSneaking())
            return bindToTargetedBlock(world, user, stackInHand);

        return useBoundBlock(world, user, stackInHand);
    }

    private TypedActionResult<ItemStack> bindToTargetedBlock(World world, PlayerEntity user, ItemStack stack) {
        HitResult hit = user.raycast(BIND_RAYCAST_DISTANCE, 0, false);
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK)
            return TypedActionResult.fail(stack);

        BlockState state = world.getBlockState(blockHit.getBlockPos());
        if (state.isAir())
            return TypedActionResult.fail(stack);

        if (isBlacklisted(state)) {
            sendError(user, Text.translatable("message.remote_controlled.blacklisted"));
            return TypedActionResult.fail(stack);
        }

        RemoteBindings.setActiveBinding(stack, RemoteTarget.of(blockHit.getBlockPos(), world, state));

        Text blockName = state.getBlock().getName().formatted(Formatting.YELLOW);
        int channels = RemoteBindings.getChannelCount(stack);
        if (channels > 1) {
            sendMessage(user, Text.translatable("message.remote_controlled.bound_channel",
                    RemoteBindings.getActiveChannel(stack) + 1, channels, blockName));
        } else {
            sendMessage(user, Text.translatable("message.remote_controlled.bound", blockName));
        }

        playSound(world, blockHit.getBlockPos(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.4f);
        if (world instanceof ServerWorld serverWorld) {
            BlockPos pos = blockHit.getBlockPos();
            serverWorld.spawnParticles(ParticleTypes.HAPPY_VILLAGER,
                    pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 5, 0.3, 0.3, 0.3, 0.0);
        }
        ModAdvancements.grant(user, ModAdvancements.BIND_BLOCK);

        return TypedActionResult.success(stack);
    }

    private TypedActionResult<ItemStack> useBoundBlock(World world, PlayerEntity user, ItemStack stack) {
        RemoteTarget target = RemoteBindings.getActiveTarget(stack);
        if (target == null)
            return TypedActionResult.fail(stack);

        ServerWorld blockWorld = Objects.requireNonNull(world.getServer()).getWorld(target.worldKey());
        if (blockWorld == null)
            return failAndClear(user, stack);

        if (RemoteControlledConfig.GENERAL_CONFIG.REQUIRE_LOADED_CHUNK.get() && !blockWorld.isChunkLoaded(target.pos())) {
            sendError(user, Text.translatable("message.remote_controlled.chunk_not_loaded"));
            return TypedActionResult.fail(stack);
        }

        BlockState state = blockWorld.getBlockState(target.pos());
        if (state.getBlock() != target.block())
            return failAndClear(user, stack);

        if (isBlacklisted(state)) {
            sendError(user, Text.translatable("message.remote_controlled.blacklisted"));
            return TypedActionResult.fail(stack);
        }

        if (!canUseRemote(user, stack, target))
            return TypedActionResult.fail(stack);

        BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(target.pos()), Direction.UP, target.pos(), false);
        if (user instanceof ServerPlayerEntity serverPlayer
                && !InteractionGuards.canInteract(serverPlayer, blockWorld, target.pos(), hit)) {
            sendError(user, Text.translatable("message.remote_controlled.protected"));
            return TypedActionResult.fail(stack);
        }

        if (!user.isCreative())
            payForUse(user, stack);

        openBlock(blockWorld, user, target, state, hit);
        playSound(world, user.getBlockPos(), SoundEvents.UI_BUTTON_CLICK.value(), 0.35f, 1.0f);
        if (world.getRegistryKey() != target.worldKey())
            ModAdvancements.grant(user, ModAdvancements.CROSS_DIMENSION);

        return TypedActionResult.success(stack, true);
    }

    private void openBlock(ServerWorld blockWorld, PlayerEntity user, RemoteTarget target, BlockState state, BlockHitResult hit) {
        ScreenHandler handlerBefore = user.currentScreenHandler;

        // The state factory handles double chests, locks and the like; fall back to the
        // block entity for modded blocks that only expose a factory there, then to onUse
        // for blocks without screens (levers, doors, ...).
        NamedScreenHandlerFactory factory = state.createScreenHandlerFactory(blockWorld, target.pos());
        if (factory == null && blockWorld.getBlockEntity(target.pos()) instanceof NamedScreenHandlerFactory blockEntityFactory)
            factory = blockEntityFactory;

        if (factory != null) {
            user.openHandledScreen(factory);
        } else {
            state.onUse(blockWorld, user, hit);
        }

        if (user.currentScreenHandler != handlerBefore)
            ((RemoteScreenUser) user).remote_controlled$setRemoteScreenHandler(user.currentScreenHandler);
    }

    private TypedActionResult<ItemStack> failAndClear(PlayerEntity user, ItemStack stack) {
        RemoteBindings.clearActiveBinding(stack);
        sendError(user, Text.translatable("message.remote_controlled.block_not_found"));
        return TypedActionResult.fail(stack);
    }

    private boolean canUseRemote(PlayerEntity user, ItemStack stack, RemoteTarget target) {
        if (user.isCreative())
            return true;

        int range = getRange();
        if (range != -1) {
            if (user.getWorld().getRegistryKey() != target.worldKey()) {
                sendError(user, Text.translatable("message.remote_controlled.wrong_dimension"));
                return false;
            }
            if (!target.pos().isWithinDistance(user.getPos(), range)) {
                sendError(user, Text.translatable("message.remote_controlled.out_of_range"));
                return false;
            }
        }

        return canAffordUse(user, stack);
    }

    protected boolean isBlacklisted(BlockState state) {
        return getBlockBlacklist().contains(Registries.BLOCK.getId(state.getBlock()).toString());
    }

    protected void sendMessage(PlayerEntity player, Text message) {
        player.sendMessage(message, true);
    }

    /** Sends an actionbar message with an error buzz so failures are audible. */
    protected void sendError(PlayerEntity player, Text message) {
        player.sendMessage(message, true);
        playSound(player.getWorld(), player.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_BASS.value(), 0.6f, 0.6f);
    }

    private static void playSound(World world, BlockPos pos, SoundEvent sound, float volume, float pitch) {
        world.playSound(null, pos, sound, SoundCategory.PLAYERS, volume, pitch);
    }

    /**
     * True while the player's open screen is one a remote opened and they are still holding
     * a remote in either hand. Used by the mixins to bypass the vanilla reach check for
     * exactly that screen, so screens opened normally still close as usual.
     */
    public static boolean isRemoteScreenActive(PlayerEntity player) {
        if (!(player instanceof RemoteScreenUser remoteUser))
            return false;
        ScreenHandler remoteHandler = remoteUser.remote_controlled$getRemoteScreenHandler();
        if (remoteHandler == null || player.currentScreenHandler != remoteHandler)
            return false;
        return player.getMainHandStack().getItem() instanceof AbstractRemoteControl
                || player.getOffHandStack().getItem() instanceof AbstractRemoteControl;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        RemoteTarget target = RemoteBindings.getActiveTarget(stack);
        if (target != null) {
            tooltip.add(Text.translatable("tooltip.remote_controlled.controlling",
                    target.block().getName().formatted(Formatting.WHITE)).formatted(Formatting.YELLOW));
        } else {
            tooltip.add(Text.translatable("tooltip.remote_controlled.hint",
                            Text.translatable("tooltip.remote_controlled.sneak").formatted(Formatting.YELLOW),
                            Text.translatable("tooltip.remote_controlled.right_click").formatted(Formatting.YELLOW))
                    .formatted(Formatting.GRAY));
        }

        int channels = RemoteBindings.getChannelCount(stack);
        if (channels > 1) {
            tooltip.add(Text.translatable("tooltip.remote_controlled.channel",
                    RemoteBindings.getActiveChannel(stack) + 1, channels).formatted(Formatting.GRAY));
        }

        super.appendTooltip(stack, context, tooltip, type);
    }
}
