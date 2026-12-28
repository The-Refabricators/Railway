/*
 * Steam 'n' Rails
 * Copyright (c) 2026 The Railways Team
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

package com.railwayteam.railways.base.data.fabric;

import java.util.concurrent.CompletableFuture;

import com.railwayteam.railways.compat.tracks.TrackCompatUtils;
import com.simibubi.create.content.trains.track.TrackMaterial;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.loot.FabricBlockLootTableGenerator;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Block;

public class CompatTrackLootProvider extends FabricBlockLootTableProvider {
    public CompatTrackLootProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generate() {
        FabricBlockLootTableGenerator generator = (FabricBlockLootTableGenerator) this;
        for (TrackMaterial material : TrackMaterial.ALL.values()) {
            Block block = material.getBlock();
            if (!TrackCompatUtils.isCompatTrackBlock(block))
                continue;

            generator.withConditions(ResourceConditions.allModsLoaded(material.id.getNamespace()))
                .dropSelf(block);
        }
    }

    @Override
    public String getName() {
        return "Steam 'n' Rails Compat Track Loot Tables";
    }
}
