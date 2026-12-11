import org.apache.commons.lang3.SystemUtils

plugins {
    idea
    java
    id("gg.essential.loom") version "0.10.0.+"
    id("dev.architectury.architectury-pack200") version "0.1.3"
}

val mcVersion: String by project
val modid: String by project
val modVersion: String by project
val baseGroup: String by project

group = baseGroup
version = modVersion

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(8))
}

loom {
    log4jConfigs.from(file("log4j2.xml"))
    runConfigs {
        "client" {
            if (SystemUtils.IS_OS_MAC_OSX) {
                vmArgs.remove("-XstartOnFirstThread")
            }
        }
        remove(getByName("server"))
    }
    forge {
        pack200Provider.set(dev.architectury.pack200.java.Pack200Adapter())
    }
}

repositories {
    mavenCentral()
    maven("https://maven.minecraftforge.net/")
    maven("https://libraries.minecraft.net")
}

dependencies {
    minecraft("com.mojang:minecraft:$mcVersion")
    mappings("de.oceanlabs.mcp:mcp_stable:22-$mcVersion")
    forge("net.minecraftforge:forge:$mcVersion-11.15.1.2318-$mcVersion")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.processResources {
    inputs.property("version", modVersion)
    inputs.property("mcversion", mcVersion)
    inputs.property("modid", modid)

    filesMatching("mcmod.info") {
        expand(mapOf("version" to modVersion, "mcversion" to mcVersion, "modid" to modid))
    }
}

tasks.jar {
    archiveBaseName.set(modid)
    manifest.attributes(
        "Specification-Title" to "KC Overlay",
        "Specification-Vendor" to "Dorpew",
        "Specification-Version" to "1",
        "Implementation-Title" to modid,
        "Implementation-Version" to modVersion,
        "Implementation-Vendor" to "Dorpew"
    )
}

tasks.assemble.get().dependsOn(tasks.named("remapJar"))

tasks.named("build") {
    doLast {
        val libs = layout.buildDirectory.dir("libs").get().asFile
        val finalJar = file("$libs/KcOverlay-0.1.0.jar")
        libs.listFiles()?.forEach { jar ->
            if (jar.name.endsWith("-dev.jar")) {
                jar.delete()
            } else if (jar.name.endsWith(".jar") && jar != finalJar
                    && !jar.name.endsWith("-sources.jar") && !jar.name.endsWith("-javadoc.jar")) {
                jar.renameTo(finalJar)
            }
        }

        val home = System.getenv("HOME") ?: System.getProperty("user.home")
        val downloads = file("$home/storage/downloads")
        if (downloads.isDirectory && finalJar.isFile) {
            copy {
                from(finalJar)
                into(downloads)
            }
        }
    }
}
