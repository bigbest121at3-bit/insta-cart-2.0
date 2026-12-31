package dev.instacart;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Draw bow, release, then place rail and TNT cart in the same tick. */
public final class CartMacro {
    private static boolean running;
    private static int ticks;
    private static int oldSlot;
    private static int bowSlot;
    private static BlockPos ground;

    public static void start(Minecraft client) {
        LocalPlayer player = client.player;
        if (running || player == null || client.gameMode == null || player.isUsingItem()) return;

        if (!(client.hitResult instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK
                || hit.getDirection() != Direction.UP) {
            fail(player, "Aim at the top of a block");
            return;
        }

        bowSlot = find(player, Items.BOW);
        if (bowSlot < 0 || findRail(player) < 0 || find(player, Items.TNT_MINECART) < 0) {
            fail(player, "Need bow, rail and TNT minecart in hotbar");
            return;
        }
        if (player.getProjectile(player.getInventory().getItem(bowSlot)).isEmpty()) {
            fail(player, "No arrows");
            return;
        }

        ground = hit.getBlockPos().immutable();
        oldSlot = player.getInventory().getSelectedSlot();
        player.getInventory().setSelectedSlot(bowSlot);
        client.options.keyUse.setDown(true); // stops vanilla from cancelling the draw
        client.gameMode.useItem(player, InteractionHand.MAIN_HAND);
        ticks = 0;
        running = true;
    }

    public static void tick(Minecraft client) {
        if (!running) return;
        LocalPlayer player = client.player;

        // Abort if you die, open a menu, swap slots or turn the mod off
        if (player == null || client.gameMode == null || client.screen != null || !player.isAlive()
                || !Config.enabled || player.getInventory().getSelectedSlot() != bowSlot) {
            stop(client);
            return;
        }
        if (++ticks < Config.chargeTicks) return;

        client.options.keyUse.setDown(false);
        client.gameMode.releaseUsingItem(player); // shoot

        int rail = findRail(player);
        int cart = find(player, Items.TNT_MINECART);
        BlockPos railPos = ground.above();
        if (rail >= 0 && cart >= 0) {
            if (!(player.level().getBlockState(railPos).getBlock() instanceof BaseRailBlock)) {
                use(client, player, rail, ground);
            }
            if (player.level().getBlockState(railPos).getBlock() instanceof BaseRailBlock) {
                use(client, player, cart, railPos);
            }
        }
        stop(client);
    }

    private static void use(Minecraft client, LocalPlayer player, int slot, BlockPos pos) {
        player.getInventory().setSelectedSlot(slot);
        Vec3 point = new Vec3(pos.getX() + 0.5, pos.getY() + (pos.equals(ground) ? 1.0 : 0.1), pos.getZ() + 0.5);
        BlockHitResult target = new BlockHitResult(point, Direction.UP, pos, false);
        if (client.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, target).consumesAction()) {
            player.swing(InteractionHand.MAIN_HAND);
        }
    }

    private static void stop(Minecraft client) {
        running = false;
        client.options.keyUse.setDown(false);
        if (client.player != null) {
            // If the draw was interrupted, switching slots cancels it without firing
            client.player.getInventory().setSelectedSlot(oldSlot);
        }
    }

    private static int find(LocalPlayer player, Item item) {
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().getItem(i).is(item)) return i;
        }
        return -1;
    }

    private static int findRail(LocalPlayer player) {
        for (Item item : new Item[]{Items.RAIL, Items.POWERED_RAIL, Items.DETECTOR_RAIL, Items.ACTIVATOR_RAIL}) {
            int slot = find(player, item);
            if (slot >= 0) return slot;
        }
        return -1;
    }

    private static void fail(LocalPlayer player, String message) {
        player.sendOverlayMessage(Component.literal("InstaCart: " + message));
    }
}
