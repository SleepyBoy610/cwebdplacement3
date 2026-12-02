package com.yourname.cwebplacement;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

/** Cobweb-through-entity placement and sneak water placement, via Fabric API events. */
public final class Interactions {
    private static boolean cwebHandling = false;
    private static boolean waterHandling = false;

    // The original build allowed more blocks than cobweb; add more here if wanted.
    private static final Set<Block> CWEB_ALLOWED_BLOCKS = Set.of(Blocks.COBWEB);

    private Interactions() {}

    public static void register() {
        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> onUseEntity(player, hand, entity));
        UseItemCallback.EVENT.register((player, level, hand) -> onUseItem(player, hand));
    }

    private static InteractionResult onUseEntity(Player player, InteractionHand hand, Entity entity) {
        if (cwebHandling || !ModConfig.get().cobwebPlacementEnabled) return InteractionResult.PASS;
        if (!(player instanceof LocalPlayer lp)) return InteractionResult.PASS;

        ItemStack held = player.getItemInHand(hand);
        if (!(held.getItem() instanceof BlockItem blockItem)) return InteractionResult.PASS;
        if (!CWEB_ALLOWED_BLOCKS.contains(blockItem.getBlock())) return InteractionResult.PASS;

        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.gameMode == null) return InteractionResult.PASS;

        cwebHandling = true;
        try {
            Vec3 eye = lp.getEyePosition();
            Vec3 look = lp.getViewVector(1.0F).normalize();
            double reach = lp.blockInteractionRange();
            Vec3 end = eye.add(look.scale(reach));

            Vec3 exit = exitPoint(entity.getBoundingBox().inflate(0.01), eye, look, reach);
            if (exit == null) return InteractionResult.PASS;
            Vec3 rayStart = exit.add(look.scale(0.01));

            BlockHitResult blockHit = level.clip(new ClipContext(
                    rayStart, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, lp));
            if (blockHit.getType() != HitResult.Type.BLOCK) return InteractionResult.PASS;
            if (level.getBlockState(blockHit.getBlockPos()).isAir()) return InteractionResult.PASS;

            InteractionResult result = mc.gameMode.useItemOn(lp, hand, blockHit);
            return result.consumesAction() ? InteractionResult.SUCCESS : InteractionResult.PASS;
        } catch (Throwable t) {
            CwebPlacement.LOGGER.error("[CwebPlacement] Placement failed", t);
            return InteractionResult.PASS;
        } finally {
            cwebHandling = false;
        }
    }

    private static InteractionResult onUseItem(Player player, InteractionHand hand) {
        if (waterHandling || !ModConfig.get().waterPlacementEnabled) return InteractionResult.PASS;
        if (!(player instanceof LocalPlayer lp)) return InteractionResult.PASS;
        if (hand != InteractionHand.MAIN_HAND || !player.isShiftKeyDown()) return InteractionResult.PASS;
        if (player.getItemInHand(hand).is(Items.WATER_BUCKET)) return InteractionResult.PASS;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.gameMode == null) return InteractionResult.PASS;

        int waterSlot = -1;
        for (int i = 0; i < 9; i++) {
            if (lp.getInventory().getItem(i).is(Items.WATER_BUCKET)) {
                waterSlot = i;
                break;
            }
        }
        if (waterSlot < 0) return InteractionResult.PASS;

        waterHandling = true;
        int previousSlot = lp.getInventory().getSelectedSlot();
        try {
            lp.getInventory().setSelectedSlot(waterSlot);
            lp.connection.send(new ServerboundSetCarriedItemPacket(waterSlot));

            InteractionResult result = mc.gameMode.useItem(player, hand);

            lp.getInventory().setSelectedSlot(previousSlot);
            lp.connection.send(new ServerboundSetCarriedItemPacket(previousSlot));
            return result;
        } catch (Throwable t) {
            CwebPlacement.LOGGER.error("[CwebPlacement] Water placement failed", t);
            lp.getInventory().setSelectedSlot(previousSlot);
            return InteractionResult.PASS;
        } finally {
            waterHandling = false;
        }
    }

    /** Slab method: point where the ray leaves the box, or null if it doesn't pass through. */
    private static Vec3 exitPoint(AABB box, Vec3 origin, Vec3 dir, double maxT) {
        double[] o = {origin.x, origin.y, origin.z};
        double[] d = {dir.x, dir.y, dir.z};
        double[] mins = {box.minX, box.minY, box.minZ};
        double[] maxs = {box.maxX, box.maxY, box.maxZ};
        double tEnter = 0.0;
        double tExit = maxT;
        for (int i = 0; i < 3; i++) {
            if (Math.abs(d[i]) < 1.0E-9) {
                if (o[i] < mins[i] || o[i] > maxs[i]) return null;
            } else {
                double t1 = (mins[i] - o[i]) / d[i];
                double t2 = (maxs[i] - o[i]) / d[i];
                if (t1 > t2) { double tmp = t1; t1 = t2; t2 = tmp; }
                tEnter = Math.max(tEnter, t1);
                tExit = Math.min(tExit, t2);
                if (tEnter > tExit) return null;
            }
        }
        if (tExit <= 0) return null;
        return origin.add(dir.scale(tExit));
    }
}
