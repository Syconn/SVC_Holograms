package mod.syconn.svc.client;

import dev.architectury.event.events.client.ClientLifecycleEvent;
import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import dev.architectury.registry.client.rendering.BlockEntityRendererRegistry;
import eu.midnightdust.lib.config.MidnightConfig;
import mod.syconn.svc.client.render.blockentity.HoloProjectorBlockEntityRenderer;
import mod.syconn.svc.client.render.item.HoloProjectorItemRenderer;
import mod.syconn.svc.client.sounds.ItemHoloProjectorSoundInstance;
import mod.syconn.svc.core.ModBlockEntities;
import mod.syconn.svc.core.ModCommands;
import mod.syconn.svc.core.ModSounds;
import mod.syconn.svc.item.HoloProjectorItem;
import mod.syconn.svc.mixin.client.MinecraftAccessor;
import mod.syconn.svc.utils.Constants;
import mod.syconn.svc.utils.generic.ResourceUtil;
import mod.syconn.svc.utils.interfaces.IModifiedItemRenderer;
import mod.syconn.svc.utils.interfaces.IModifiedPoseRenderer;
import mod.syconn.svc.utils.item.HologramComponent;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

import java.util.*;

public class SVCClient {

    private static final Map<UUID, ItemHoloProjectorSoundInstance> SOUNDS = new HashMap<>();
    private static final KeyMapping SETTINGS = new KeyMapping("key." + Constants.MOD + ".settings", GLFW.GLFW_KEY_Y,"key.categories." + Constants.MOD);

    public static void init() {
        KeyMappingRegistry.register(SETTINGS);
        ModCommands.clientRegister();

        IModifiedItemRenderer.register(HoloProjectorItem.class, new HoloProjectorItemRenderer());
        IModifiedPoseRenderer.register(HoloProjectorItem.class, new HoloProjectorItemRenderer());

        ClientLifecycleEvent.CLIENT_SETUP.register(SVCClient::setupEvent);
        ClientPlayerEvent.CLIENT_PLAYER_JOIN.register(SVCClient::onClientJoin);
        ClientPlayerEvent.CLIENT_PLAYER_QUIT.register(player -> ClientLightTracker.clear());
        ClientTickEvent.CLIENT_PRE.register(SVCClient::playerTickEvent);
        ClientLifecycleEvent.CLIENT_LEVEL_LOAD.register(level -> ClientLightTracker.clearNoRelight());
    }

    private static void setupEvent(Minecraft minecraft) {
        BlockEntityRendererRegistry.register(ModBlockEntities.HOLO_PROJECTOR.get(), HoloProjectorBlockEntityRenderer::new);
    }

    public static void onClientJoin(LocalPlayer player) {
        Constants.TRACKER.clientPlayerJoined(player);
        ResourceUtil.clearServerTextures();
    }

    private static void playerTickEvent(Minecraft minecraft) {
        if (SETTINGS.consumeClick()) minecraft.setScreen(MidnightConfig.getScreen(minecraft.screen, Constants.MOD));

        ClientRenderSystem.get().tick();

        var level = minecraft.level;
        if (level == null) {
            SOUNDS.values().forEach(ItemHoloProjectorSoundInstance::forceStop);
            SOUNDS.clear();
            return;
        }

        var activePlayers = new HashSet<UUID>();
        for (var player : level.players()) {
            if (!activeSound(player)) continue;
            activePlayers.add(player.getUUID());
            SOUNDS.computeIfAbsent(player.getUUID(), uuid -> {
                var sound = new ItemHoloProjectorSoundInstance(player);
                level.playLocalSound(sound.getPos(), ModSounds.HOLOGRAM_ACTIVATE.get(), SoundSource.BLOCKS, 0.3f, 1.0F, false);
                minecraft.getSoundManager().play(sound);
                return sound;
            });
        }

        Iterator<Map.Entry<UUID, ItemHoloProjectorSoundInstance>> it = SOUNDS.entrySet().iterator();
        while (it.hasNext()) {

            var entry = it.next();
            if (!activePlayers.contains(entry.getKey())) {
                level.playLocalSound(entry.getValue().getPos(), ModSounds.HOLOGRAM_DEACTIVATE.get(), SoundSource.BLOCKS, 0.3f, 1.0F, false);
                entry.getValue().forceStop();
                it.remove();
            }
        }
    }

    private static boolean activeSound(Player player) {
        for (var type : InteractionHand.values()) {
            if (player.getItemInHand(type).getItem() instanceof HoloProjectorItem) {
                var tag = HologramComponent.getOrCreate(player.getItemInHand(type));
                if ((!tag.getSoloRender().isEmpty() || tag.getRenderTarget() != null)) return true;
            }
        }
        return false;
    }

    public static float getTickDelta() {
        //? if 1.20.1 {
        /*var mc = Minecraft.getInstance();
        if (mc.isPaused()) return ((MinecraftAccessor) mc).getPausedTickDelta();
        return mc.getFrameTime();
        *///? } else {
        return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
        //? }
    }
}
