package mod.syconn.svc.client.sounds;

import mod.syconn.svc.blockentity.HoloProjectorBlockEntity;
import mod.syconn.svc.compat.midnight.SVCConfig;
import mod.syconn.svc.core.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;

import java.util.function.Supplier;

@OnlyIn(Dist.CLIENT)
public class BlockHoloProjectorSoundInstance extends AbstractTickableSoundInstance {

    private final Supplier<Boolean> activeCheck;
    private final BlockPos pos;

    public BlockHoloProjectorSoundInstance(BlockPos pos, Supplier<Boolean> activeCheck) {
        super(ModSounds.HOLOGRAM_STATIC.get(), SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        this.looping = true;
        this.delay = 0;
        this.volume = 0.7F;
        this.x = pos.getX() + 0.5;
        this.y = pos.getY() + 0.5;
        this.z = pos.getZ() + 0.5;
        this.pos = pos;
        this.activeCheck = activeCheck;
        this.relative = false;
        this.attenuation = Attenuation.LINEAR;
    }

    @Override
    public void tick() {
        if (!SVCConfig.staticHologramSoundsOn) this.volume = 0f;
        else this.volume = 0.7F;
        if (!activeCheck.get()) this.stop();

        var level = Minecraft.getInstance().level;
        if (level != null && !(level.getBlockEntity(this.pos) instanceof HoloProjectorBlockEntity)) this.stop();
    }

    public void forceStop() {
        this.stop();
    }
}
