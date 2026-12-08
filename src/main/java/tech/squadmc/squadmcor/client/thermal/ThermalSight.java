package tech.squadmc.squadmcor.client.thermal;

import net.minecraft.resources.ResourceLocation;
import tech.squadmc.squadmcor.squadmc;

import javax.annotation.Nullable;
import java.util.Map;

/**
 * Тепловые приборы. Есть только у техники, которая несёт такой прибор в реальности.
 * Цвет экрана — как у прибора (за основу взяты более ранние модификации техники, чтобы приборы
 * различались), чёткость, шум и строки — по поколению прибора. Настройки каждого прибора лежат в
 * assets/squadmc/shaders/post/thermal_*.json.
 */
public enum ThermalSight {
    /** M1/M1A1 TIS первого поколения: зелёный люминофор. */
    ABRAMS_TIS("abrams_tis", "TIS"),
    /** Leopard 2A4 WBG-X: серый, белое — горячее. */
    LEOPARD_WBG("leopard_wbg", "WBG-X"),
    /** Marder 1A3 WBG-X: жёлто-зелёный окуляр. */
    MARDER_WBG("marder_wbg", "WBG-X"),
    /** Puma: бирюзовый экран высокой чёткости. */
    PUMA("puma", "PERI"),
    /** M2A2 Bradley ISU: красный экран. */
    BRADLEY_ISU("bradley_isu", "ISU TIS"),
    /** LAV-25A1: янтарный экран. */
    LAV_TIS("lav_tis", "TIS"),
    /** Stryker MGS: холодный голубовато-белый экран. */
    MGS_TIS("mgs_tis", "TIS"),
    /** Боевые модули M151/CROWS: серый ЖК-экран. */
    CROWS("crows", "CROWS"),
    /** ITAS комплекса TOW: чёрное — горячее. */
    ITAS("itas", "ITAS"),
    /** Т-72: «Буран-ПА», зелёный экран. */
    BURAN("buran", "Буран-ПА"),
    /** Т-64: янтарный экран. */
    T64("t64", "ТПН"),
    /** Т-80У «Агава-2»: телевизионный экран, сепия. */
    AGAVA("agava", "Агава-2"),
    /** «Сосна-У»: белое — горячее. */
    SOSNA("sosna", "Сосна-У"),
    /** БМП-2М «Бережок», «Весна-К»: голубовато-белый. */
    VESNA("vesna", "Весна-К"),
    /** Российский ТПВ: чёрное — горячее. */
    RU_BLACK("ru_black", "ТПВ"),
    /** Ми-8АМТШ: янтарный экран. */
    MI8_GOES("mi8_goes", "ГОЭС"),
    /** AH-64A TADS: зелёный люминофор. */
    TADS("tads", "TADS FLIR"),
    /** FLIR MH-60L: белое — горячее. */
    HELI_WHITE("heli_white", "FLIR"),
    /** FLIR MH-6: зелёный. */
    HELI_GREEN("heli_green", "FLIR"),
    /** FLIR Venom: чёрное — горячее. */
    HELI_BLACK("heli_black", "FLIR"),
    /** FLIR NH90: голубовато-белый. */
    HELI_BLUE("heli_blue", "FLIR"),
    /** ПТРК Spike: тот же экран, что у Абрамса (зелёный люминофор). */
    SPIKE("abrams_tis", "TIS");

    private static final Map<String, ThermalSight> VEHICLES = Map.ofEntries(
            Map.entry("m1a2", ABRAMS_TIS),
            Map.entry("leopard_2a7v", LEOPARD_WBG),
            Map.entry("marder1a3", MARDER_WBG),
            Map.entry("puma", PUMA),
            Map.entry("bradley", BRADLEY_ISU),
            Map.entry("lav25", LAV_TIS),
            Map.entry("stryker_mgs", MGS_TIS),
            Map.entry("stryker_m2", CROWS),
            Map.entry("rg_33", CROWS),
            Map.entry("humvee_tow", ITAS),
            Map.entry("t72av", BURAN),
            Map.entry("t64", T64),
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
