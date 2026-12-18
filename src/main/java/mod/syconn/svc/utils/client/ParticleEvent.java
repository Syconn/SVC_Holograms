package mod.syconn.svc.utils.client;

//? if 1.20.1 {
/*import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.core.registries.BuiltInRegistries;
*///? } else {
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.NbtOps;
//? }
import mod.syconn.svc.utils.generic.NBTUtil;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

public record ParticleEvent(Vec3 pos, Vec3 velocity, ParticleOptions type) {

    //? if 1.20.1
    //public CompoundTag save() {
    //? if >=1.21.1
    public CompoundTag save(HolderLookup.Provider registries) {
        var tag = new CompoundTag();
        tag.put("pos", NBTUtil.putVec3(pos));
        tag.put("velocity", NBTUtil.putVec3(velocity));
        //? if 1.20.1
        //tag.putString("type", type.writeToString());
        //? if >=1.21.1
        tag.put("type", ParticleTypes.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), type).result().orElseThrow());
        return tag;
    }

    //? if 1.20.1 {
    /*public static ParticleEvent from(CompoundTag tag) {
        try {
            return new ParticleEvent(NBTUtil.getVec3(tag.getCompound("pos")), NBTUtil.getVec3(tag.getCompound("velocity")), ParticleArgument.readParticle(new StringReader(tag.getString("type")), BuiltInRegistries.PARTICLE_TYPE.asLookup()));
        } catch (CommandSyntaxException e) {
            return null;
        }
    }
    *///? } else {
    public static ParticleEvent from(CompoundTag tag, HolderLookup.Provider registries) {
        return new ParticleEvent(NBTUtil.getVec3(tag.getCompound("pos")), NBTUtil.getVec3(tag.getCompound("velocity")),
                ParticleTypes.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get("particle")).result().orElse(null));
    }
    //? }
}
