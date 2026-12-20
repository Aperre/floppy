package dev.aqpe.floppy.mixin;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

public final class FishMixinPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String target, String mixin) {
        // In a Loom development run both adapters still have Mojang names.
        if (mixin.contains(".intermediary.") && !target.contains("class_")) return false;

        // Probe through the loader without defining the target before Mixin
        // transforms it. Only one naming scheme exists on a given server.
        try {
            MixinService.getService().getBytecodeProvider().getClassNode(target);
            return true;
        } catch (ClassNotFoundException absent) {
            return false;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void acceptTargets(Set<String> targets, Set<String> otherTargets) {
        boolean named = targets.stream().anyMatch(name -> name.endsWith(".AbstractFish"));
        boolean intermediary = targets.contains("net.minecraft.class_1422")
                && targets.contains("net.minecraft.class_1297");
        if (!named && !intermediary) {
            throw new IllegalStateException("Floppy could not locate the fish mixin targets: " + targets);
        }
    }

    @Override public void onLoad(String pkg) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public List<String> getMixins() { return List.of(); }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
