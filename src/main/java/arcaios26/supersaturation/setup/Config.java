package arcaios26.supersaturation.setup;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    public static final String CATEGORY_OVERFLOW = "overflow";
    public static final String CATEGORY_HUNGER = "hunger";

    public static final ModConfigSpec SERVER_SPEC;

    public static final ModConfigSpec.BooleanValue CANGAIN;
    public static final ModConfigSpec.BooleanValue HUNGEROVERFLOW;
    public static final ModConfigSpec.BooleanValue HUNGERTOSAT;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.comment("Saturation overflow settings").push(CATEGORY_OVERFLOW);
        CANGAIN = b.comment("Can gain over saturation while over saturated. Default: false")
                .define("canGainWhileOverSaturated", false);
        b.pop();

        b.comment("Hunger overflow settings").push(CATEGORY_HUNGER);
        HUNGEROVERFLOW = b.comment("Can hunger overflow. Default: false")
                .define("canHungerOverflow", false);
        HUNGERTOSAT = b.comment("Hunger overflow converts to saturation. Default: true")
                .define("hungerOverflowtoSaturation", true);
        b.pop();

        SERVER_SPEC = b.build();
    }
}
