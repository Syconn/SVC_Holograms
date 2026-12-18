package mod.syconn.svc.utils.generic;

//? if =1.21.1
//import net.minecraft.client.resources.PlayerSkin;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.blaze3d.platform.NativeImage;
import dev.architectury.platform.Platform;
import dev.architectury.utils.GameInstance;
import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.util.TriConsumer;

import java.io.IOException;
import java.nio.file.Files;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

@Environment(EnvType.CLIENT)
public class ResourceUtil {

    private static final Map<String, Identifier> TEXTURE_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, Identifier> SERVER_TEXTURE_CACHE = new ConcurrentHashMap<>();
    private static final Map<Identifier, NativeImage> SKIN_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, GameProfile> PROFILE_CACHE = new ConcurrentHashMap<>();

    public static void loadGameProfile(String name, Consumer<GameProfile> profileHandler) {
        final var key = name.toLowerCase();
        if (FontUtil.isValidPlayerName(key)) {
            //? if 1.20.1
            //if (!PROFILE_CACHE.containsKey(key)) SkullBlockEntity.updateGameprofile(new GameProfile(Util.NIL_UUID, key), profile -> handleProfileCache(profile, profileHandler));
            //? if =1.21.1
//            if (!PROFILE_CACHE.containsKey(key)) SkullBlockEntity.fetchGameProfile(key).thenAccept(optional -> optional.ifPresent(profile -> handleProfileCache(profile, profileHandler)));
            if (!PROFILE_CACHE.containsKey(key)) CompletableFuture.supplyAsync(() -> Minecraft.getInstance().services().profileResolver().fetchByName(key), Util.backgroundExecutor()).thenAcceptAsync(optional -> optional.ifPresent(profile -> handleProfileCache(profile, profileHandler)), Minecraft.getInstance());
            else profileHandler.accept(PROFILE_CACHE.get(key));
        } else profileHandler.accept(new GameProfile(Util.NIL_UUID, key));
    }

    public static void loadGameProfile(String key, Runnable callback) {
        final var name = key.toLowerCase();
        //? if 1.20.1
        //if (FontUtil.isValidPlayerName(name) && !PROFILE_CACHE.containsKey(name)) SkullBlockEntity.updateGameprofile(new GameProfile(Util.NIL_UUID, name), profile -> handleProfileCache(profile, p -> callback.run()));
        //? if =1.21.1
//        if (FontUtil.isValidPlayerName(name) && !PROFILE_CACHE.containsKey(name)) SkullBlockEntity.fetchGameProfile(name).thenAccept(optional -> optional.ifPresent(profile -> handleProfileCache(profile, p -> callback.run())));
        //? if >1.21.1
        if (FontUtil.isValidPlayerName(name) && !PROFILE_CACHE.containsKey(name)) CompletableFuture.supplyAsync(() -> Minecraft.getInstance().services().profileResolver().fetchByName(name), Util.backgroundExecutor()).thenAcceptAsync(optional -> optional.ifPresent(profile -> handleProfileCache(profile, p -> callback.run())), Minecraft.getInstance());
    }

    private static void handleProfileCache(GameProfile profile, Consumer<GameProfile> profileHandler) {
        //? if <1.21.9
        //PROFILE_CACHE.put(profile.getName().toLowerCase(), profile);
        //? if >=1.21.9
        PROFILE_CACHE.put(profile.name().toLowerCase(), profile);
        //? if 1.20.1 {
        /*final var identifier = Minecraft.getInstance().getSkinManager().getInsecureSkinLocation(profile);
        loadSkin(identifier).ifPresent(nativeImage -> {
            SKIN_CACHE.put(identifier, nativeImage);
            profileHandler.accept(profile);
        });
        *///? } elif <1.21.9 {
        /*Minecraft.getInstance().getSkinManager().getOrLoad(profile).thenAccept(skin -> loadSkin(skin.texture()).ifPresent(nativeImage -> {
            SKIN_CACHE.put(skin.texture(), nativeImage);
            profileHandler.accept(profile);
        }));
        *///? } else {
        Minecraft.getInstance().getSkinManager().get(profile).thenAccept(optional -> optional.ifPresent(skin -> {
            final var texture = skin.body().id();
            loadSkin(texture).ifPresent(nativeImage -> {
                SKIN_CACHE.put(texture, nativeImage);
                profileHandler.accept(profile);
            });
        }));
        //? }
    }

    public static Collection<GameProfile> getPlayerProfiles() {
        return PROFILE_CACHE.values();
    }

    public static Optional<NativeImage> loadSkin(Identifier skinLocation) {
        if (SKIN_CACHE.containsKey(skinLocation)) return Optional.of(SKIN_CACHE.get(skinLocation).mappedCopy(p -> p));
        if (GameInstance.getClient().getResourceManager().getResource(skinLocation).isPresent()) return loadResource(skinLocation);
        return getTextureImage(skinLocation);
    }

    private static Optional<NativeImage> getTextureImage(Identifier identifier) {
        var abstractTexture = GameInstance.getClient().getTextureManager().getTexture(identifier);
        if (abstractTexture instanceof DynamicTexture dynamicTexture) return Optional.ofNullable(dynamicTexture.getPixels());
        return Optional.empty();
    }

    private static Optional<NativeImage> loadResource(Identifier identifier) {
        try {
            var inputStream = GameInstance.getClient().getResourceManager().open(identifier);
            var nativeImage = NativeImage.read(inputStream);
            inputStream.close();
            return Optional.of(nativeImage);
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    public static void getOrLoadFromUsername(String name, TriConsumer<GameProfile, Boolean, Identifier> getter) {
        name = name.toLowerCase();
        var profile = PROFILE_CACHE.get(name);
        if (profile != null) loadFromProfile(profile, getter);
        else if (SERVER_TEXTURE_CACHE.containsKey(name)) {
            var id = SERVER_TEXTURE_CACHE.get(name);
            getter.accept(new GameProfile(Util.NIL_UUID, name), name.contains("slim"), id);
        } else loadGameProfile(name, resolvedProfile -> loadFromProfile(resolvedProfile, getter));
    }

    public static void loadFromProfile(GameProfile profile, TriConsumer<GameProfile, Boolean, Identifier> getter) {
        //? if 1.20.1 {
        /*if (!isResolved(profile)) getter.accept(profile, DefaultPlayerSkin.getSkinModelName(profile.getId()).equals("slim"), DefaultPlayerSkin.getDefaultSkin(profile.getId()));
        else Minecraft.getInstance().getSkinManager().registerSkins(profile, (type, resourceLocation, minecraftProfileTexture) -> {
            if (type == MinecraftProfileTexture.Type.SKIN) getter.accept(profile, minecraftProfileTexture.getMetadata("model") != null, resourceLocation);
        }, false);
        *///? } else {
        var insecureSkin = Minecraft.getInstance().getSkinManager().getInsecureSkin(profile);
        if (isResolved(profile)) getter.accept(profile, insecureSkin.model().equals(PlayerSkin.Model.SLIM), insecureSkin.texture());
        else Minecraft.getInstance().getSkinManager().getOrLoad(profile).thenAccept(skin -> getter.accept(profile, skin.model().equals(PlayerSkin.Model.SLIM), skin.texture()));
        //? }
    }

    private static boolean isResolved(GameProfile profile) {
        return profile != null && profile.getId() != null && !profile.getProperties().get("textures").isEmpty();
    }

    public static Identifier registerOrGet(String id, DynamicTexture texture) {
        if (TEXTURE_CACHE.containsKey(id.toLowerCase())) return TEXTURE_CACHE.get(id.toLowerCase());
        var resourceLocation = GameInstance.getClient().getTextureManager().register(id.toLowerCase(), texture);
        TEXTURE_CACHE.put(id.toLowerCase(), resourceLocation);
        return resourceLocation;
    }

    public static void registerServerTexture(String id, DynamicTexture texture) {
        if (!SERVER_TEXTURE_CACHE.containsKey(id.toLowerCase())) SERVER_TEXTURE_CACHE.put(id.toLowerCase(), GameInstance.getClient().getTextureManager().register(id.toLowerCase(), texture));
    }

    public static Map<String, Identifier> getServerTextures() {
        return SERVER_TEXTURE_CACHE;
    }

    public static void clearServerTextures() {
        SERVER_TEXTURE_CACHE.clear();
    }

    public static void registerSkin(String id, NativeImage skin) {
        //? if 1.20.1
        //SKIN_CACHE.computeIfAbsent(new Identifier("skins/" + id), p -> skin);
        //? if >=1.21.1
        SKIN_CACHE.computeIfAbsent(Identifier.withDefaultNamespace("skins/" + id), p -> skin);
    }

    public static void dumpTextureToDisk(NativeImage image, String filename) {
        var debugDir = Platform.getGameFolder().resolve("svc/debug");
        try {
            Files.createDirectories(debugDir);
            var out = debugDir.resolve(filename + ".png");
            image.writeToFile(out);
            System.out.println("Dumped texture to {" + out.toAbsolutePath() + "}");
        } catch (IOException e) {
            System.out.println("Failed to dump texture " + e);
        }
    }
}