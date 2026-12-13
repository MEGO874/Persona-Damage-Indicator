package dev.persona.render;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

final class SightLine extends ClipContext {
    private SightLine(Vec3 eye, Vec3 target, Entity viewer) {
        super(eye, target, Block.VISUAL, Fluid.NONE, viewer);
    }
    @Override
    public VoxelShape getBlockShape(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.LEAVES) ? Shapes.empty() : super.getBlockShape(state, level, pos);
    }
    static boolean clear(BlockGetter level, Vec3 eye, Vec3 target, Entity viewer) {
        return level.clip(new SightLine(eye,target,viewer)).getType() == HitResult.Type.MISS;
    }
}
