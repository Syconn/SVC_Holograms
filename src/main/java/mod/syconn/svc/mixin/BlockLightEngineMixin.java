package mod.syconn.svc.mixin;

import mod.syconn.svc.client.ClientLightTracker;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.BlockLightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockLightEngine.class)
public class BlockLightEngineMixin {

    @Inject(method = "getEmission", at = @At("RETURN"), cancellable = true)
    private void svc$fakeEmission(long l, BlockState blockState, CallbackInfoReturnable<Integer> cir) {
        int fake = ClientLightTracker.getFakeEmission(l);
        if (fake > cir.getReturnValueI()) cir.setReturnValue(fake);
    }
}
