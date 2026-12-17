package mod.syconn.svc.utils.client;

//? if >=1.21.1
//import net.minecraft.client.resources.PlayerSkin;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.NativeImage;
import mod.syconn.svc.client.ClientLightTracker;
import mod.syconn.svc.client.ClientRenderSystem;
import mod.syconn.svc.client.render.entity.HologramRenderer;
import mod.syconn.svc.compat.midnight.SVCConfig;
import mod.syconn.svc.utils.Constants;
import mod.syconn.svc.utils.generic.AnimationUtil;
import mod.syconn.svc.utils.generic.ResourceUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;
import java.util.UUID;

@Environment(EnvType.CLIENT)
public class HologramData {

    public static final byte TRANSITION_TICKS = 16;
    private final int textureHeight = 64;
    private final BlockPos worldPosition;
    private final boolean itemMode;
    private long lastUpdateTime = System.currentTimeMillis();
    private boolean activeRender;
    private AbstractClientPlayer player;
    private UUID uniqueID;
    private GameProfile profile;
    private HologramRenderer renderer;
    private ResourceLocation skin;
    private Vec3 currentPosition;
    private Vec3 previousPosition;
    private Runnable endCall = null;
    private boolean staticRender = false;
    private boolean textureLoaded = false;
    private int transition;
    private int scanBarTicks = 0;
    private float scanBar1 = 0;

    public HologramData(UUID uuid, UUID uniqueID, Vec3 currentPosition, BlockPos worldPosition, boolean itemMode) {
        this.worldPosition = worldPosition;
        this.itemMode = itemMode;
        final var info = getInfo(uuid);
        this.profile = info.getProfile();
        this.uniqueID = uniqueID;
        this.transition = TRANSITION_TICKS;
        this.activeRender = true;
        this.currentPosition = currentPosition;
        this.previousPosition = currentPosition;
        //? if 1.20.1
        ResourceUtil.loadSkin(info.getSkinLocation()).ifPresent(skin -> loadSkinAsync(profile, info.getModelName().equals("slim"), skin));
        //? if >=1.21.1
        //ResourceUtil.loadSkin(info.getSkin().texture()).ifPresent(skin -> loadSkinAsync(profile, info.getSkin().model().equals(PlayerSkin.Model.SLIM), skin));
    }

    public HologramData(String name, UUID uniqueID, BlockPos worldPosition, boolean itemMode) {
        this.worldPosition = worldPosition;
        this.itemMode = itemMode;
        generateInformationByName(name, uniqueID);
    }

    public HologramData generateInformationByName(String name, UUID uniqueID) {
        if (name.isEmpty()) {
            endCall(this::onEnd);
            return this;
        }

        this.uniqueID = uniqueID;
        this.staticRender = true;
        this.profile = new GameProfile(Util.NIL_UUID, name);
        this.transition = TRANSITION_TICKS;
        this.activeRender = true;
        ResourceUtil.getOrLoadFromUsername(name, (profile, slim, location) -> ResourceUtil.loadSkin(location).ifPresent(skin -> loadSkinAsync(profile, slim, skin)));
        return this;
    }

    private PlayerInfo getInfo(UUID uuid) {
        return Objects.requireNonNull(Minecraft.getInstance().player).connection.getPlayerInfo(uuid);
    }

    private void loadSkinAsync(GameProfile profile, boolean slim, NativeImage image) {
        this.profile = profile;
        this.player = Minecraft.getInstance().level == null ? null : new AbstractClientPlayer(Minecraft.getInstance().level, profile) {};
        this.renderer = new HologramRenderer(this, slim);
        this.skin = ResourceUtil.registerOrGet(profile.getName() + uniqueID,  new DynamicTexture(image));
        this.textureLoaded = true;
    }

    private void onEnd() {
        this.player = null;
        this.renderer = null;
        this.profile = null;
        this.skin = null;
    }

    public void tick() {
        if (!this.activeRender() || !this.textureLoaded) return;
        if (this.transition > 0) this.transition--;
        if (this.transition < 0) this.transition++;

        this.scanBarTicks++;
        if (this.scanBarTicks >= 2) {
            if (this.scanBar1 >= this.textureHeight) this.scanBar1 = 0;
            this.scanBar1 += 0.5f;
            this.scanBarTicks = 0;
        }
    }

    public float getScanBar1Frac() {
        return scanBar1 / textureHeight;
    }

    public float getAlphaPulse(float partialTicks) {
        if (!SVCConfig.showHolographicEffect) return 1f;
        if (!SVCConfig.flickeringHologram) return 190f / 250f;
        final var time = partialTicks + (player != null ? player.tickCount : 0);
        return Mth.clamp(200f / 250f * (0.75f + 0.40f * Mth.sin(time * 0.25f) + 0.05f * Mth.sin(time * 1.37f)), 0f, 1f);
    }

    public boolean isStaticRender() {
        return staticRender;
    }

    public float getAnimationScale(float partialTicks) {
        if (this.transition == 0) {
            var ret = this.endCall != null ? 0 : 1;
            if (this.endCall != null) {
                this.endCall.run();
                this.endCall = null;
            }
            return ret;
        }
        if (this.transition > 0) return AnimationUtil.outCubic(1 - (this.transition - partialTicks) / TRANSITION_TICKS);
        return AnimationUtil.inCubic(-(this.transition + partialTicks) / TRANSITION_TICKS);
    }

    public void endCall() {
        if (this.endCall == null && this.activeRender) {
            this.endCall = () -> activeRender = false;
            this.transition = -TRANSITION_TICKS;
            if (!this.itemMode) ClientLightTracker.removeHologram(this);
        }
    }

    public void endCall(Runnable runnable) {
        if (this.endCall == null) {
            this.endCall = runnable;
            this.transition = -TRANSITION_TICKS;
            if (!this.itemMode) ClientLightTracker.removeHologram(this);
        }
    }

    public void setPosition(Vec3 position) {
        if (!position.equals(this.currentPosition)) {
            this.previousPosition = this.getInterpolatedPosition();
            this.currentPosition = position;
            this.lastUpdateTime = System.currentTimeMillis();
        }
    }

    public Vec3 getInterpolatedPosition() {
        return previousPosition == null ? new Vec3(0, 0, 0) : previousPosition.lerp(currentPosition, Math.min(1.0, (System.currentTimeMillis() - lastUpdateTime) / 100.0));
    }

    public HologramData setActiveRender(boolean activeRender, Vec3 pos) {
        if (!this.itemMode) ClientLightTracker.updateHologram(this);
        this.setPosition(pos);
        if (this.activeRender == activeRender) return this;
        this.activeRender = activeRender;
        if (this.activeRender) this.transition = TRANSITION_TICKS;
        return this;
    }

    public boolean shouldRender() {
        if (!(this.player != null && textureLoaded)) return false;
        return !SVCConfig.flickeringHologram || Constants.RANDOM.nextInt(SVCConfig.flickerOccurrence <= 0 ? 1 : SVCConfig.flickerOccurrence) != 0;
    }

    public boolean activeRender() {
        if (profile != null && !staticRender) this.player = ClientRenderSystem.get().getPlayer(this.profile.getId());
        return this.player != null && this.skin != null && activeRender;
    }

    public GameProfile getProfile() {
        return profile == null ? this.profile = new GameProfile(Util.NIL_UUID, "") : profile;
    }

    public HologramRenderer getRenderer() {
        return renderer;
    }

    public AbstractClientPlayer getPlayer() {
        return player;
    }

    public ResourceLocation getSkin() {
        return skin;
    }

    public boolean isTextureLoaded() {
        return textureLoaded;
    }

    public Vec3 getCurrentPosition() {
        return currentPosition;
    }

    public Vec3 getPreviousPosition() {
        return previousPosition;
    }

    public BlockPos getWorldPosition() {
        return worldPosition;
    }
}
