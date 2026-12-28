/*
 * Steam 'n' Rails
 * Copyright (c) 2025 The Railways Team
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

package com.railwayteam.railways.content.custom_bogeys.renderer.unified.impl;

import java.util.Arrays;
import java.util.List;

import org.jetbrains.annotations.NotNull;

import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ScrollHandle;
import com.simibubi.create.content.processing.burner.ScrollTransformedInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;

import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.LightShader;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.material.LightShaders;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.model.ModelUtil;
import dev.engine_room.flywheel.lib.model.baked.BakedModelBuilder;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.Affine;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.render.SpriteShiftEntry;

class VisualElementProvider implements ElementProvider<TransformedInstance> {
    @SuppressWarnings("unchecked")
    private static final Affine<TransformedInstance>[] EMPTY = new Affine[0];

    private static final RendererReloadCache<Key, Model> SMOOTH = new RendererReloadCache<>(VisualElementProvider::buildSmooth);

    private static Model buildSmooth(Key key) {
        return new BakedModelBuilder(key.partial.get())
            .materialFunc((renderType, aBoolean) -> {
                var material = ModelUtil.getMaterial(renderType, aBoolean);
                if (material == null) {
                    return null;
                }
                return SimpleMaterial.builderOf(material)
                    .light(key.light)
                    .cardinalLightingMode(key.cardinalLightingMode)
                    .build();
            })
            .build();
    }

    private static Model smoothLit(PartialModel model) {
        return SMOOTH.get(new Key(model, LightShaders.SMOOTH, CardinalLightingMode.ENTITY));
    }

    private record Key(PartialModel partial, LightShader light, CardinalLightingMode cardinalLightingMode) {}

    private VisualizationContext ctx;
    private final List<TransformedInstance> instances;

    VisualElementProvider(VisualizationContext ctx, List<TransformedInstance> instances) {
        this.ctx = ctx;
        this.instances = instances;
    }

    @Override
    public @NotNull Affine<TransformedInstance> create(@NotNull PartialModel model) {
        if (ctx == null) {
            throw new IllegalStateException("Cannot create elements after build");
        }

        TransformedInstance instance = ctx.instancerProvider()
            .instancer(InstanceTypes.TRANSFORMED, smoothLit(model))
            .createInstance();
        instances.add(instance);
        return instance;
    }

    @Override
    public @NotNull Affine<TransformedInstance> @NotNull [] create(@NotNull PartialModel model, int count) {
        if (ctx == null) {
            throw new IllegalStateException("Cannot create elements after build");
        }

        if (count == 0) {
            return EMPTY;
        }

        TransformedInstance[] result = new TransformedInstance[count];
        ctx.instancerProvider()
            .instancer(InstanceTypes.TRANSFORMED, smoothLit(model))
            .createInstances(result);
        instances.addAll(Arrays.asList(result));
        return result;
    }

    @Override
    public @NotNull Pair<Affine<TransformedInstance>, ScrollHandle> createScrolling(@NotNull PartialModel model, @NotNull SpriteShiftEntry shift) {
        if (ctx == null) {
            throw new IllegalStateException("Cannot create elements after build");
        }

        ScrollTransformedInstance result = ctx.instancerProvider()
            .instancer(AllInstanceTypes.SCROLLING_TRANSFORMED, smoothLit(model))
            .createInstance()
            .setSpriteShift(shift);
        instances.add(result);

        return Pair.of(result, new VisualScrollHandle(result));
    }

    @Override
    public void freeze() {
        ctx = null;
    }

    private record VisualScrollHandle(ScrollTransformedInstance instance) implements ScrollHandle {
        @Override
        public void scroll(float shiftV) {
            instance.offset(0, shiftV);
        }
    }
}
