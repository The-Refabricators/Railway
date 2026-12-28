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

package com.railwayteam.railways.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.railwayteam.railways.compat.tracks.TrackCompatUtils;
import com.tterrag.registrate.providers.loot.RegistrateBlockLootTables;

import net.minecraft.world.level.block.Block;

/**
 * Compat track loot tables are emitted by CompatTrackLootProvider with Fabric
 * mod-loaded conditions instead of Registrate's unconditional default table.
 */
@Mixin(value = RegistrateBlockLootTables.class, remap = false)
public abstract class RegistrateBlockLootTablesMixin {
    @Inject(method = "dropSelf", at = @At("HEAD"), cancellable = true, remap = true)
    private void railways$skipCompatTrackDropSelf(Block block, CallbackInfo ci) {
        if (TrackCompatUtils.isCompatTrackBlock(block))
            ci.cancel();
    }
}
