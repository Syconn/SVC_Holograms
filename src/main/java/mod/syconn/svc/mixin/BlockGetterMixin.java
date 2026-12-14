package mod.syconn.svc.mixin;

import mod.syconn.svc.client.ClientLightTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockGetter.class)
public interface BlockGetterMixin {

    @Inject(method = "getLightEmission(Lnet/minecraft/core/BlockPos;)I", at = @At("RETURN"), cancellable = true)
    private void injectFakeLight(BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        int fake = ClientLightTracker.getFakeEmission(pos);
        if (fake > cir.getReturnValue()) cir.setReturnValue(fake);
    }
}
