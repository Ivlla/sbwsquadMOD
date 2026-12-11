package tech.squadmc.squadmcor.sound;

import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Locale;

/**
 * Distant gunfire for infantry weapons (TACZ): which sound set a round uses and how far it is heard.
 * Close to the shooter TACZ plays the gun's own sound (64 blocks by default); further out the
 * medium, far and very-far layers of the round's caliber take over (see DistantGunfireClient).
 * Shared by server and client, so no client classes here.
 */
public final class DistantGunfire {

    private DistantGunfire() {
    }

    /** Caliber sound set: file key, range in blocks, loudness 0..1. */
    public enum Caliber {
        C556("5_56x45", 700, 0.9F),
        C762X39("7_62x39", 800, 0.9F),
        C58X42("58x42", 700, 0.9F),
        C9MM("9mm", 600, 0.75F),
        C45ACP("45_acp", 600, 0.75F),
        C357("357_mag", 600, 0.8F),
        C50AE("50_ae", 700, 0.85F),
        C762X25("762x25", 800, 0.75F),
        C57X28("57x28", 700, 0.75F),
        C46X30("46x30", 700, 0.75F),
        C12G("12g", 600, 0.85F),
        C308("308", 700, 0.95F),
        C3006("30_06", 700, 0.95F),
        C762X54("762x54", 800, 0.95F),
        C68X51("68x51fury", 700, 0.95F),
        C4570("45_70", 600, 0.9F),
        C338("338", 600, 1.0F),
        C50BMG("50_bmg", 800, 1.0F);

        public final String key;
        public final int range;
        public final float loudness;

        Caliber(String key, int range, float loudness) {
            this.key = key;
            this.range = range;
            this.loudness = loudness;
        }

        public ResourceLocation sound(String layer) {
            return new ResourceLocation("squadmc", "tacz_distant." + layer + "." + key);
        }
    }

    /** The longest range of any caliber: no listener further than this needs the packet. */
    public static final int MAX_RANGE = 500;

    /**
     * Sound set for an ammo id: TACZ's own ammo ids ({@code tacz:556x45}, {@code tacz:50bmg}...)
     * and the usual spellings in gun packs. Rockets, grenades and other non-bullets get none;
     * an unknown bullet sounds like a rifle.
     */
    @Nullable
    public static Caliber of(@Nullable ResourceLocation ammo) {
        if (ammo == null) return Caliber.C556;
        String id = ammo.getPath().toLowerCase(Locale.ROOT).replace('.', '_').replace('-', '_');
        String flat = id.replace("_", "");
        if (has(flat, "rocket", "rpg", "grenade", "40mm", "30mm", "flare", "arrow", "bolt", "missile", "mortar")) return null;
        if (has(flat, "50bmg", "127x99", "127x108", "50cal", "145x114")) return Caliber.C50BMG;
        if (has(flat, "338", "86x70", "300win", "408")) return Caliber.C338;
        if (has(flat, "68x51")) return Caliber.C68X51;
        if (has(flat, "762x54", "54r")) return Caliber.C762X54;
        if (has(flat, "3006")) return Caliber.C3006;
        if (has(flat, "4570")) return Caliber.C4570;
        if (has(flat, "308", "762x51", "792x57", "8mm", "65creed", "65x55")) return Caliber.C308;
        if (has(flat, "762x39", "366")) return Caliber.C762X39;
        if (has(flat, "762x25", "tokarev")) return Caliber.C762X25;
        if (has(flat, "58x42")) return Caliber.C58X42;
        if (has(flat, "556", "545", "223", "300blk", "68spc", "65grendel")) return Caliber.C556;
        if (has(flat, "57x28")) return Caliber.C57X28;
        if (has(flat, "46x30")) return Caliber.C46X30;
        if (has(flat, "12g", "12gauge", "20g", "410", "shell", "buck", "slug")) return Caliber.C12G;
        if (has(flat, "50ae", "500mag", "500sw", "44mag", "454")) return Caliber.C50AE;
        if (has(flat, "357", "38spl", "10mm")) return Caliber.C357;
        if (has(flat, "45acp", "45")) return Caliber.C45ACP;
        if (has(flat, "9mm", "9x19", "9x18", "9x39", "380", "22", "40sw", "32")) return Caliber.C9MM;
        return Caliber.C556;
    }

    private static boolean has(String id, String... parts) {
        for (String part : parts) {
            if (id.contains(part)) return true;
        }
        return false;
    }
}
