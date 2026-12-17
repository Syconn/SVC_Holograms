package mod.syconn.svc.utils.entity.extra;

//? if >=1.21.1
//import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class PlayerExtraRenderInfo extends LivingEntityExtraRenderInfo {

    @NotNull
    private List<ItemStack> armor = NonNullList.withSize(4, ItemStack.EMPTY);

    @Override
    public void updateFakeEntity(@NotNull Entity entity) {
        super.updateFakeEntity(entity);
        if (!(entity instanceof Player player)) return;
        for (var i = 0; i < armor.size(); ++i) player.getInventory().armor.set(i, armor.get(i));
    }

    @Override
    public void getInfoServerSide(@NotNull Entity entity) {
        super.getInfoServerSide(entity);
        if (!(entity instanceof Player player)) return;
        armor = player.getInventory().armor;
    }

    @Override
    //? if 1.20.1
    public void getInfoClientSide(FriendlyByteBuf buffer) {
    //? if 1.21.1
    //public void getInfoClientSide(RegistryFriendlyByteBuf buffer) {
        super.getInfoClientSide(buffer);
        int armorCount = buffer.readInt();
        for (var i = 0; i < armorCount; i++) {
            //? if 1.20.1
            var stack = buffer.readItem();
            //? if >1.20.1
            //var stack = ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer);
            armor.set(i, stack);
        }
    }

    @Override
            //? if 1.20.1
    public void encodeInfoServerSide(FriendlyByteBuf buffer) {
            //? if 1.21.1
    //public void encodeInfoServerSide(RegistryFriendlyByteBuf buffer) {
        super.encodeInfoServerSide(buffer);
        buffer.writeInt(armor.size());
        //? if 1.20.1
        for (var stack : armor) buffer.writeItem(stack);
        //? if >=1.21.1
        //for (ItemStack stack : armor) ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, stack);
    }
}
