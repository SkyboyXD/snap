package anglepick;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Create a new angle (index -1) or change a saved one. Starts from where you are looking. */
final class EditScreen extends Screen {
    private final Screen parent;
    private final int index;
    private String name;
    private String yaw;
    private String pitch;
    private EditBox nameBox;
    private EditBox yawBox;
    private EditBox pitchBox;

    EditScreen(Screen parent, int index) {
        super(Component.literal(index < 0 ? "New angle" : "Edit angle"));
        this.parent = parent;
        this.index = index;
    }

    @Override
    protected void init() {
        if (name == null) {
            if (index >= 0) {
                Angles.Angle a = Angles.LIST.get(index);
                name = a.name();
                yaw = String.valueOf(a.yaw());
                pitch = String.valueOf(a.pitch());
            } else {
                name = "Angle " + (Angles.LIST.size() + 1);
                float y = minecraft.player == null ? 0 : ((minecraft.player.getYRot() % 360) + 540) % 360 - 180;
                yaw = String.valueOf(y);
                pitch = String.valueOf(minecraft.player == null ? 0 : minecraft.player.getXRot());
            }
        }
        nameBox = field("Name", 40, name, v -> name = v);
        yawBox = field("Yaw (-180 to 180)", 76, yaw, v -> yaw = v);
        pitchBox = field("Pitch (-90 up to 90 down)", 112, pitch, v -> pitch = v);
        addRenderableWidget(Button.builder(Component.literal("Save"), b -> save()).bounds(width / 2 - 100, 144, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> onClose()).bounds(width / 2 + 2, 144, 98, 20).build());
    }

    private EditBox field(String label, int y, String value, java.util.function.Consumer<String> changed) {
        Component text = Component.literal(label);
        addRenderableWidget(new StringWidget(width / 2 - 100, y - 11, font.width(text), 9, text, font));
        EditBox box = new EditBox(font, width / 2 - 100, y, 200, 20, text);
        box.setMaxLength(32);
        box.setValue(value);
        box.setResponder(changed);
        return addRenderableWidget(box);
    }

    /** Returns NaN for anything that is not a number; accepts a decimal comma. */
    private static float number(String s) {
        try {
            float f = Float.parseFloat(s.trim().replace(',', '.'));
            return Float.isFinite(f) ? f : Float.NaN;
        } catch (NumberFormatException e) {
            return Float.NaN;
        }
    }

    private void save() {
        float y = number(yaw);
        float p = number(pitch);
        // A bad value turns its box red and keeps the screen open.
        yawBox.setTextColor(Float.isNaN(y) ? 0xFFFF5555 : 0xFFFFFFFF);
        pitchBox.setTextColor(Float.isNaN(p) || Math.abs(p) > 90 ? 0xFFFF5555 : 0xFFFFFFFF);
        if (Float.isNaN(y) || Float.isNaN(p) || Math.abs(p) > 90) return;
        Angles.Angle angle = new Angles.Angle(name.isBlank() ? "Angle" : name.strip(), y, p);
        if (index < 0) Angles.LIST.add(angle);
        else Angles.LIST.set(index, angle);
        Angles.save();
        onClose();
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
