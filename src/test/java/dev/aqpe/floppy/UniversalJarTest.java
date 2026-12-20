package dev.aqpe.floppy;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.util.Annotations;

import java.io.IOException;
import java.util.List;
import java.util.jar.JarFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class UniversalJarTest {
    @Test
    void shipsBothRuntimeNamespaces() throws IOException {
        try (JarFile jar = new JarFile(System.getProperty("floppy.jar"))) {
            assertEquals("floppy.mixins.json", jar.getManifest().getMainAttributes().getValue("MixinConfigs"));
            for (String path : List.of("floppy.mixins.json", "fabric.mod.json", "plugin.yml",
                    "META-INF/mods.toml", "META-INF/neoforge.mods.toml", "dev/aqpe/floppy/FloppyPlugin.class")) {
                assertNotNull(jar.getEntry(path), path);
            }

            checkFish(readMixin(jar, "AbstractFishMixin"), "aiStep()V",
                    "net.minecraft.world.entity.animal.AbstractFish",
                    "net.minecraft.world.entity.animal.fish.AbstractFish");
            checkFish(readMixin(jar, "intermediary/IntermediaryFishMixin"), "method_6007()V",
                    "net.minecraft.class_1422");

            ClassNode accessor = readMixin(jar, "intermediary/EntityLevelAccessor");
            assertEquals(List.of("net.minecraft.class_1297"), targets(accessor));
            var getter = accessor.methods.get(0);
            assertEquals("()Lnet/minecraft/class_1937;", getter.desc);
            assertEquals("field_6002", Annotations.getValue(Annotations.getVisible(getter, Accessor.class)));
        }
    }

    private static ClassNode readMixin(JarFile jar, String name) throws IOException {
        var entry = jar.getJarEntry("dev/aqpe/floppy/mixin/" + name + ".class");
        assertNotNull(entry, name);
        var node = new ClassNode();
        try (var stream = jar.getInputStream(entry)) {
            new ClassReader(stream).accept(node, ClassReader.SKIP_CODE);
        }
        return node;
    }

    private static List<String> targets(ClassNode mixin) {
        List<String> names = Annotations.getValue(Annotations.getInvisible(mixin, Mixin.class), "targets");
        return names.stream().map(name -> name.replace('/', '.')).toList();
    }

    private static void checkFish(ClassNode mixin, String method, String... classes) {
        assertEquals(List.of(classes), targets(mixin));
        var handler = mixin.methods.stream().filter(m -> m.name.equals("floppy$steer")).findFirst().orElseThrow();
        var inject = Annotations.getVisible(handler, Inject.class);
        assertEquals(List.of(method), Annotations.getValue(inject, "method"));
        List<AnnotationNode> at = Annotations.getValue(inject, "at");
        assertEquals("TAIL", Annotations.getValue(at.get(0)));
    }
}
