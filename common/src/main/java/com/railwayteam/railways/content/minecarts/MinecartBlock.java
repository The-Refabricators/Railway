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

package com.railwayteam.railways.content.minecarts;

import java.lang.reflect.Field;

import org.jetbrains.annotations.NotNull;

import com.simibubi.create.content.contraptions.minecart.capability.MinecartController;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public abstract class MinecartBlock extends AbstractMinecart {
    protected BlockState content;

    public MinecartBlock(EntityType<?> type, Level level, Block content) {
        super(type, level);
        this.content = content.defaultBlockState();
    }

    public MinecartBlock(EntityType<?> type, Level level, double x, double y, double z, Block content) {
        super(type, level, x, y, z);
        this.content = content.defaultBlockState();
    }

    @Override
    public BlockState getDisplayBlockState() {
        return content;
    }

    @Override
    protected @NotNull Item getDropItem() {
        return content.getBlock().asItem();
    }

    private static final Field RAILWAYS_CONTROLLER_FIELD;

    static {
        try {
            RAILWAYS_CONTROLLER_FIELD = AbstractMinecart.class.getDeclaredField("controller");
            RAILWAYS_CONTROLLER_FIELD.setAccessible(true);
        } catch (NoSuchFieldException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    @Override
    public MinecartController create$getController() {
        try {
            return (MinecartController) RAILWAYS_CONTROLLER_FIELD.get(this);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

  /*@Override
  public void destroy(DamageSource source) {
    super.destroy(source);
    if (!source.isExplosion() && this.level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
      this.spawnAtLocation(content.getBlock());
    }
  }*/
}
