package mod.syconn.svc.utils.interfaces;

//? if 1.21.1
//import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public interface IExtraRenderInfo {

    void tickFakeEntity(@NotNull Entity entity);
    void updateFakeEntity(@NotNull Entity entity);
    void setupEntityOnCreate(@NotNull Entity entity);
    void getInfoServerSide(@NotNull Entity entity);
    //? 1.20.1 {
    void getInfoClientSide(FriendlyByteBuf buffer);
    void encodeInfoServerSide(FriendlyByteBuf buffer);
    //? } else {
    /*void getInfoClientSide(RegistryFriendlyByteBuf buffer);
    void encodeInfoServerSide(RegistryFriendlyByteBuf buffer);
    *///? }

    class DefaultRenderInfo implements IExtraRenderInfo {
        @Override
        public void tickFakeEntity(@NotNull Entity entity) {}
        @Override
        public void updateFakeEntity(@NotNull Entity entity) {}
        @Override
        public void setupEntityOnCreate(@NotNull Entity entity) {}
        @Override
        public void getInfoServerSide(@NotNull Entity entity) {}

        //? if 1.20.1 {
        @Override
        public void getInfoClientSide(FriendlyByteBuf buffer) {}
        @Override
        public void encodeInfoServerSide(FriendlyByteBuf buffer) {}
        //? } else {
        /*@Override
        public void getInfoClientSide(RegistryFriendlyByteBuf buffer) {}
        @Override
        public void encodeInfoServerSide(RegistryFriendlyByteBuf buffer) {}
        *///? }
    }

}
