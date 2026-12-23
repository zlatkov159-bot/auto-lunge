package dev.autolunge;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import org.lwjgl.glfw.GLFW;

public class AutoLunge implements ClientModInitializer {
    private static boolean enabled = false;
    private static int previousSlot = -1;
    private static int ticksLeft = 0;

    @Override
    public void onInitializeClient() {
        KeyMapping toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.autolunge.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_7,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("autolunge", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.displayClientMessage(Component.literal(
                            "Auto Lunge: " + (enabled ? "ON" : "OFF")
                            + (client.isSingleplayer() ? "" : " (radi samo u singleplayeru)")), true);
                }
            }
            if (previousSlot >= 0 && --ticksLeft <= 0) {
                if (client.player != null) client.player.getInventory().setSelectedSlot(previousSlot);
                previousSlot = -1;
            }
        });
    }

    /** Poziva se prije vanilla napada: prebaci na koplje, a vanilla sam odradi lunge. */
    public static void beforeAttack(Minecraft client) {
        LocalPlayer player = client.player;
        if (!enabled || previousSlot >= 0 || player == null || client.getConnection() == null
                || !client.isSingleplayer() || !player.getMainHandItem().is(Items.WIND_CHARGE)) return;

        for (int slot = 0; slot < 9; slot++) {
            if (!hasLunge(player.getInventory().getItem(slot))) continue;
            previousSlot = player.getInventory().getSelectedSlot();
            ticksLeft = 2;
            player.getInventory().setSelectedSlot(slot);
            // server mora znati za koplje prije nego stigne napad
            client.getConnection().send(new ServerboundSetCarriedItemPacket(slot));
            return;
        }
    }

    private static boolean hasLunge(ItemStack stack) {
        return stack.has(DataComponents.PIERCING_WEAPON)
                && stack.getEnchantments().keySet().stream().anyMatch(e -> e.is(Enchantments.LUNGE));
    }
}
