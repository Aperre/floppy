package dev.aqpe.floppy.mixin.intermediary;

import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

// Entity.level() changed intermediary names in 1.21.9. The underlying
// Entity.level field kept its name across all eleven 1.21.x releases.
@Pseudo
@Mixin(targets = "net.minecraft.world.entity.Entity")
public interface EntityLevelAccessor {
    @Accessor("level")
    Level floppy$getLevel();
}
