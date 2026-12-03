
package pl.example.autotpa;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public class TeleportAlert {

    // ====== USTAWIENIA ======
    // true = własny głos z pliku assets/autotpa/sounds/teleported.ogg
    // false = wbudowany dźwięk Minecrafta
    public static final boolean USE_CUSTOM_SOUND = true;

    // Skok pozycji (w blokach) w jednym ticku, od którego uznajemy to za teleport
    public static final double MIN_JUMP_BLOCKS = 10.0;

    // Odstęp między alertami (ticki)
    public static final int COOLDOWN_TICKS = 40;

    private static final SoundEvent CUSTOM =
            SoundEvent.of(Identifier.of("autotpa", "teleported"));

    private static Vec3d lastPos = null;
    private static Object lastWorld = null;
    private static int cooldown = 0;

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) {
                lastPos = null;
                lastWorld = null;
                return;
            }

            if (cooldown > 0) {
                cooldown--;
            }

            Vec3d pos = client.player.getEntityPos();

            // Zmiana świata/wymiaru - nie liczymy jako teleport
            if (lastWorld != client.world) {
                lastWorld = client.world;
                lastPos = pos;
                return;
            }

            if (lastPos != null
                    && cooldown == 0
                    && client.player.isAlive()
                    && pos.distanceTo(lastPos) >= MIN_JUMP_BLOCKS) {

                alert(client);
                cooldown = COOLDOWN_TICKS;
            }

            lastPos = pos;
        });
    }

    private static void alert(MinecraftClient client) {
        SoundEvent sound = USE_CUSTOM_SOUND
                ? CUSTOM
                : SoundEvents.ENTITY_PLAYER_LEVELUP;

        client.getSoundManager().play(
                PositionedSoundInstance.ui(sound, 1.0f)
        );

        client.inGameHud.setOverlayMessage(
                Text.literal("Zostałeś tepnięty!"),
                false
        );
    }
}

