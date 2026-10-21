package com.upandaway.createupandaway.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.upandaway.createupandaway.EnergyData;
import com.upandaway.createupandaway.ModRegistry;
import com.upandaway.createupandaway.Networking;
import com.upandaway.createupandaway.UpAndAway;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public final class ClientKeyAndHud {
    private static final KeyMapping TOGGLE =
            new KeyMapping("key.create_up_and_away.flight",
                    KeyConflictContext.IN_GAME, KeyModifier.ALT,
                    InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F,
                    "key.categories.create_up_and_away");

    @EventBusSubscriber(modid = UpAndAway.ID, value = Dist.CLIENT)
    public static final class Register {
        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent event) {
            event.register(TOGGLE);
        }
    }

    @EventBusSubscriber(modid = UpAndAway.ID, value = Dist.CLIENT)
    public static final class TickAndHud {
        @SubscribeEvent
        public static void onTick(ClientTickEvent.Post event) {
            if (Minecraft.getInstance().player == null) return;
            while (TOGGLE.consumeClick()) {
                PacketDistributor.sendToServer(new Networking.FlightTogglePacket(true));
            }
        }

        @SubscribeEvent
        public static void render(RenderGuiEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) return;
            ItemStack chest = mc.player.getItemBySlot(EquipmentSlot.CHEST);
            if (!chest.is(ModRegistry.FLIGHT_SUIT.get())) return;

            int charge = EnergyData.get(chest);
            int max = EnergyData.FULL;
            int seconds = EnergyData.displaySeconds(charge);
            int minutes = seconds / 60;
            int sec = seconds % 60;
            GuiGraphics gg = event.getGuiGraphics();

            int x = 8, y = 8, width = 92, height = 8;
            gg.fill(x - 2, y - 2, x + width + 2, y + 24, 0xa80f1d27);
            gg.drawString(mc.font, Component.translatable("hud.create_up_and_away.power"),
                    x + 1, y, 0xe8d7a4, true);
            int by = y + 11;
            gg.fill(x, by, x + width, by + height, 0xff283943);
            int fill = (int) ((long) width * charge / max);
            gg.fill(x, by, x + fill, by + height, 0xff6ec9dc);
            gg.drawString(mc.font, String.format("%d%%  %02d:%02d", EnergyData.percent(charge), minutes, sec),
                    x + width + 6, by, 0xffeef5ff, true);
        }
    }
    private ClientKeyAndHud() {}
}
