/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2025 The Railways Team
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

loom {
    accessWidenerPath = file("src/main/resources/railways.accesswidener")
}

architectury {
    common {
        for(p in rootProject.subprojects) {
            if(p != project) {
                this@common.add(p.name)
            }
        }
    }
}

dependencies {
    // We depend on fabric loader here to use the fabric @Environment annotations and get the mixin dependencies
    // Do NOT use other classes from fabric loader
    modImplementation("net.fabricmc:fabric-loader:${"fabric_loader_version"()}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${"fabric_api_version"()}")

    // Create Refabricated and its dependencies
    val createJarFile = rootProject.extra["createJarFile"] as File?
    if (createJarFile != null) {
        modImplementation(files(createJarFile))
    } else {
        modImplementation("com.simibubi.create:create-fabric-${"minecraft_version"()}:${"create_fabric_version"()}")
    }
    modImplementation("net.createmod.ponder:Ponder-Fabric-${"minecraft_version"()}:${"ponder_version"()}")
    modImplementation("dev.engine-room.flywheel:flywheel-fabric-${"minecraft_version"()}:${"flywheel_version"()}")
    modImplementation("com.tterrag.registrate_fabric:Registrate:${"registrate_version"()}")
    modImplementation("fuzs.forgeconfigapiport:forgeconfigapiport-fabric:${"forge_config_api_port_version"()}")
    implementation("com.electronwill.night-config:core:${"night_config_version"()}")
    implementation("com.electronwill.night-config:toml:${"night_config_version"()}")

    listOf(
        "accessors",
        "asm",
        "attributes",
        "base",
        "blocks",
        "brewing",
        "client_events",
        "common",
        "conditions",
        "config",
        "core",
        "data",
        "entity",
        "extensions",
        "fluids",
        "gui_utils",
        "item_abilities",
        "lazy_registration",
        "level_events",
        "mixin_extensions",
        "model_loader",
        "models",
        "obj_loader",
        "render_types",
        "tags",
    ).forEach { module ->
        modImplementation("io.github.fabricators_of_create.Porting-Lib:$module:3.1.0-beta.54+1.21.1")
    }
    modImplementation("io.github.fabricators_of_create.Porting-Lib:transfer:3.1.0-beta.65+1.21.1")

    compileOnly("com.google.code.findbugs:jsr305:3.0.2")

    modCompileOnly("de.maxhenkel.voicechat:voicechat-api:${"voicechat_api_version"()}")
    modCompileOnly("maven.modrinth:simple-voice-chat:fabric-${"voicechat_version"()}")

    modCompileOnly("dev.ryanhcode.sable:sable-common-${"minecraft_version"()}:${"sable_version"()}")
    modApi("dev.ryanhcode.sable-companion:sable-companion-common-${"minecraft_version"()}:${"sable_companion_version"()}")

    compileOnly(annotationProcessor("io.github.llamalad7:mixinextras-common:${"mixin_extras_version"()}")!!)
}

tasks.processResources {
    // must be part of primary mod to be findable
    exclude("resourcepacks/")

    // don't add development or to-do files into built jar
    exclude("**/*.bbmodel", "**/*.lnk", "**/*.xcf", "**/*.md", "**/*.txt", "**/*.blend", "**/*.blend1")
}

sourceSets.main {
    resources { // include generated resources in resources
        srcDir("src/generated/resources")
        exclude(".cache/**")
        exclude("assets/create/**")
    }
    blossom.javaSources {
        property("version", "mod_version"())
        property("gitCommit", rootProject.extra["gitHash"].toString())
        property("includeDevCommands", rootProject.extra["includeDevCommands"].toString())
    }
}

operator fun String.invoke(): String {
    return rootProject.ext[this] as? String
        ?: throw IllegalStateException("Property $this is not defined")
}
