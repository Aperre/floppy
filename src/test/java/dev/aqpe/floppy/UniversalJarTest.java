package dev.aqpe.floppy;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.util.Annotations;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.JarFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class UniversalJarTest {
    @Test
    void vanillaTakeoffIsBetweenTheJumpImpulseAndMovement() throws IOException {
        var fish = new ClassNode();
        new ClassReader("net.minecraft.world.entity.animal.AbstractFish").accept(fish, 0);
        var step = fish.methods.stream().filter(m -> m.name.equals("aiStep") && m.desc.equals("()V"))
                .findFirst().orElseThrow();

        List<String> calls = new ArrayList<>();
        for (var instruction : step.instructions) {
            if (instruction instanceof MethodInsnNode call
                    && (call.name.equals("setDeltaMovement") || call.name.equals("setOnGround")
                    || call.name.equals("aiStep"))) {
                calls.add(call.owner + "." + call.name + call.desc);
            }
        }
        assertEquals(List.of(
                fish.name + ".setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V",
                fish.name + ".setOnGround(Z)V",
                fish.superName + ".aiStep()V"), calls);
    }

    @Test
    void fabricLoadsOnBothDedicatedAndIntegratedServers() throws IOException {
        try (JarFile jar = new JarFile(System.getProperty("floppy.jar"));
             var reader = new InputStreamReader(jar.getInputStream(jar.getJarEntry("fabric.mod.json")),
                     StandardCharsets.UTF_8)) {
            var metadata = JsonParser.parseReader(reader).getAsJsonObject();
            assertEquals("*", metadata.get("environment").getAsString());
            assertEquals("floppy.mixins.json", metadata.getAsJsonArray("mixins").get(0).getAsString());
        }
    }

    @Test
    void shipsBothRuntimeNamespaces() throws IOException {
        try (JarFile jar = new JarFile(System.getProperty("floppy.jar"))) {
            assertEquals("floppy.mixins.json", jar.getManifest().getMainAttributes().getValue("MixinConfigs"));
            for (String path : List.of("floppy.mixins.json", "fabric.mod.json", "plugin.yml",
                    "META-INF/mods.toml", "META-INF/neoforge.mods.toml", "dev/aqpe/floppy/FloppyPlugin.class")) {
                assertNotNull(jar.getEntry(path), path);
            }

            checkFish(readMixin(jar, "AbstractFishMixin"), "aiStep()V", "setOnGround",
                    "net.minecraft.world.entity.animal.AbstractFish",
                    "net.minecraft.world.entity.animal.fish.AbstractFish");
            checkFish(readMixin(jar, "intermediary/IntermediaryFishMixin"), "method_6007()V", "method_24830",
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

    private static void checkFish(ClassNode mixin, String method, String takeoff, String... classes) {
        assertEquals(List.of(classes), targets(mixin));
        var handler = mixin.methods.stream().filter(m -> m.name.equals("floppy$steer")).findFirst().orElseThrow();
        var inject = Annotations.getVisible(handler, Inject.class);
        assertEquals(List.of(method), Annotations.getValue(inject, "method"));
        List<AnnotationNode> at = Annotations.getValue(inject, "at");
        assertEquals(classes.length, at.size());
        for (int i = 0; i < classes.length; i++) {
            assertEquals("INVOKE", Annotations.getValue(at.get(i)));
            assertEquals("L" + classes[i].replace('.', '/') + ";" + takeoff + "(Z)V",
                    Annotations.getValue(at.get(i), "target"));
        }
    }
}
