package mod.syconn.svc.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.architectury.utils.GameInstance;
import mod.syconn.svc.client.model.HologramModel;
import mod.syconn.svc.compat.midnight.SVCConfig;
import mod.syconn.svc.utils.client.HologramData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.*;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.util.Objects;

@Environment(EnvType.CLIENT)
public class HologramRenderer extends LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    private static final Minecraft mc = GameInstance.getClient();
    private static float tintR = 1f, tintG = 1f, tintB = 1f;
    private static String lastTintState = "";
    private final HologramData data;

    private HologramRenderer(EntityRendererProvider.Context context, HologramData data, boolean useSlimModel) {
        super(context, new HologramModel(context.bakeLayer(useSlimModel ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), useSlimModel), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this, new HumanoidArmorModel<>(context.bakeLayer(useSlimModel ? ModelLayers.PLAYER_SLIM_INNER_ARMOR : ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidArmorModel<>(context.bakeLayer(useSlimModel ? ModelLayers.PLAYER_SLIM_OUTER_ARMOR : ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
        this.addLayer(new PlayerItemInHandLayer<>(this, context.getItemInHandRenderer()));
        this.addLayer(new ArrowLayer<>(context, this));
        this.addLayer(new Deadmau5EarsLayer(this));
        this.addLayer(new CapeLayer(this));
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getItemInHandRenderer()));
        this.addLayer(new ElytraLayer<>(this, context.getModelSet()));
        this.addLayer(new ParrotOnShoulderLayer<>(this, context.getModelSet()));
        this.addLayer(new SpinAttackEffectLayer<>(this, context.getModelSet()));
        this.addLayer(new BeeStingerLayer<>(this));
        this.data = data;
    }

    public HologramRenderer(HologramData data, boolean useSlimModel) {
        this(new EntityRendererProvider.Context(mc.getEntityRenderDispatcher(), mc.getItemRenderer(), mc.getBlockRenderer(), mc.getEntityRenderDispatcher().getItemInHandRenderer(), mc.getResourceManager(), mc.getEntityModels(), mc.font),
                data, useSlimModel);
    }

    private static int getHolographicColorArgb() {
        var hex = SVCConfig.holographicColoring;
        if (hex == null || hex.isBlank()) return FastColor.ARGB32.color(255, 0, 148, 255);

        var cleaned = hex.replace("#", "").trim();
        if (cleaned.length() != 6 && cleaned.length() != 8) return FastColor.ARGB32.color(255, 0, 148, 255);

        try {
            long parsed = Long.parseLong(cleaned, 16);
            if (cleaned.length() == 6) return (int) (0xFF000000L | parsed);
            return (int) parsed;
        } catch (NumberFormatException e) {
            return FastColor.ARGB32.color(255, 0, 148, 255);
        }
    }

    private static void refreshTintMultipliers() {
        var argb = getHolographicColorArgb();
        tintR = FastColor.ARGB32.red(argb) / 255f; tintG = FastColor.ARGB32.green(argb) / 255f; tintB = FastColor.ARGB32.blue(argb) / 255f;
    }

    public void render(PoseStack poseStack, MultiBufferSource buffer, float partialTicks, int packedLight) {
        this.data.tick();

        if (this.data.shouldRender()) {
            if (!Objects.equals(SVCConfig.holographicColoring, lastTintState)) {
                lastTintState = SVCConfig.holographicColoring;
                refreshTintMultipliers();
            }

            var player = this.data.getPlayer();
            poseStack.pushPose();
            var scale = this.data.getAnimationScale(partialTicks);
            poseStack.scale(scale, scale, scale);
            this.setModelProperties(player);
            this.render(player, player.getYRot(), partialTicks, poseStack, buffer, packedLight);

            if (SVCConfig.showScanLines) {
                poseStack.pushPose();
                float bodyYaw = Mth.rotLerp(partialTicks, player.yBodyRotO, player.yBodyRot);
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));

                drawScanBar(poseStack, buffer, player, data.getScanBar1Frac(), partialTicks);
                drawScanBar(poseStack, buffer, player, (data.getScanBar1Frac() + 1f/3f) % 1f, partialTicks);
                drawScanBar(poseStack, buffer, player, (data.getScanBar1Frac() + 2f/3f) % 1f, partialTicks);

                poseStack.popPose();
            }

            poseStack.popPose();
        }
    }

    private void drawScanBar(PoseStack poseStack, MultiBufferSource buffer, Player player, float yFrac, float partialTicks) {
        float modelHeight = player.getBbHeight() + 0.15f, barThickness = 0.03f, depthZ = 0.145f, y = yFrac * modelHeight;
        int r = 180, g = 220, b = 255, a = 160;

        poseStack.pushPose();
        if (y > 1.45f) {
            float bodyYaw = Mth.rotLerp(partialTicks, player.yBodyRotO, player.yBodyRot);
            float headYaw = Mth.rotLerp(partialTicks, player.yHeadRotO, player.yHeadRot);
            float netYaw = Mth.wrapDegrees(headYaw - bodyYaw);
            float pitch = Mth.lerp(partialTicks, player.xRotO, player.getXRot());

            float neckY = 1.5f;
            poseStack.translate(0, neckY, 0);
            poseStack.mulPose(Axis.YP.rotationDegrees(-netYaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
            poseStack.translate(0, -neckY, 0);
        }

        var matrix = poseStack.last().pose();
        var vb = buffer.getBuffer(RenderType.lightning());

        float sx, sz = (y <= 1.45f) ? depthZ : 0.26f;
        if (y >= 0.75f && y <= 1.45f) sx = 0.5f; else sx = 0.25f;
        quad(vb, matrix, -sx, y + barThickness, -sz,  sx, y + barThickness, -sz,  sx, y, -sz, -sx, y, -sz, r, g, b, a); // front
        quad(vb, matrix, -sx, y, -sz,  sx, y, -sz,  sx, y + barThickness, -sz, -sx, y + barThickness, -sz, r, g, b, a);
        quad(vb, matrix, -sx, y,  sz,  sx, y,  sz,  sx, y + barThickness,  sz, -sx, y + barThickness,  sz, r, g, b, a); // back
        quad(vb, matrix, -sx, y + barThickness,  sz,  sx, y + barThickness,  sz,  sx, y,  sz, -sx, y,  sz, r, g, b, a);
        quad(vb, matrix, -sx, y + barThickness,  sz, -sx, y + barThickness, -sz, -sx, y, -sz, -sx, y,  sz, r, g, b, a); // left
        quad(vb, matrix, -sx, y,  sz, -sx, y, -sz, -sx, y + barThickness, -sz, -sx, y + barThickness,  sz, r, g, b, a);
        quad(vb, matrix,  sx, y, -sz,  sx, y + barThickness, -sz,  sx, y + barThickness,  sz,  sx, y,  sz, r, g, b, a); // right
        quad(vb, matrix,  sx, y,  sz,  sx, y + barThickness,  sz,  sx, y + barThickness, -sz,  sx, y, -sz, r, g, b, a);

        poseStack.popPose();
    }

    private void setModelProperties(AbstractClientPlayer clientPlayer) {
        var playerModel = this.getModel();
        if (this.data.isStaticRender()) {
            var hologramModel = (HologramModel) this.getModel();
            hologramModel.setAllVisible(true);
            hologramModel.rightPants.visible = true;
            hologramModel.leftPants.visible = true;
            hologramModel.leftSleeve.visible = true;
            hologramModel.rightSleeve.visible = true;
            hologramModel.jacket.visible = true;
            hologramModel.hat.visible = true;
            clientPlayer.setYHeadRot(0);
        } else if (clientPlayer.isSpectator()) {
            playerModel.setAllVisible(false);
            playerModel.head.visible = true;
            playerModel.hat.visible = true;
        } else {
            playerModel.setAllVisible(true);
            playerModel.hat.visible = clientPlayer.isModelPartShown(PlayerModelPart.HAT);
            playerModel.jacket.visible = clientPlayer.isModelPartShown(PlayerModelPart.JACKET);
            playerModel.leftPants.visible = clientPlayer.isModelPartShown(PlayerModelPart.LEFT_PANTS_LEG);
            playerModel.rightPants.visible = clientPlayer.isModelPartShown(PlayerModelPart.RIGHT_PANTS_LEG);
            playerModel.leftSleeve.visible = clientPlayer.isModelPartShown(PlayerModelPart.LEFT_SLEEVE);
            playerModel.rightSleeve.visible = clientPlayer.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE);
            playerModel.crouching = clientPlayer.isCrouching();
            HumanoidModel.ArmPose armPose = getArmPose(clientPlayer, InteractionHand.MAIN_HAND), armPose2 = getArmPose(clientPlayer, InteractionHand.OFF_HAND);
            if (armPose.isTwoHanded()) armPose2 = clientPlayer.getOffhandItem().isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;

            if (clientPlayer.getMainArm() == HumanoidArm.RIGHT) {
                playerModel.rightArmPose = armPose;
                playerModel.leftArmPose = armPose2;
            } else {
                playerModel.rightArmPose = armPose2;
                playerModel.leftArmPose = armPose;
            }
        }
    }

    private static HumanoidModel.ArmPose getArmPose(AbstractClientPlayer player, InteractionHand hand) {
        var itemStack = player.getItemInHand(hand);
        if (itemStack.isEmpty()) return HumanoidModel.ArmPose.EMPTY;
        else {
            if (player.getUsedItemHand() == hand && player.getUseItemRemainingTicks() > 0) {
                var useAnim = itemStack.getUseAnimation();
                if (useAnim == UseAnim.BLOCK) return HumanoidModel.ArmPose.BLOCK;
                else if (useAnim == UseAnim.BOW) return HumanoidModel.ArmPose.BOW_AND_ARROW;
                else if (useAnim == UseAnim.SPEAR) return HumanoidModel.ArmPose.THROW_SPEAR;
                else if (useAnim == UseAnim.CROSSBOW && hand == player.getUsedItemHand()) return HumanoidModel.ArmPose.CROSSBOW_CHARGE;
                else if (useAnim == UseAnim.SPYGLASS) return HumanoidModel.ArmPose.SPYGLASS;
                else if (useAnim == UseAnim.TOOT_HORN) return HumanoidModel.ArmPose.TOOT_HORN;
                else if (useAnim == UseAnim.BRUSH) return HumanoidModel.ArmPose.BRUSH;
            } else if (!player.swinging && itemStack.is(Items.CROSSBOW) && CrossbowItem.isCharged(itemStack)) return HumanoidModel.ArmPose.CROSSBOW_HOLD;
            return HumanoidModel.ArmPose.ITEM;
        }
    }

    //? if 1.20.1 {
    /*private void quad(VertexConsumer vb, Matrix4f matrix, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, int r, int g, int b, int a) {
        vb.vertex(matrix, x1, y1, z1).color(r, g, b, a).endVertex();
        vb.vertex(matrix, x2, y2, z2).color(r, g, b, a).endVertex();
        vb.vertex(matrix, x3, y3, z3).color(r, g, b, a).endVertex();
        vb.vertex(matrix, x4, y4, z4).color(r, g, b, a).endVertex();
    }

    @Override
    protected @Nullable RenderType getRenderType(@NotNull AbstractClientPlayer livingEntity, boolean bodyVisible, boolean translucent, boolean glowing) {
        return RenderType.entityTranslucentCull(this.data.getSkin() == null ? DefaultPlayerSkin.getDefaultSkin() : this.data.getSkin());
    }

    @Override
    protected void renderNameTag(@NotNull AbstractClientPlayer entity, @NotNull Component displayName, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) { }

    public void render(AbstractClientPlayer player, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        this.model.attackTime = this.getAttackAnim(player, partialTicks);
        this.model.riding = player.isPassenger();
        this.model.young = player.isBaby();
        var f = Mth.rotLerp(partialTicks, player.yBodyRotO, player.yBodyRot);
        var g = Mth.rotLerp(partialTicks, player.yHeadRotO, player.yHeadRot);
        var h = g - f;
        if (player.isPassenger() && player.getVehicle() instanceof LivingEntity livingEntity) {
            f = Mth.rotLerp(partialTicks, livingEntity.yBodyRotO, livingEntity.yBodyRot);
            h = g - f;
            var i = Mth.wrapDegrees(h);
            if (i < -85.0F) i = -85.0F;
            if (i >= 85.0F) i = 85.0F;
            f = g - i;
            if (i * i > 2500.0F) f += i * 0.2F;
            h = g - f;
        }

        var j = Mth.lerp(partialTicks, player.xRotO, player.getXRot());
        if (isEntityUpsideDown(player)) {
            j *= -1.0F;
            h *= -1.0F;
        }

        var ix = this.getBob(player, partialTicks);
        this.setupRotations(player, poseStack, ix, f, partialTicks);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        this.scale(player, poseStack, partialTicks);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        var k = 0.0F;
        var l = 0.0F;
        if (!player.isPassenger() && player.isAlive()) {
            k = player.walkAnimation.speed(partialTicks);
            l = player.walkAnimation.position(partialTicks);
            if (k > 1.0F) k = 1.0F;
        }

        this.model.prepareMobModel(player, l, k, partialTicks);
        this.model.setupAnim(player, l, k, ix, h, j);
        var minecraft = Minecraft.getInstance();
        var bl = this.isBodyVisible(player);
        var bl2 = !bl && !player.isInvisibleTo(Objects.requireNonNull(minecraft.player));
        var bl3 = minecraft.shouldEntityAppearGlowing(player);
        var renderType = this.getRenderType(player, bl, bl2, bl3);

        if (renderType != null) {
            var vertexConsumer = buffer.getBuffer(renderType);
            var m = getOverlayCoords(player, this.getWhiteOverlayProgress(player, partialTicks));
            float r = SVCConfig.tintHologram ? tintR : 1f, gr = SVCConfig.tintHologram ? tintG : 1f, b = SVCConfig.tintHologram ? tintB : 1f;
            this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, m, r, gr, b, bl2 ? 0.15F : this.data.getAlphaPulse(partialTicks));
        }

        if (!player.isSpectator()) for (var renderLayer : this.layers) renderLayer.render(poseStack, buffer, packedLight, player, l, k, partialTicks, ix, h, j);
        poseStack.popPose();
    }

    public @NotNull Vec3 getRenderOffset(AbstractClientPlayer entity, float partialTicks) {
        return entity.isCrouching() ? new Vec3(0.0, -0.125, 0.0) : super.getRenderOffset(entity, partialTicks);
    }

    protected void setupRotations(AbstractClientPlayer entityLiving, @NotNull PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTicks) {
        float f = entityLiving.getSwimAmount(partialTicks);
        if (entityLiving.isFallFlying()) {
            super.setupRotations(entityLiving, poseStack, ageInTicks, rotationYaw, partialTicks);
            float g = entityLiving.getFallFlyingTicks() + partialTicks;
            float h = Mth.clamp(g * g / 100.0F, 0.0F, 1.0F);
            if (!entityLiving.isAutoSpinAttack()) poseStack.mulPose(Axis.XP.rotationDegrees(h * (-90.0F - entityLiving.getXRot())));

            Vec3 vec3 = entityLiving.getViewVector(partialTicks);
            Vec3 vec32 = entityLiving.getDeltaMovementLerped(partialTicks);
            double d = vec32.horizontalDistanceSqr();
            double e = vec3.horizontalDistanceSqr();
            if (d > 0.0 && e > 0.0) {
                double i = (vec32.x * vec3.x + vec32.z * vec3.z) / Math.sqrt(d * e);
                double j = vec32.x * vec3.z - vec32.z * vec3.x;
                poseStack.mulPose(Axis.YP.rotation((float)(Math.signum(j) * Math.acos(i))));
            }
        } else if (f > 0.0F) {
            super.setupRotations(entityLiving, poseStack, ageInTicks, rotationYaw, partialTicks);
            float gx = entityLiving.isInWater() ? -90.0F - entityLiving.getXRot() : -90.0F;
            float hx = Mth.lerp(f, 0.0F, gx);
            poseStack.mulPose(Axis.XP.rotationDegrees(hx));
            if (entityLiving.isVisuallySwimming()) poseStack.translate(0.0F, -1.0F, 0.3F);
        } else super.setupRotations(entityLiving, poseStack, ageInTicks, rotationYaw, partialTicks);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(AbstractClientPlayer entity) {
        return entity.getSkinTextureLocation();
    }
    *///? } else {
    private void quad(VertexConsumer vb, Matrix4f matrix, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, int r, int g, int b, int a) {
        vb.addVertex(matrix, x1, y1, z1).setColor(r, g, b, a);
        vb.addVertex(matrix, x2, y2, z2).setColor(r, g, b, a);
        vb.addVertex(matrix, x3, y3, z3).setColor(r, g, b, a);
        vb.addVertex(matrix, x4, y4, z4).setColor(r, g, b, a);
    }

    @Override
    protected @Nullable RenderType getRenderType(AbstractClientPlayer livingEntity, boolean bodyVisible, boolean translucent, boolean glowing) {
        return RenderType.entityTranslucent(this.data.getSkin() == null ? DefaultPlayerSkin.getDefaultTexture() : this.data.getSkin());
    }

    @Override
    protected void renderNameTag(AbstractClientPlayer entity, Component displayName, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTick) { }

    public void render(AbstractClientPlayer entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        this.model.attackTime = this.getAttackAnim(entity, partialTicks);
        this.model.riding = entity.isPassenger();
        this.model.young = entity.isBaby();
        var f = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        var g = Mth.rotLerp(partialTicks, entity.yHeadRotO, entity.yHeadRot);
        var h = g - f;
        if (entity.isPassenger() && entity.getVehicle() instanceof LivingEntity livingEntity) {
            f = Mth.rotLerp(partialTicks, livingEntity.yBodyRotO, livingEntity.yBodyRot);
            h = g - f;
            var i = Mth.wrapDegrees(h);
            if (i < -85.0F) i = -85.0F;
            if (i >= 85.0F) i = 85.0F;
            f = g - i;
            if (i * i > 2500.0F) f += i * 0.2F;
            h = g - f;
        }

        var j = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
        if (isEntityUpsideDown(entity)) {
            j *= -1.0F;
            h *= -1.0F;
        }

        h = Mth.wrapDegrees(h);
        if (entity.hasPose(Pose.SLEEPING)) {
            var direction = entity.getBedOrientation();
            if (direction != null) {
                float k = entity.getEyeHeight(Pose.STANDING) - 0.1F;
                poseStack.translate(-direction.getStepX() * k, 0.0F, -direction.getStepZ() * k);
            }
        }

        var ix = entity.getScale();
        poseStack.scale(ix, ix, ix);
        var k = this.getBob(entity, partialTicks);
        setupRotations(entity, poseStack, k, f, partialTicks, ix);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        scale(entity, poseStack, partialTicks);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        var l = 0.0F;
        var m = 0.0F;
        if (!entity.isPassenger() && entity.isAlive()) {
            l = entity.walkAnimation.speed(partialTicks);
            m = entity.walkAnimation.position(partialTicks);
            if (entity.isBaby()) m *= 3.0F;
            if (l > 1.0F) l = 1.0F;
        }

        this.model.prepareMobModel(entity, m, l, partialTicks);
        this.model.setupAnim(entity, m, l, k, h, j);
        this.model.setAllVisible(true);
        var minecraft = Minecraft.getInstance();
        var bl = this.isBodyVisible(entity);
        var bl2 = !bl && !entity.isInvisibleTo(minecraft.player);
        var bl3 = minecraft.shouldEntityAppearGlowing(entity);
        var renderType = this.getRenderType(entity, bl, bl2, bl3);
        if (renderType != null) {
            var vertexConsumer = buffer.getBuffer(renderType);
            int n = getOverlayCoords(entity, this.getWhiteOverlayProgress(entity, partialTicks));
            float r = SVCConfig.tintHologram ? tintR : 1f, gr = SVCConfig.tintHologram ? tintG : 1f, b = SVCConfig.tintHologram ? tintB : 1f;
            this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, n, FastColor.ARGB32.colorFromFloat( bl2 ? 0.15F : this.data.getAlphaPulse(partialTicks) - 0.2f, r, gr, b));
        }

        if (!entity.isSpectator()) for (var renderLayer : this.layers) renderLayer.render(poseStack, buffer, packedLight, entity, m, l, partialTicks, k, h, j);
        poseStack.popPose();
    }

    public @NotNull Vec3 getRenderOffset(AbstractClientPlayer entity, float partialTicks) {
        return entity.isCrouching() ? new Vec3(0.0, -0.125, 0.0) : super.getRenderOffset(entity, partialTicks);
    }

    protected void setupRotations(AbstractClientPlayer entity, PoseStack poseStack, float bob, float yBodyRot, float partialTick, float scale) {
        var f = entity.getSwimAmount(partialTick);
        var g = entity.getViewXRot(partialTick);
        if (entity.isFallFlying()) {
            super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale);
            var h = (float)entity.getFallFlyingTicks() + partialTick;
            var i = Mth.clamp(h * h / 100.0F, 0.0F, 1.0F);
            if (!entity.isAutoSpinAttack()) poseStack.mulPose(Axis.XP.rotationDegrees(i * (-90.0F - g)));

            var vec3 = entity.getViewVector(partialTick);
            var vec32 = entity.getDeltaMovementLerped(partialTick);
            var d = vec32.horizontalDistanceSqr();
            var e = vec3.horizontalDistanceSqr();
            if (d > (double)0.0F && e > (double)0.0F) {
                double j = (vec32.x * vec3.x + vec32.z * vec3.z) / Math.sqrt(d * e);
                double k = vec32.x * vec3.z - vec32.z * vec3.x;
                poseStack.mulPose(Axis.YP.rotation((float)(Math.signum(k) * Math.acos(j))));
            }
        } else if (f > 0.0F) {
            super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale);
            var h = entity.isInWater() ? -90.0F - g : -90.0F;
            var i = Mth.lerp(f, 0.0F, h);
            poseStack.mulPose(Axis.XP.rotationDegrees(i));
            if (entity.isVisuallySwimming()) poseStack.translate(0.0F, -1.0F, 0.3F);
        } else super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(AbstractClientPlayer entity) {
        return this.data.getSkin();
    }
    //? }
}
