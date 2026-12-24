package arcaios26.supersaturation.setup;

import arcaios26.supersaturation.SuperSaturation;
import arcaios26.supersaturation.data.SuperSat;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class Registration {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, SuperSaturation.MODID);

    /** Per-player overflow saturation / hunger. Saved with the player, not copied on death (same as the old capability). */
    public static final Supplier<AttachmentType<SuperSat>> SUPER_SAT = ATTACHMENTS.register("saturation",
            () -> AttachmentType.builder(SuperSat::new).serialize(SuperSat.CODEC).build());

    public static void init(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }
}
