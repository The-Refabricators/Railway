/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2024 The Railways Team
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

architectury.fabric()

loom {
    val common = project(":common")
    accessWidenerPath = common.loom.accessWidenerPath

    runs {
        create("datagen") {
            client()

            name = "Minecraft Data"
            vmArg("-Dfabric-api.datagen")
            vmArg("-Dfabric-api.datagen.output-dir=${common.file("src/generated/resources")}")
            vmArg("-Dfabric-api.datagen.modid=railways")
            vmArg("-Dporting_lib.datagen.existing_resources=${common.file("src/main/resources")}")
            vmArg("-Dporting_lib.datagen.existing-mod=create")

            environmentVariable("DATAGEN", "TRUE")
        }
    }
}

dependencies {
    modImplementation("net.fabricmc:fabric-loader:${"fabric_loader_version"()}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${"fabric_api_version"()}")

    // Create Refabricated and its dependencies are added transitively
    modImplementation("com.simibubi.create:create-fabric-${"minecraft_version"()}:${"create_fabric_version"()}")

    modImplementation("net.createmod.ponder:Ponder-Fabric-${"minecraft_version"()}:${"ponder_version"()}")

    listOf(
        "accessors",
        "base",
        "blocks",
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

    // Fabric ASM (enum extension etc)
    modImplementation("com.github.Chocohead:Fabric-ASM:v2.3") {
        exclude (group = "net.fabricmc.fabric-api")
    }

    include("com.github.Chocohead:Fabric-ASM:v2.3")

    // Development QOL
    modLocalRuntime("com.terraformersmc:modmenu:${"modmenu_version"()}")

    modCompileOnly("dev.emi:emi-fabric:${"emi_version"()}:api") { isTransitive = false }
    modLocalRuntime("dev.emi:emi-fabric:${"emi_version"()}")

    // JEI is needed in dev runtime for EMI's Jemi integration and mixin audit
    modLocalRuntime("mezz.jei:jei-${"minecraft_version"()}-fabric:${"jei_version"()}")

    modCompileOnly("de.maxhenkel.voicechat:voicechat-api:${"voicechat_api_version"()}")

    modCompileOnly("dev.ryanhcode.sable:sable-common-${"minecraft_version"()}:${"sable_version"()}")
    modCompileOnly("dev.ryanhcode.sable-companion:sable-companion-common-${"minecraft_version"()}:${"sable_companion_version"()}")

    compileOnly(annotationProcessor("io.github.llamalad7:mixinextras-common:${"mixin_extras_version"()}")!!)!!
    implementation(include("io.github.llamalad7:mixinextras-fabric:${"mixin_extras_version"()}")!!)!!
}

operator fun String.invoke(): String {
    return rootProject.ext[this] as? String
        ?: throw IllegalStateException("Property $this is not defined")
}
