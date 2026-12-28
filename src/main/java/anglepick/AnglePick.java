package anglepick;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;

public final class AnglePick implements ClientModInitializer {
    private boolean markers = true;

    @Override
    public void onInitializeClient() {
        Angles.load();
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("anglepick", "main"));
        KeyMapping menu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.anglepick.menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_F6, category));
        KeyMapping toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.anglepick.markers", InputConstants.Type.KEYBOARD, InputConstants.KEY_F7, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (toggle.consumeClick()) markers = !markers;
            while (menu.consumeClick()) {
                if (mc.player != null && mc.gui.screen() == null) mc.gui.setScreen(new AngleScreen());
            }
        });
        HudElementRegistry.attachElementBefore(VanillaHudElements.CROSSHAIR,
                Identifier.fromNamespaceAndPath("anglepick", "markers"), this::drawMarkers);
    }

    /** Turns the player to the angle, taking the short way round. */
    static void lookAt(Angles.Angle angle) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        float turn = ((angle.yaw() - mc.player.getYRot()) % 360 + 540) % 360 - 180;
        mc.player.setYRot(mc.player.getYRot() + turn);
        mc.player.setXRot(angle.pitch());
        mc.player.yRotO = mc.player.getYRot();
        mc.player.xRotO = angle.pitch();
    }

    private void drawMarkers(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (!markers || mc.player == null) return;
        Vec3 eye = mc.gameRenderer.mainCamera().position();
        Vector3fc forward = mc.gameRenderer.mainCamera().forwardVector();
        for (Angles.Angle a : Angles.LIST) {
            double yaw = Math.toRadians(a.yaw());
            double pitch = Math.toRadians(a.pitch());
            double x = -Math.sin(yaw) * Math.cos(pitch);
            double y = -Math.sin(pitch);
            double z = Math.cos(yaw) * Math.cos(pitch);
            if (x * forward.x() + y * forward.y() + z * forward.z() <= 0.05) continue; // behind you
            Vec3 screen = mc.gameRenderer.projectPointToScreen(eye.add(x * 100, y * 100, z * 100));
            if (Math.abs(screen.x) > 1 || Math.abs(screen.y) > 1) continue;
            int sx = (int) Math.round((screen.x + 1) / 2 * g.guiWidth());
            int sy = (int) Math.round((1 - screen.y) / 2 * g.guiHeight());
            g.fill(sx - 2, sy - 2, sx + 2, sy + 2, 0xFF00E5FF);
            g.text(mc.font, a.name(), sx - mc.font.width(a.name()) / 2, sy + 5, 0xFFFFFFFF);
        }
    }
}
