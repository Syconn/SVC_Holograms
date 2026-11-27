package mod.syconn.svc.mixin.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
@OnlyIn(Dist.CLIENT)
public interface MinecraftAccessor {

    @Accessor("pausePartialTick")
    float getPausedTickDelta();
}
