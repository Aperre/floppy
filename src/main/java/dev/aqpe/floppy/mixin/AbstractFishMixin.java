package dev.aqpe.floppy.mixin;

import dev.aqpe.floppy.WaterSearch;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {
        "net.minecraft.world.entity.animal.AbstractFish",
        "net.minecraft.world.entity.animal.fish.AbstractFish"
}, remap = false)
public abstract class AbstractFishMixin {
    // Vanilla has chosen the jump velocity but has not moved the fish yet.
    // The owner of the call moved packages in 1.21.11.
    @Inject(method = "aiStep()V", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/AbstractFish;setOnGround(Z)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/fish/AbstractFish;setOnGround(Z)V")
    }, require = 1, allow = 1)
    private void floppy$steer(CallbackInfo ci) {
        Entity fish = (Entity) (Object) this;
        Level level = fish.level();
        if (level.isClientSide()) return;

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        WaterSearch.steer(fish.getX(), fish.getY(), fish.getZ(),
                (x, y, z) -> level.hasChunk(x >> 4, z >> 4)
                        && level.getBlockState(pos.set(x, y, z)).getBlock() == Blocks.WATER,
                (dx, dz) -> fish.setDeltaMovement(dx, fish.getDeltaMovement().y, dz));
    }
}
