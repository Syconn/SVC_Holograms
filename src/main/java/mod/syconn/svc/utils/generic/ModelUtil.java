package mod.syconn.svc.utils.generic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;

public class ModelUtil {

    public static <T extends LivingEntity> void moveHoldingArm(T entity, InteractionHand hand, HumanoidModel<?> model, float delta, float pitch, float yaw, float roll) {
        boolean leftArm = entity.getMainArm() == HumanoidArm.LEFT, mainHand = hand == InteractionHand.MAIN_HAND, holdingLeft = mainHand == leftArm;
        float finalYaw = holdingLeft ? -yaw : yaw, finalRoll = holdingLeft ? -roll : roll;
        var arm = holdingLeft ? model.leftArm : model.rightArm;
        arm.xRot = Mth.lerp(delta, arm.xRot, pitch);
        arm.yRot = Mth.lerp(delta, arm.yRot, finalYaw);
        arm.zRot = Mth.lerp(delta, arm.zRot, finalRoll);
    }

    public static void renderHoloQuadAlpha(VertexConsumer consumer, PoseStack.Pose pose, BakedQuad quad, float red, float green, float blue, float alpha, int light, int overlay, float time) {
        var vertices = quad.getVertices();
        var matrix = pose.pose();
        //? if 1.20.1
        //var normalMatrix = pose.normal();
        var normal = quad.getDirection().getNormal();
        float nx = normal.getX(), ny = normal.getY(), nz = normal.getZ();
        var finalAlpha = alpha * (0.80f + 0.20f * Mth.sin(time * 0.25f));
        for (int vertex = 0; vertex < 4; vertex++) {
            var offset = vertex * 8;
            float x = Float.intBitsToFloat(vertices[offset]), y = Float.intBitsToFloat(vertices[offset + 1]), z = Float.intBitsToFloat(vertices[offset + 2]), u = Float.intBitsToFloat(vertices[offset + 4]), v = Float.intBitsToFloat(vertices[offset + 5]);
            //? if 1.20.1
            //consumer.vertex(matrix, x, y, z).color((int)(red * 255.0f), (int)(green * 255.0f), (int)(blue * 255.0f), (int)(finalAlpha * 255.0f)).uv(u, v).overlayCoords(overlay).uv2(light).normal(normalMatrix, nx, ny, nz).endVertex();
            //? if >=1.21.1
            consumer.addVertex(matrix, x, y, z).setColor((int)(red * 255.0f), (int)(green * 255.0f), (int)(blue * 255.0f), (int)(finalAlpha * 255.0f)).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
        }
    }

    public static boolean isLeftHanded(ItemDisplayContext renderMode) {
        return renderMode == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || renderMode == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
    }
}
