package mod.syconn.svc.item;

import mod.syconn.svc.utils.item.HologramComponent;
import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import dev.architectury.utils.GameInstance;
import mod.syconn.svc.blocks.HoloProjectorBlock;
import mod.syconn.svc.client.ClientHooks;
import mod.syconn.svc.utils.interfaces.IItemExtensions;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class HoloProjectorItem extends BlockItem implements IItemExtensions {

    public HoloProjectorItem(HoloProjectorBlock block, Properties properties) {
        super(block, properties.stacksTo(1));
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        var stack = player.getItemInHand(usedHand);
        player.startUsingItem(usedHand);
        if (level.isClientSide) {
            EnvExecutor.runInEnv(Env.CLIENT, () -> () -> GameInstance.getClient().setScreen(ClientHooks.createHologramScreen(null, stack)));
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public boolean shouldCauseReequipAnimation(@NotNull ItemStack from, @NotNull ItemStack to, boolean changed) {
        return changed;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        var held = entity instanceof LivingEntity le && (le.getItemInHand(InteractionHand.OFF_HAND).equals(stack) || le.getItemInHand(InteractionHand.MAIN_HAND).equals(stack));
        if (!level.isClientSide && entity instanceof Player p)
            //? if 1.20.1
            //HologramComponent.update(stack, tag -> tag.serverHandling(p, held));
            //? if >=1.21.1
            HologramComponent.serverHandling(p, held, stack);
    }
}
