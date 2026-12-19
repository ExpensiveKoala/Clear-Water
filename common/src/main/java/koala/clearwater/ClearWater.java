package koala.clearwater;

import com.teamresourceful.resourcefulconfig.api.client.ResourcefulConfigScreen;
import com.teamresourceful.resourcefulconfig.api.loader.Configurator;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

public class ClearWater {
    public static final String MOD_ID = "clearwater";
    private static final TagKey<Biome> CLOSER_WATER_FOG = TagKey.create(
            Registries.BIOME, Identifier.withDefaultNamespace("has_closer_water_fog"));
    public static final Configurator CONFIGURATOR = new Configurator(MOD_ID);

    public static void init() {
        CONFIGURATOR.register(ClearWaterConfig.class);
    }

    public static Screen configScreen(Screen parent) {
        return ResourcefulConfigScreen.make(CONFIGURATOR, ClearWaterConfig.class).withParent(parent).build();
    }

    public static void handleFog(Camera camera, FogData fog) {
        float start;
        float end;
        FogShape shape;
        switch (camera.getFogType()) {
            case WATER -> {
                if (!ClearWaterConfig.WaterConfig.enableWater) return;
                if (camera.entity() instanceof LocalPlayer player
                        && (player.hasEffect(MobEffects.BLINDNESS) || player.hasEffect(MobEffects.DARKNESS))) return;
                float vision = camera.entity() instanceof LocalPlayer player && ClearWaterConfig.WaterConfig.fadeInWater
                        ? Math.max(0.25f, player.getWaterVision()) : 1.0f;
                start = ClearWaterConfig.WaterConfig.fogNearPlaneWater;
                end = Math.max(start, ClearWaterConfig.WaterConfig.fogFarPlaneWater * vision);
                var biome = camera.entity().level().getBiome(camera.entity().blockPosition());
                // Client-only installations cannot add tags to a dedicated server's registry.
                boolean hasTag = camera.entity().level().registryAccess().lookupOrThrow(Registries.BIOME)
                        .get(CLOSER_WATER_FOG).isPresent();
                boolean closerFog = hasTag ? biome.is(CLOSER_WATER_FOG)
                        : biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP);
                if (ClearWaterConfig.WaterConfig.closerFogBiomeTag && closerFog) end *= 0.85f;
                shape = ClearWaterConfig.WaterConfig.fogShapeWater;
            }
            case LAVA -> {
                if (!ClearWaterConfig.LavaConfig.enableLava) return;
                start = ClearWaterConfig.LavaConfig.fogNearPlaneLava;
                end = ClearWaterConfig.LavaConfig.fogFarPlaneLava;
                shape = ClearWaterConfig.LavaConfig.fogShapeLava;
            }
            case POWDER_SNOW -> {
                if (!ClearWaterConfig.PowderedSnowConfig.enablePowderedSnow) return;
                start = ClearWaterConfig.PowderedSnowConfig.fogNearPlaneSnow;
                end = ClearWaterConfig.PowderedSnowConfig.fogFarPlaneSnow;
                shape = ClearWaterConfig.PowderedSnowConfig.fogShapeSnow;
            }
            default -> { return; }
        }
        fog.skyEnd = end;
        fog.cloudEnd = end;
        if (shape == FogShape.CYLINDER) {
            // Environmental fog is spherical; render-distance fog is cylindrical in 26.4.
            fog.environmentalStart = Float.MAX_VALUE;
            fog.environmentalEnd = Float.MAX_VALUE;
            fog.renderDistanceStart = start;
            fog.renderDistanceEnd = end;
        } else {
            fog.environmentalStart = start;
            fog.environmentalEnd = end;
        }
    }
}
