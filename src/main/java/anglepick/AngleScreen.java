package anglepick;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/** The list of angles: click one to look at it. */
final class AngleScreen extends Screen {
    private int page;

    AngleScreen() {
        super(Component.literal("AnglePick"));
    }

    @Override
    protected void init() {
        int perPage = Math.max(1, (height - 90) / 24);
        int pages = Math.max(1, (Angles.LIST.size() + perPage - 1) / perPage);
        page = Math.clamp(page, 0, pages - 1);
        int left = width / 2 - 155;

        addRenderableWidget(new StringWidget(width / 2 - font.width(title) / 2, 10, font.width(title), 9, title, font));

        for (int i = page * perPage; i < Math.min(Angles.LIST.size(), (page + 1) * perPage); i++) {
            int index = i;
            int y = 28 + (i - page * perPage) * 24;
            Angles.Angle a = Angles.LIST.get(i);
            String label = String.format(Locale.ROOT, "%s  (%.3f / %.3f)", a.name(), a.yaw(), a.pitch());
            button(label, left, y, 210, () -> {
                onClose();
                AnglePick.lookAt(a);
            });
            button("Edit", left + 214, y, 46, () -> minecraft.gui.setScreen(new EditScreen(this, index)));
            button("Delete", left + 264, y, 46, () -> {
                Angles.LIST.remove(index);
                Angles.save();
                rebuildWidgets();
            });
        }

        int bottom = height - 52;
        if (pages > 1) {
            button("<", left, bottom, 20, () -> { page--; rebuildWidgets(); });
            button(">", left + 290, bottom, 20, () -> { page++; rebuildWidgets(); });
        }
        button("New angle", width / 2 - 100, bottom, 200, () -> minecraft.gui.setScreen(new EditScreen(this, -1)));
        button("Done", width / 2 - 100, bottom + 24, 200, this::onClose);
    }

    private void button(String text, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> action.run()).bounds(x, y, w, 20).build());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
