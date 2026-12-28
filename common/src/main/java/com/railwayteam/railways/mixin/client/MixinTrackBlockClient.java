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

package com.railwayteam.railways.mixin.client;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.content.custom_tracks.phantom.PhantomSpriteManager;
import com.railwayteam.railways.mixin_interfaces.IHasTrackCasing;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.railwayteam.railways.registry.CRTrackMaterials.CRTrackType;
import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.BezierTrackPointLocation;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackBlockEntity;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;
import com.simibubi.create.content.trains.track.TrackShape;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour.RenderedTrackOverlayType;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(value = TrackBlock.class)
public class MixinTrackBlockClient {
    @Inject(
        method = "prepareTrackOverlay",
        at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/trains/track/TrackRenderer;getModelAngles(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;", shift = At.Shift.BEFORE)
    )
    private void railways$shiftTrackOverlay(BlockGetter world, BlockPos pos, BlockState state, @Nullable BezierTrackPointLocation bezierPoint,
                                            AxisDirection direction, PoseStack ms, RenderedTrackOverlayType type,
                                            CallbackInfoReturnable<PartialModel> cir) {
        BezierConnection bc = null;
        if (bezierPoint != null && world.getBlockEntity(pos) instanceof TrackBlockEntity trackTE) {
            bc = trackTE.getConnections().get(bezierPoint.curveTarget());
        }

        if (bc != null) {
            IHasTrackCasing casingBc = (IHasTrackCasing) bc;
            if (bc.getMaterial().trackType == CRTrackType.MONORAIL) {
                ms.translate(0, 14 / 16f, 0);
                return;
            }
            if (casingBc.railways$getTrackCasing() != null) {
                if (bc.bePositions.getFirst().getY() == bc.bePositions.getSecond().getY()) {
                    ms.translate(0, 1 / 16f, 0);
                } else if (!casingBc.railways$isAlternate()) {
                    ms.translate(0, 4 / 16f, 0);
                }
            }
            return;
        }

        if (state.getBlock() instanceof TrackBlock trackBlock) {
            if (trackBlock.getMaterial().trackType == CRTrackType.MONORAIL) {
                ms.translate(0, 14 / 16f, 0);
                return;
            }
            if (world.getBlockEntity(pos) instanceof TrackBlockEntity trackTE) {
                IHasTrackCasing casingTE = (IHasTrackCasing) trackTE;
                TrackShape shape = state.getValue(TrackBlock.SHAPE);
                if (casingTE.railways$getTrackCasing() != null) {
                    CRBlockPartials.TrackCasingSpec spec = CRBlockPartials.TRACK_CASINGS.get(shape);
                    TrackType trackType = trackBlock.getMaterial().trackType;
                    if (spec != null)
                        ms.translate(
                            spec.getXShift(trackType),
                            (spec.getTopSurfacePixelHeight(trackType, casingTE.railways$isAlternate()) - 2) / 16f,
                            spec.getZShift(trackType)
                        );
                }
            }
        }
    }

    @Inject(method = "prepareTrackOverlay", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;floor(D)I"), cancellable = true)
    private void railways$skipInvisiblePhantoms(BlockGetter world, BlockPos pos, BlockState state, @Nullable BezierTrackPointLocation bezierPoint,
                                                AxisDirection direction, PoseStack ms, RenderedTrackOverlayType type,
                                                CallbackInfoReturnable<PartialModel> cir) {
        if (bezierPoint == null || !(world.getBlockEntity(pos) instanceof TrackBlockEntity trackTE))
            return;
        BezierConnection bc = trackTE.getConnections().get(bezierPoint.curveTarget());
        if (bc != null && bc.getMaterial() == CRTrackMaterials.PHANTOM && !PhantomSpriteManager.isVisible()) {
            ms.scale(0, 0, 0);
            cir.setReturnValue(null);
        }
    }
}
