package com.upandaway.createupandaway.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.upandaway.createupandaway.EnergyData;
import com.upandaway.createupandaway.ModRegistry;
import com.upandaway.createupandaway.Networking;
import com.upandaway.createupandaway.UpAndAway;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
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
            GuiGraphics g = event.getGuiGraphics();
            int w = g.guiWidth();
            // Clear the hotbar and offhand slot on compact GUI scales.
            int x = w - 104, y = g.guiHeight() - (w >= 460 ? 32 : 88);
            boolean low = charge <= EnergyData.FULL / 5;
            int lit = low ? 0xffed7846 : 0xff46c8bb;
            int shine = low ? 0xffffc07c : 0xffadfff0;
            g.blit(ModRegistry.id("textures/gui/altimeter.png"), x, y, 0, 0, 98, 24, 98, 24);
            int steps = Math.ceilDiv(charge * 10, EnergyData.FULL);
            for (int i = 0; i < steps; i++) {
                int left = x + 25 + i * 7;
                g.fill(left, y+15, left+5, y+19, lit);
                g.fill(left, y+15, left+5, y+16, shine);
            }
            // Pressure needle sweeps 240 degrees, from lower left to lower right.
            double a = Math.toRadians(150 + 240.0 * charge / EnergyData.FULL);
            for (int i = 1; i <= 6; i++) {
                int u = x + 11 + (int)Math.round(i * Math.cos(a));
                int v = y + 11 + (int)Math.round(i * Math.sin(a));
                g.fill(u, v, u+1, v+1, shine);
            }
            int seconds = EnergyData.displaySeconds(charge);
            String time = (seconds / 60 < 10 ? "0" : "") + seconds / 60 + ":" +
                    (seconds % 60 < 10 ? "0" : "") + seconds % 60;
            g.drawString(mc.font, EnergyData.percent(charge) + "%", x+25, y+5, shine, false);
            g.drawString(mc.font, time, x+93-mc.font.width(time), y+5, 0xffffe5af, false);
        }
    }
    private ClientKeyAndHud() {}
}
