package com.metallurgia.mixin.client;

import com.metallurgia.client.ShaderDefaults;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Right before Iris loads a shader pack (at start, when one is picked in its menu, on reload), a Complementary pack
 * gets the options the mod's reflection maps need. Without Iris this mixin is simply skipped.
 */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.Iris", remap = false)
public abstract class IrisPackLoadMixin {
    @Inject(method = "loadExternalShaderpack", at = @At("HEAD"), remap = false, require = 0)
    private static void metallurgia$labPbr(String name, CallbackInfoReturnable<Boolean> cir) {
        ShaderDefaults.prepare(name);
    }
}
