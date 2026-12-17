package mod.syconn.svc.core;

//? if >=1.21.1 {
/*import dev.architectury.registry.registries.DeferredRegister;
import mod.syconn.svc.utils.Constants;
import mod.syconn.svc.utils.item.HologramTag;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;

import java.util.function.Supplier;

public class ModComponents {

    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS = DeferredRegister.create(Constants.MOD, Registries.DATA_COMPONENT_TYPE);

    public static final Supplier<DataComponentType<HologramTag>> HOLOGRAM_COMPONENT = DATA_COMPONENTS.register("", () -> DataComponentType.<HologramTag>builder().persistent(HologramTag.CODEC)
            .networkSynchronized(HologramTag.STREAM_CODEC).build());
}
*///? }