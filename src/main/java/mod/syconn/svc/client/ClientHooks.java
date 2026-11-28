package mod.syconn.svc.client;

import mod.syconn.svc.client.screen.HologramScreen;
import mod.syconn.svc.client.sounds.BlockHoloProjectorSoundInstance;
import mod.syconn.svc.network.Network;
import mod.syconn.svc.network.packets.server.TextureUploadPacket;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.server.permission.PermissionAPI;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.function.Supplier;

public class ClientHooks {

    public static Screen createHologramScreen(BlockPos pos, @Nullable ItemStack stack) {
        return new HologramScreen(pos, stack);
    }

    public static BlockHoloProjectorSoundInstance playerHoloSound(BlockPos pos, Supplier<Boolean> activeCheck) {
        return new BlockHoloProjectorSoundInstance(pos, activeCheck);
    }

    public static void uploadTexture(Path localFile) {
        try {
            byte[] bytes = Files.readAllBytes(localFile);
            int chunkSize = 32000;
            int totalChunks = (int) Math.ceil(bytes.length / (double) chunkSize);
            for (int i = 0; i < totalChunks; i++) {
                int start = i * chunkSize;
                int end = Math.min(start + chunkSize, bytes.length);
                byte[] chunk = Arrays.copyOfRange(bytes, start, end);
                Network.CHANNEL.sendToServer(new TextureUploadPacket(localFile.getFileName().toString(), chunk, i, totalChunks));
            }
        } catch (IOException e) {
            System.out.println("Failed to read local texture file" + e);
        }
    }
}
