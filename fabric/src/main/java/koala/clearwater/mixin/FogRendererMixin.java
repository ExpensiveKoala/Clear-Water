package koala.clearwater.mixin;

import koala.clearwater.ClearWater;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    @Inject(method = "setupFog", at = @At("RETURN"))
    private void clearwater_setupFog(Camera camera, int renderDistance, DeltaTracker deltaTracker,
            float darkenWorldAmount, ClientLevel level, boolean bossFog, CallbackInfoReturnable<FogData> cir) {
        ClearWater.handleFog(camera, cir.getReturnValue());
    }
}
