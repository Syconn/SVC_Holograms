import gg.meza.stonecraft.mod

plugins {
    id("gg.meza.stonecraft")
}

modSettings {
    clientOptions {
        fov = 90
        guiScale = 3
        narrator = false
        darkBackground = true
        musicVolume = 0.0
    }

    variableReplacements = mapOf(
        "arch" to mod.prop("arch", "*"),
        "midnight" to mod.prop("midnight", "*"),
        "vc" to mod.prop("vc", "*")
    )
}

repositories {
    maven("https://maven.fzzyhmstrs.me/")
    maven("https://maven.architectury.dev/")
    maven("https://maven.terraformersmc.com/")
    maven("https://maven.midnightdust.eu/releases")
    maven("https://maven.maxhenkel.de/repository/public")
    maven("https://api.modrinth.com/maven")
}

val isDeobfuscated = stonecutter.current.parsed >= "26.1"
dependencies {
    val imp = if (isDeobfuscated) "implementation" else "modImplementation"
    val rnt = if (isDeobfuscated) "runtimeOnly" else "modRuntimeOnly"
    val loader = when {
        mod.isForge -> "forge"
        mod.isNeoforge -> "neoforge"
        else -> "fabric"
    }

    add(rnt, "maven.modrinth:simple-voice-chat:$loader-${mod.prop("vc")}")
    if (loader == "fabric") {
        add(rnt, "de.maxhenkel.voicechat:voicechat-api:${mod.prop("vcapi")}")
        add(imp, "de.maxhenkel.voicechat:voicechat-api:${mod.prop("vcapi")}")
    } else add("compileOnly", "de.maxhenkel.voicechat:voicechat-api:${mod.prop("vcapi")}")

    add(imp, "dev.architectury:architectury-${loader}:${mod.prop("arch")}")

    var midnight = ""
    if (mod.prop("minecraft_version") == "26.1.2") {
        midnight = "eu.midnightdust:midnightlib:${mod.prop("midnight")}+26.1-$loader"
    } else {
        midnight = "eu.midnightdust:midnightlib:${mod.prop("midnight")}+${mod.prop("minecraft_version")}-$loader"
    }
    add(imp, midnight)
    include(midnight)
}

loom {
    if (mod.isForge) {
        forge {
            mixinConfigs("${mod.id}.mixins.json")
        }
    }

    // For Multiplayer Testing
    runs {
        create("client2") {
            client()
            name = "Client 2"
            programArgs("--username", "Dev2")
        }
    }
}

if (mod.isForge) {
    tasks.withType<JavaExec>().configureEach {
        dependsOn("generatePackMCMetaJson")
    }
}

stonecutter {
    replacements {
        string {
            direction = eval(current.version, ">=1.21.1")
            replace("Network.CHANNEL.sendToPlayer", "NetworkManager.sendToPlayer")
            replace("Network.CHANNEL.sendToServer", "NetworkManager.sendToServer")
            replace("mod.syconn.svc.network.Network", "dev.architectury.networking.NetworkManager")
            replace("mod.syconn.svc.utils.item.HologramTag", "mod.syconn.svc.utils.item.HologramComponent")
            replace("HologramTag", "HologramComponent")
            exclude("mod/syconn/svc/SVC.java")
        }
        string {
            direction = eval(current.version, ">=1.21.11")
            replace("ResourceLocation", "Identifier")
            replace("import net.minecraft.Util;", "import net.minecraft.util.Util;")
            replace("location", "identifier")
        }
        string {
            direction = mod.isForge || mod.isNeoforge
            replace("@Environment(EnvType.CLIENT)", "@OnlyIn(Dist.CLIENT)")
        }
        string {
            direction = mod.isForge
            replace("import net.fabricmc.api.EnvType", "import net.minecraftforge.api.distmarker.Dist")
            replace("import net.fabricmc.api.Environment", "import net.minecraftforge.api.distmarker.OnlyIn")
        }
        string {
            direction = mod.isNeoforge
            replace("import net.fabricmc.api.EnvType", "import net.neoforged.api.distmarker.Dist")
            replace("import net.fabricmc.api.Environment", "import net.neoforged.api.distmarker.OnlyIn")
        }
    }
}

publishMods {
    modrinth {

    }

    curseforge {

    }
}
