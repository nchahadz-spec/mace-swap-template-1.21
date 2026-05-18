package name.modid;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class MaceSwapMod implements ClientModInitializer {

    private int swapCooldown = 0;
    private int originalSlot = -1;
    private static final int SWAP_DELAY = 2;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(MinecraftClient client) {
        if (client.player == null || client.world == null) return;

        PlayerEntity player = client.player;

        if (swapCooldown > 0) {
            swapCooldown--;
            if (swapCooldown == 0 && originalSlot != -1) {
                player.getInventory().selectedSlot = originalSlot;
                originalSlot = -1;
            }
            return;
        }

        ItemStack held = player.getMainHandStack();
        if (isSwordOrAxe(held) && player.getAttackCooldownProgress(0.0f) >= 0.95f) {
            int maceSlot = findMaceSlot(player);
            if (maceSlot != -1 && maceSlot != player.getInventory().selectedSlot) {
                originalSlot = player.getInventory().selectedSlot;
                player.getInventory().selectedSlot = maceSlot;
                swapCooldown = SWAP_DELAY;

                if (client.targetEntity != null) {
                    client.interactionManager.attackEntity(player, client.targetEntity);
                }
            }
        }
    }

    private boolean isSwordOrAxe(ItemStack stack) {
        return stack.isOf(Items.NETHERITE_SWORD) || stack.isOf(Items.DIAMOND_SWORD) ||
                stack.isOf(Items.NETHERITE_AXE) || stack.isOf(Items.DIAMOND_AXE);
    }

    private int findMaceSlot(PlayerEntity player) {
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().getStack(i).isOf(Items.MACE)) {
                return i;
            }
        }
        return -1;
    }
}