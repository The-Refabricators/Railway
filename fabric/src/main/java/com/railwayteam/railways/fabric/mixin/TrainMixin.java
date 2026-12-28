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

package com.railwayteam.railways.fabric.mixin;

import java.util.function.Predicate;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.registry.CRTags;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.infrastructure.fabric.transfer.TransferUtil;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.ResourceAmount;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

@Mixin(Train.class)
public class TrainMixin {
    @SuppressWarnings("unchecked")
    @WrapOperation(method = "burnFuel", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/infrastructure/fabric/transfer/TransferUtil;extractMatching(Lnet/fabricmc/fabric/api/transfer/v1/storage/Storage;Ljava/util/function/Predicate;JLnet/fabricmc/fabric/api/transfer/v1/transaction/TransactionContext;)Lnet/fabricmc/fabric/api/transfer/v1/storage/base/ResourceAmount;"), remap = false)
    private static <T> ResourceAmount<T> railways$disableFuelConsumptionBasedOnTag(Storage<T> storage, Predicate<T> predicate,
                                                                                 long maxAmount, TransactionContext ctx,
                                                                                 Operation<ResourceAmount<T>> original) {
        Predicate<T> filtered = variant -> predicate.test(variant) && !(variant instanceof ItemVariant itemVariant
            && itemVariant.getItem().getDefaultInstance().is(CRTags.AllItemTags.NOT_TRAIN_FUEL.tag));
        return original.call(storage, filtered, maxAmount, ctx);
    }
}
