package tech.squadmc.squadmcor.client.thermal;

import net.minecraft.resources.ResourceLocation;
import tech.squadmc.squadmcor.squadmc;

import javax.annotation.Nullable;
import java.util.Map;

/**
 * РўРµРїР»РѕРІС‹Рµ РїСЂРёР±РѕСЂС‹. Р•СЃС‚СЊ С‚РѕР»СЊРєРѕ Сѓ С‚РµС…РЅРёРєРё, РєРѕС‚РѕСЂР°СЏ РЅРµСЃС‘С‚ С‚Р°РєРѕР№ РїСЂРёР±РѕСЂ РІ СЂРµР°Р»СЊРЅРѕСЃС‚Рё.
 * Р¦РІРµС‚ СЌРєСЂР°РЅР° вЂ” РєР°Рє Сѓ РїСЂРёР±РѕСЂР° (Р·Р° РѕСЃРЅРѕРІСѓ РІР·СЏС‚С‹ Р±РѕР»РµРµ СЂР°РЅРЅРёРµ РјРѕРґРёС„РёРєР°С†РёРё С‚РµС…РЅРёРєРё, С‡С‚РѕР±С‹ РїСЂРёР±РѕСЂС‹
 * СЂР°Р·Р»РёС‡Р°Р»РёСЃСЊ), С‡С‘С‚РєРѕСЃС‚СЊ, С€СѓРј Рё СЃС‚СЂРѕРєРё вЂ” РїРѕ РїРѕРєРѕР»РµРЅРёСЋ РїСЂРёР±РѕСЂР°. РќР°СЃС‚СЂРѕР№РєРё РєР°Р¶РґРѕРіРѕ РїСЂРёР±РѕСЂР° Р»РµР¶Р°С‚ РІ
 * assets/squadmc/shaders/post/thermal_*.json.
 */
public enum ThermalSight {
    /** M1/M1A1 TIS РїРµСЂРІРѕРіРѕ РїРѕРєРѕР»РµРЅРёСЏ: Р·РµР»С‘РЅС‹Р№ Р»СЋРјРёРЅРѕС„РѕСЂ. */
    ABRAMS_TIS("abrams_tis", "TIS"),
    /** Leopard 2A4 WBG-X: СЃРµСЂС‹Р№, Р±РµР»РѕРµ вЂ” РіРѕСЂСЏС‡РµРµ. */
    LEOPARD_WBG("leopard_wbg", "WBG-X"),
    /** Marder 1A3 WBG-X: Р¶С‘Р»С‚Рѕ-Р·РµР»С‘РЅС‹Р№ РѕРєСѓР»СЏСЂ. */
    MARDER_WBG("marder_wbg", "WBG-X"),
    /** Puma: Р±РёСЂСЋР·РѕРІС‹Р№ СЌРєСЂР°РЅ РІС‹СЃРѕРєРѕР№ С‡С‘С‚РєРѕСЃС‚Рё. */
    PUMA("puma", "PERI"),
    /** M2A2 Bradley ISU: РєСЂР°СЃРЅС‹Р№ СЌРєСЂР°РЅ. */
    BRADLEY_ISU("bradley_isu", "ISU TIS"),
    /** LAV-25A1: СЏРЅС‚Р°СЂРЅС‹Р№ СЌРєСЂР°РЅ. */
    LAV_TIS("lav_tis", "TIS"),
    /** Stryker MGS: С…РѕР»РѕРґРЅС‹Р№ РіРѕР»СѓР±РѕРІР°С‚Рѕ-Р±РµР»С‹Р№ СЌРєСЂР°РЅ. */
    MGS_TIS("mgs_tis", "TIS"),
    /** Р‘РѕРµРІС‹Рµ РјРѕРґСѓР»Рё M151/CROWS: СЃРµСЂС‹Р№ Р–Рљ-СЌРєСЂР°РЅ. */
    CROWS("crows", "CROWS"),
    /** ITAS РєРѕРјРїР»РµРєСЃР° TOW: С‡С‘СЂРЅРѕРµ вЂ” РіРѕСЂСЏС‡РµРµ. */
    ITAS("itas", "ITAS"),
    /** Рў-72: В«Р‘СѓСЂР°РЅ-РџРђВ», Р·РµР»С‘РЅС‹Р№ СЌРєСЂР°РЅ. */
    BURAN("buran", "Р‘СѓСЂР°РЅ-РџРђ"),
    /** Рў-64: СЏРЅС‚Р°СЂРЅС‹Р№ СЌРєСЂР°РЅ. */
    T64("t64", "РўРџРќ"),
    /** Рў-80РЈ В«РђРіР°РІР°-2В»: С‚РµР»РµРІРёР·РёРѕРЅРЅС‹Р№ СЌРєСЂР°РЅ, СЃРµРїРёСЏ. */
    AGAVA("agava", "РђРіР°РІР°-2"),
    /** В«РЎРѕСЃРЅР°-РЈВ»: Р±РµР»РѕРµ вЂ” РіРѕСЂСЏС‡РµРµ. */
    SOSNA("sosna", "РЎРѕСЃРЅР°-РЈ"),
    /** Р‘РњРџ-2Рњ В«Р‘РµСЂРµР¶РѕРєВ», В«Р’РµСЃРЅР°-РљВ»: РіРѕР»СѓР±РѕРІР°С‚Рѕ-Р±РµР»С‹Р№. */
    VESNA("vesna", "Р’РµСЃРЅР°-Рљ"),
    /** Р РѕСЃСЃРёР№СЃРєРёР№ РўРџР’: С‡С‘СЂРЅРѕРµ вЂ” РіРѕСЂСЏС‡РµРµ. */
    RU_BLACK("ru_black", "РўРџР’"),
    /** РњРё-8РђРњРўРЁ: СЏРЅС‚Р°СЂРЅС‹Р№ СЌРєСЂР°РЅ. */
    MI8_GOES("mi8_goes", "Р“РћР­РЎ"),
    /** AH-64A TADS: Р·РµР»С‘РЅС‹Р№ Р»СЋРјРёРЅРѕС„РѕСЂ. */
    TADS("tads", "TADS FLIR"),
    /** FLIR MH-60L: Р±РµР»РѕРµ вЂ” РіРѕСЂСЏС‡РµРµ. */
    HELI_WHITE("heli_white", "FLIR"),
    /** FLIR MH-6: Р·РµР»С‘РЅС‹Р№. */
    HELI_GREEN("heli_green", "FLIR"),
    /** FLIR Venom: С‡С‘СЂРЅРѕРµ вЂ” РіРѕСЂСЏС‡РµРµ. */
    HELI_BLACK("heli_black", "FLIR"),
    /** FLIR NH90: РіРѕР»СѓР±РѕРІР°С‚Рѕ-Р±РµР»С‹Р№. */
    HELI_BLUE("heli_blue", "FLIR"),
    /** РџРўР Рљ Spike: С‚РѕС‚ Р¶Рµ СЌРєСЂР°РЅ, С‡С‚Рѕ Сѓ РђР±СЂР°РјСЃР° (Р·РµР»С‘РЅС‹Р№ Р»СЋРјРёРЅРѕС„РѕСЂ). */
    SPIKE("abrams_tis", "TIS");

    private static final Map<String, ThermalSight> VEHICLES = Map.ofEntries(
            Map.entry("m1a2", ABRAMS_TIS),
            Map.entry("leopard_2a7v", LEOPARD_WBG),
            Map.entry("marder1a3", MARDER_WBG),
            Map.entry("fenek", MARDER_WBG),
            Map.entry("puma", PUMA),
            Map.entry("dingo_m2", PUMA),
            Map.entry("dingo_mg3", PUMA),
            Map.entry("bradley", BRADLEY_ISU),
            Map.entry("lav25", LAV_TIS),
            Map.entry("stryker_mgs", MGS_TIS),
            Map.entry("stryker_m2", CROWS),
            Map.entry("rg_33", CROWS),
            Map.entry("humvee_tow", ITAS),
            Map.entry("t72av", BURAN),
            Map.entry("t80", AGAVA),
            Map.entry("sprut", SOSNA),
            Map.entry("bmp2m", VESNA),
            Map.entry("bmd4", RU_BLACK),
            Map.entry("gaz_tigr_rws", RU_BLACK),
            Map.entry("mi8_amtsh", MI8_GOES),
            Map.entry("ah_64", TADS),
            Map.entry("mh60l", HELI_WHITE),
            Map.entry("littlebird_heavy", HELI_GREEN),
            Map.entry("venom", HELI_BLACK),
            Map.entry("venom_door_guns", HELI_BLACK),
            Map.entry("venom_gunship", HELI_BLACK),
            Map.entry("nh_90", HELI_BLUE));

    /**
     * Дополнительные места (индексы с нуля), с которых тоже работает тепловизор, помимо места
     * наводчика (TurretControllerIndex). Индекс 2 = 3-е место.
     */
    private static final Map<String, int[]> EXTRA_SEATS = Map.of(
            "m1a2", new int[]{2},
            "leopard_2a7v", new int[]{2},
            "t72av", new int[]{2},
            "t80", new int[]{2},
            "fenek", new int[]{2});

    public static boolean hasExtraSeat(String vehicleId, int seat) {
        int[] seats = EXTRA_SEATS.get(vehicleId);
        if (seats == null) return false;
        for (int s : seats) if (s == seat) return true;
        return false;
    }

    private final ResourceLocation effect;
    private final String label;

    ThermalSight(String file, String label) {
        this.effect = new ResourceLocation(squadmc.MODID, "shaders/post/thermal_" + file + ".json");
        this.label = label;
    }

    @Nullable
    public static ThermalSight of(String vehicleId) {
        return VEHICLES.get(vehicleId);
    }

    public ResourceLocation effect() {
        return effect;
    }

    public String label() {
        return label;
    }
}

