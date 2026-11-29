package mod.syconn.svc.core;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.architectury.event.events.client.ClientCommandRegistrationEvent;
import dev.architectury.platform.Platform;
import mod.syconn.svc.client.ClientHooks;
import mod.syconn.svc.utils.generic.ResourceUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;

public class ModCommands {

    public static void clientRegister() {
        ClientCommandRegistrationEvent.EVENT.register((dispatcher, context) -> dispatcher.register(ClientCommandRegistrationEvent.literal("svc")
                .then(ClientCommandRegistrationEvent.literal("dumpServerSkins").requires(s -> Platform.isDevelopmentEnvironment()).executes(ctx -> {
                    ResourceUtil.getServerTextures().values().forEach(res -> {
                        var textureManager = Minecraft.getInstance().getTextureManager();
                        var abstractTexture = textureManager.getTexture(res);
                        if (abstractTexture instanceof DynamicTexture dynamicTexture) {
                            var pixels = dynamicTexture.getPixels();
                            if (pixels != null) {
                                ResourceUtil.dumpTextureToDisk(pixels, "hologram_" + System.currentTimeMillis());
                                ctx.getSource().arch$sendSuccess(() -> Component.literal("Dumped texture."), false);
                            }
                        }
                    });
                    return 1;
                })).then(ClientCommandRegistrationEvent.literal("uploadSkins").then(ClientCommandRegistrationEvent.argument("filename", StringArgumentType.string()).suggests((ctx, builder) -> {
                    var skinsDir = Platform.getGameFolder().resolve("svc/skins");
                    if (Files.isDirectory(skinsDir)) {
                        try (var stream = Files.list(skinsDir)) {
                            stream.filter(p -> p.toString().toLowerCase().endsWith(".png")).map(p -> p.getFileName().toString()).forEach(builder::suggest);
                        } catch (IOException ignored) {}
                    }
                    return builder.buildFuture();
                }).executes(ctx -> {
                    var filename = StringArgumentType.getString(ctx, "filename");
                    var file = Platform.getGameFolder().resolve("svc/skins").resolve(filename);

                    if (!Files.isRegularFile(file)) {
                        ctx.getSource().arch$sendFailure(Component.literal("File not found: " + filename));
                        return 0;
                    }

                    ClientHooks.uploadTexture(file);
                    ctx.getSource().arch$sendSuccess(() -> Component.literal("Uploading " + filename), true);
                    return 1;
                })))
        ));
    }
}
