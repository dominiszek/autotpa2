package pl.example.autotpa;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class TpaSpammer {

    // ====== USTAWIENIA ======
    // Co ile ticków wysyłać kolejne /tpa (20 ticków = 1 s). Za małe = kick za spam na czacie!
    public static final int INTERVAL_TICKS = 40;
    // Ile elementów netherite musi mieć gracz, żeby uznać go za "anarchiczny set"
    public static final int MIN_NETHERITE_PIECES = 4;
    // Czy wymagać, żeby elementy były zaklęte
    public static final boolean REQUIRE_ENCHANTED = false;

    public static final Set<String> targets = new LinkedHashSet<>();
    private static int counter = 0;
    private static int index = 0;
    private static KeyBinding openMenu;

    public static void init() {
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("autotpa", "main"));
        openMenu = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.autotpa.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_7, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Klawisz 7 -> otwórz listę (tylko gdy nie ma otwartego ekranu)
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new TargetsScreen());
            }
            tick(client);
        });
    }

    private static void tick(MinecraftClient client) {
        if (client.player == null || targets.isEmpty()) return;
        if (++counter < INTERVAL_TICKS) return;
        counter = 0;

        List<String> list = new ArrayList<>(targets);
        index = index % list.size();
        // Jedno /tpa na raz, po kolei do każdego celu - działa bez otwartego czatu
        client.player.networkHandler.sendChatCommand("tpa " + list.get(index));
        index++;
    }

    public static boolean hasSet(PlayerEntity p) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        int count = 0;
        for (EquipmentSlot slot : slots) {
            ItemStack s = p.getEquippedStack(slot);
            boolean netherite = s.isOf(Items.NETHERITE_HELMET) || s.isOf(Items.NETHERITE_CHESTPLATE)
                    || s.isOf(Items.NETHERITE_LEGGINGS) || s.isOf(Items.NETHERITE_BOOTS);
            if (netherite && (!REQUIRE_ENCHANTED || s.hasEnchantments())) count++;
        }
        return count >= MIN_NETHERITE_PIECES;
    }

    public static void toggle(String nick) {
        if (!targets.remove(nick)) targets.add(nick);
    }

    public static void clear() {
        targets.clear();
        index = 0;
    }
}
