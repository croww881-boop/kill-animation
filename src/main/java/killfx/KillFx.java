package killfx;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class KillFx implements ClientModInitializer {
    public static int effect = 0, color = 0, seconds = 3;
    public static boolean onlyMine = true;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("killfx.properties");
    private final Map<Integer, Long> hits = new HashMap<>();
    private final Set<Integer> dead = new HashSet<>();
    private final List<Effects> active = new ArrayList<>();
    private static KillFx self;
    private Object lastLevel;

    @Override
    public void onInitializeClient() {
        self = this;
        load();
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.killfx.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, KeyMapping.Category.MISC));

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide()) hits.put(entity.getId(), System.currentTimeMillis());
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.consumeClick()) mc.setScreen(new MenuScreen());
            if (mc.level != lastLevel) {
                lastLevel = mc.level;
                hits.clear(); dead.clear(); active.clear();
            }
            if (mc.level == null || mc.isPaused()) return;

            for (Entity e : mc.level.entitiesForRendering()) {
                if (!(e instanceof LivingEntity l) || e == mc.player) continue;
                if (!l.isDeadOrDying()) { dead.remove(e.getId()); continue; }
                if (!dead.add(e.getId())) continue;
                Long t = hits.remove(e.getId());
                if (!onlyMine || (t != null && System.currentTimeMillis() - t < 5000))
                    active.add(new Effects(effect, e.position()));
            }
            active.removeIf(fx -> fx.tick(mc.level));
        });
    }

    public static void preview(Minecraft mc) {
        if (mc.player == null) return;
        Vec3 look = mc.player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z).normalize().scale(5);
        self.active.add(new Effects(effect, mc.player.position().add(flat)));
    }

    static void load() {
        try (InputStream in = Files.newInputStream(FILE)) {
            Properties p = new Properties();
            p.load(in);
            effect = Math.floorMod(Integer.parseInt(p.getProperty("effect", "0")), 3);
            color = Math.floorMod(Integer.parseInt(p.getProperty("color", "0")), 5);
            seconds = Math.clamp(Integer.parseInt(p.getProperty("seconds", "3")), 2, 6);
            onlyMine = Boolean.parseBoolean(p.getProperty("onlyMine", "true"));
        } catch (IOException | NumberFormatException ignored) { }
    }

    static void save() {
        Properties p = new Properties();
        p.setProperty("effect", "" + effect);
        p.setProperty("color", "" + color);
        p.setProperty("seconds", "" + seconds);
        p.setProperty("onlyMine", "" + onlyMine);
        try (OutputStream out = Files.newOutputStream(FILE)) { p.store(out, "Kill FX"); }
        catch (IOException ignored) { }
    }
}
