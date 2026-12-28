/*
 * Steam 'n' Rails
 * Copyright (c) 2025-2026 The Railways Team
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

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.BezierConnection.SegmentAngles;
import com.simibubi.create.content.trains.track.TrackRenderer;

import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

@Mixin(value = BezierConnection.class, remap = false)
public class MixinSegmentAngles {
    @Unique
    private SegmentAngles[] railways$bakedMonorailSegments;

    @ModifyExpressionValue(
        method = "getBakedSegments",
        at = @At(value = "CONSTANT", args = "doubleValue=0.9649999737739563"),
        remap = false
    )
    private double railways$modifyRailWidth(double original) {
        BezierConnection bc = (BezierConnection) (Object) this;
        if (bc.getMaterial().trackType == CRTrackMaterials.CRTrackType.WIDE_GAUGE) {
            return original + 0.5;
        } else if (bc.getMaterial().trackType == CRTrackMaterials.CRTrackType.NARROW_GAUGE) {
            return original - (7 / 16D);
        }
        return original;
    }

    @Inject(method = "getBakedSegments", at = @At("HEAD"), cancellable = true, remap = false)
    private void railways$bakeMonorailSegments(CallbackInfoReturnable<SegmentAngles[]> cir) {
        BezierConnection bc = (BezierConnection) (Object) this;
        if (bc.getMaterial().trackType != CRTrackMaterials.CRTrackType.MONORAIL)
            return;

        if (railways$bakedMonorailSegments != null) {
            cir.setReturnValue(railways$bakedMonorailSegments);
            return;
        }

        int segmentCount = bc.getSegmentCount();
        SegmentAngles[] baked = new SegmentAngles[segmentCount + 1];
        Couple<Vec3> previousOffsets = null;

        for (BezierConnection.Segment segment : bc) {
            int i = segment.index;
            boolean end = i == 0 || i == segmentCount;

            Vec3 mainGirder = segment.position;
            Vec3 upNormal = segment.derivative.normalize()
                .cross(segment.normal);
            Vec3 firstGirderOffset = upNormal.scale(8 / 16f);
            Vec3 secondGirderOffset = upNormal.scale(-10 / 16f);
            Vec3 mainTop = segment.position
                .add(firstGirderOffset);
            Vec3 mainBottom = mainTop.add(secondGirderOffset);

            Couple<Vec3> offsets = Couple.create(mainTop, mainBottom);

            if (previousOffsets == null) {
                previousOffsets = offsets;
                continue;
            }

            SegmentAngles angles = baked[i] = new SegmentAngles();
            angles.lightPosition = BlockPos.containing(mainGirder);
            angles.railTransforms = Couple.create(null, null);
            float scale = end ? 2.3f : 2.2f;

            // Middle
            Vec3 currentBeam = offsets.getFirst()
                .add(offsets.getSecond())
                .scale(.5);
            Vec3 previousBeam = previousOffsets.getFirst()
                .add(previousOffsets.getSecond())
                .scale(.5);
            Vec3 beamDiff = currentBeam.subtract(previousBeam);
            Vec3 beamAngles = TrackRenderer.getModelAngles(segment.normal, beamDiff);

            PoseStack poseStack = new PoseStack();
            TransformStack.of(poseStack)
                .translate(previousBeam)
                .rotateY((float) beamAngles.y)
                .rotateX((float) beamAngles.x)
                .rotateZ((float) beamAngles.z)
                .translate(0, 2 / 16f + (segment.index % 2 == 0 ? 1 : -1) / 2048f - 1 / 1024f, -1 / 32f);
            angles.tieTransform = poseStack.last();

            // Caps
            for (boolean top : Iterate.trueAndFalse) {
                Vec3 current = offsets.get(top);
                Vec3 previous = previousOffsets.get(top);
                Vec3 diff = current.subtract(previous);
                Vec3 capAngles = TrackRenderer.getModelAngles(segment.normal, diff);

                poseStack = new PoseStack();
                TransformStack.of(poseStack)
                    .translate(previous)
                    .rotateY((float) capAngles.y)
                    .rotateX((float) capAngles.x)
                    .rotateZ((float) capAngles.z)
                    .translate(0, 2 / 16f + (segment.index % 2 == 0 ? 1 : -1) / 2048f - 1 / 1024f, -1 / 32f)
                    .rotateZ(0)
                    .scale(1, 1, (float) diff.length() * scale);
                angles.railTransforms.set(top, poseStack.last());
            }

            previousOffsets = offsets;
        }

        railways$bakedMonorailSegments = baked;
        cir.setReturnValue(baked);
    }
}
