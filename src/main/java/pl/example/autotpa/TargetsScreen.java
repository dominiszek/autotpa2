package pl.example.autotpa;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.text.Text;

public class TargetsScreen extends Screen {

    public TargetsScreen() {
        super(Text.literal("AutoTPA - gracze z setem"));
    }

    @Override
    protected void init() {
        MinecraftClient mc = MinecraftClient.getInstance();
        int cx = this.width / 2;
        int y = 30;

        if (mc.world != null) {
            for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
                if (p == mc.player || !TpaSpammer.hasSet(p)) continue;
                String name = p.getName().getString();
                boolean on = TpaSpammer.targets.contains(name);
                String label = name + (on ? "  [SPAM WŁĄCZONY - kliknij by usunąć]" : "  [DODAJ]");

                this.addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                    TpaSpammer.toggle(name);
                    this.clearAndInit(); // odśwież napisy na przyciskach
                }).dimensions(cx - 130, y, 260, 20).build());

                y += 24;
                if (y > this.height - 60) break;
            }
        }

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Zatrzymaj wszystko (" + TpaSpammer.targets.size() + ")"), b -> {
            TpaSpammer.clear();
            this.clearAndInit();
        }).dimensions(cx - 100, this.height - 50, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Zamknij"), b -> this.close())
                .dimensions(cx - 100, this.height - 26, 200, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 12, 0xFFFFFF);
        if (TpaSpammer.targets.isEmpty() && this.children().size() <= 2) {
            context.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal("Nikt w pobliżu nie ma setu"), this.width / 2, 40, 0xAAAAAA);
        }
    }

    @Override
    public boolean shouldPause() {
        return false; // gra działa dalej, spam leci w tle
    }
}
