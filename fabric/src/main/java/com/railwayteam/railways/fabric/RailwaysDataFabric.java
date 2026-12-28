/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2026 The Railways Team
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

package com.railwayteam.railways.fabric;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.RailwaysData;
import com.railwayteam.railways.base.data.fabric.CompatTrackLootProvider;
import com.railwayteam.railways.base.data.fabric.GeneratedEntriesProvider;
import com.railwayteam.railways.compat.Mods;

import io.github.fabricators_of_create.porting_lib.data.ExistingFileHelper;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.data.DataProvider;

import java.util.concurrent.CompletableFuture;

public class RailwaysDataFabric implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator gen) {
        // Ensure that all mods are present if they are needed for data gen
        for (Mods mod : Mods.values())
            mod.assertForDataGen();

        ExistingFileHelper helper = ExistingFileHelper.withResourcesFromArg();
        FabricDataGenerator.Pack pack = gen.createPack();
        RailwaysData.addRegistrateDataGenerators();
        Railways.registrate().setupDatagen(pack, helper);
        pack.addProvider(GeneratedEntriesProvider::new);
        pack.addProvider(CompatTrackLootProvider::new);
        for (var providerFactory : RailwaysData.PROVIDERS) {
            pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> {
                DataProvider provider = providerFactory.apply(output, registries);
                return provider;
            });
        }
    }

    @Override
    public void buildRegistry(RegistrySetBuilder builder) {
        GeneratedEntriesProvider.addBootstraps(builder);
    }
}
