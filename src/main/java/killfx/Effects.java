package killfx;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

public class Effects {
    // 0 = warna asli tiap efek
    private static final int[] COLORS = {0, 0xFF3355, 0x33DDFF, 0x55FF77, 0xFFCC33};
    private static final int[] DEFAULTS = {0xFF55BB, 0x8877FF, 0xDDE6FF};

    private final int type;
    private final Vec3 o;
    private final Random r = new Random();
    private int age;
    private ClientLevel level;

    public Effects(int type, Vec3 pos) { this.type = type; this.o = pos; }

    public boolean tick(ClientLevel level) {
        this.level = level;
        int max = KillFx.seconds * 20;
        int main = KillFx.color == 0 ? DEFAULTS[type] : COLORS[KillFx.color];
        if (age == 0) level.playLocalSound(o.x, o.y, o.z, SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS, 2f, type == 1 ? 0.6f : 1.2f, false);
        double grow = Math.min(1, age / 15.0);
        if (age % 2 == 0) {
            if (type == 0) sakura(main, grow);
            else if (type == 1) pierce(main);
            else spectre(main, grow);
        }
        return ++age >= max;
    }

    private void sakura(int c, double grow) {
        ring(c, 1.8, 0.05, 40);
        double top = 2.6 * grow;
        line(0x6B3A2A, 0, 0, 0, 0, top, 0);
        for (int b = 0; b < 5; b++) {
            double a = b * Math.PI * 2 / 5;
            line(0x6B3A2A, 0, top * 0.6, 0, Math.cos(a) * grow, top, Math.sin(a) * grow);
        }
        for (int i = 0; i < 45 * grow; i++)
            dust(r.nextBoolean() ? c : 0xFFB7DD, r.nextGaussian() * 0.7, top + 0.3 + r.nextGaussian() * 0.3,
                    r.nextGaussian() * 0.7, 1.3f);
        for (int i = 0; i < 4; i++)
            add(ParticleTypes.CHERRY_LEAVES, r.nextGaussian(), top + 0.5, r.nextGaussian(), 0);
    }

    private void pierce(int c) {
        ring(0xFFFFFF, 1.3, 0.05, 32);
        if (age < 30) {
            // tombak menukik dari atas
            double t = Math.min(1, age / 8.0), d = 4 * (1 - t);
            line(0x8B5A2B, -d - 0.8, d + 0.6, 0, -d - 2.4, d + 2.2, 0);
            line(0xFFD966, -d, d, 0, -d - 0.8, d + 0.6, 0);
        }
        if (age < 16) ring(0xFFFFFF, age * 0.2, 0.2, 40);
        if (age > 8)
            for (int i = 0; i < 20; i++)
                dust(c, r.nextGaussian() * 0.3, r.nextDouble() * 2 + (age - 8) * 0.02, r.nextGaussian() * 0.3, 1.5f);
    }

    private void spectre(int c, double grow) {
        double rad = 2 * grow, spin = age * 0.05;
        ring(c, rad, 0.05, 48);
        ring(c, rad * 0.75, 0.05, 36);
        for (int i = 0; i < 6; i++) {
            double a = spin + i * Math.PI / 3, b = a + Math.PI * 2 / 3;
            line(0xFFFFFF, Math.cos(a) * rad, 0.1, Math.sin(a) * rad, Math.cos(b) * rad, 0.1, Math.sin(b) * rad);
        }
        for (int i = 0; i < 40; i++) {
            double h = i * 0.08, a = age * 0.25 + i * 0.35;
            dust(c, Math.cos(a) * 1.1, h, Math.sin(a) * 1.1, 0.9f);
        }
        if (age < 20) line(0xFFFFFF, 0, 0, 0, 0, 7, 0);
        for (int i = 0; i < 3; i++) add(ParticleTypes.END_ROD, r.nextGaussian() * 0.3, 0.8, r.nextGaussian() * 0.3, 0.08);
    }

    private void ring(int c, double rad, double y, int n) {
        for (int i = 0; i < n; i++) {
            double a = i * Math.PI * 2 / n;
            dust(c, Math.cos(a) * rad, y, Math.sin(a) * rad, 0.8f);
        }
    }

    private void line(int c, double x1, double y1, double z1, double x2, double y2, double z2) {
        Vec3 a = new Vec3(x1, y1, z1), d = new Vec3(x2, y2, z2).subtract(a);
        int n = Math.max(1, (int) (d.length() / 0.18));
        for (int i = 0; i <= n; i++) {
            Vec3 p = a.add(d.scale((double) i / n));
            dust(c, p.x, p.y, p.z, 0.8f);
        }
    }

    private void dust(int c, double x, double y, double z, float size) {
        add(new DustParticleOptions(c, size), x, y, z, 0);
    }

    private void add(ParticleOptions p, double x, double y, double z, double vy) {
        level.addParticle(p, o.x + x, o.y + y, o.z + z, 0, vy, 0);
    }
}
