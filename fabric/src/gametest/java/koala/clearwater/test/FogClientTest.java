package koala.clearwater.test;

import koala.clearwater.ClearWaterConfig.*;
import koala.clearwater.FogShape;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.world.level.material.FogType;

public class FogClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext sp = context.worldBuilder().create()) {
            sp.getServer().runCommand("gamemode creative @p");
            sp.getServer().runCommand("time set noon");
            sp.getServer().runCommand("weather clear");
            sp.getServer().runCommand("forceload add -16 -16 80 128");
            sp.getServer().runCommand("tp @p 0 80 0");
            sp.getServer().waitFor(server -> server.overworld().hasChunk(5, 7) && server.overworld().hasChunk(-1, -1));
            sp.getServer().runCommand("fillbiome -8 70 -8 8 74 120 minecraft:plains");
            sp.getServer().runCommand("fill -8 70 -8 8 70 120 minecraft:sea_lantern");
            sp.getServer().runCommand("fill -8 71 -8 8 78 120 minecraft:water");
            for (int z = 8; z <= 112; z += 8) {
                sp.getServer().runCommand("fill -2 71 " + z + " -2 75 " + z + " minecraft:gold_block");
                sp.getServer().runCommand("fill 2 71 " + z + " 2 75 " + z + " minecraft:gold_block");
                sp.getServer().runCommand("fill -2 75 " + z + " 2 75 " + z + " minecraft:gold_block");
            }
            sp.getServer().runCommand("tp @p 0 71 0 0 0");
            sp.getConnection().waitForChunksRender();
            context.waitFor(mc -> mc.gameRenderer.mainCamera().getFogType() == FogType.WATER);
            context.runOnClient(mc -> { WaterConfig.fadeInWater = false; });
            context.waitTicks(5);
            check(context, FogType.WATER, -8, 250, FogShape.CYLINDER, "water configured");
            context.takeScreenshot("water-clear");
            context.runOnClient(mc -> WaterConfig.fogShapeWater = FogShape.SPHERE);
            context.waitTicks(3);
            check(context, FogType.WATER, -8, 250, FogShape.SPHERE, "water sphere");
            context.runOnClient(mc -> { WaterConfig.fogNearPlaneWater = 4; WaterConfig.fogFarPlaneWater = 180; });
            context.waitTicks(3);
            check(context, FogType.WATER, 4, 180, FogShape.SPHERE, "water custom distances");
            context.runOnClient(mc -> { WaterConfig.fogNearPlaneWater = -8; WaterConfig.fogFarPlaneWater = 250;
                WaterConfig.fadeInWater = true; });
            context.waitTicks(3);
            context.runOnClient(mc -> {
                FogData fog = mc.gameRenderer.gameRenderState().levelRenderState.cameraRenderState.fogData;
                near(fog.environmentalEnd, 250 * Math.max(0.25f, mc.player.getWaterVision()), "water fade");
            });
            context.runOnClient(mc -> WaterConfig.enableWater = false);
            context.waitTicks(3);
            context.runOnClient(mc -> {
                FogData fog = mc.gameRenderer.gameRenderState().levelRenderState.cameraRenderState.fogData;
                near(fog.environmentalStart, -8, "vanilla water start");
                near(fog.environmentalEnd, 96 * Math.max(0.25f, mc.player.getWaterVision()), "vanilla water end");
            });
            context.takeScreenshot("water-vanilla");
            context.runOnClient(mc -> { WaterConfig.enableWater = true; WaterConfig.fadeInWater = true;
                WaterConfig.fogNearPlaneWater = -8; WaterConfig.fogFarPlaneWater = 96; });
            context.waitTicks(3);
            float vanillaWaterEnd = context.computeOnClient(mc -> 96 * Math.max(0.25f, mc.player.getWaterVision()));
            check(context, FogType.WATER, -8, vanillaWaterEnd, FogShape.SPHERE, "water vanilla setting");
            context.takeScreenshot("water-vanilla-setting");
            context.runOnClient(mc -> { WaterConfig.fogFarPlaneWater = 250; WaterConfig.fadeInWater = true;
                WaterConfig.fogShapeWater = FogShape.CYLINDER; WaterConfig.fadeInWater = false; });
            sp.getServer().runCommand("fillbiome -8 70 -8 8 74 120 minecraft:swamp");
            context.waitFor(mc -> mc.level.getBiome(mc.player.blockPosition()).is(net.minecraft.world.level.biome.Biomes.SWAMP));
            context.waitTicks(3);
            check(context, FogType.WATER, -8, 212.5f, FogShape.CYLINDER, "swamp multiplier");
            context.runOnClient(mc -> WaterConfig.closerFogBiomeTag = false);
            context.waitTicks(3);
            check(context, FogType.WATER, -8, 250, FogShape.CYLINDER, "swamp toggle disabled");
            context.runOnClient(mc -> { WaterConfig.closerFogBiomeTag = true; WaterConfig.fadeInWater = true; });
            sp.getServer().runCommand("fill 32 70 -8 48 70 120 minecraft:sea_lantern");
            sp.getServer().runCommand("fill 32 71 -8 48 78 120 minecraft:lava");
            sp.getServer().runCommand("effect give @p minecraft:fire_resistance infinite");
            sp.getServer().runCommand("tp @p 40 71 0 0 0");
            context.waitFor(mc -> mc.gameRenderer.mainCamera().getFogType() == FogType.LAVA);
            context.waitTicks(5);
            check(context, FogType.LAVA, 0, 10, FogShape.SPHERE, "lava configured");
            context.takeScreenshot("lava-clear");
            context.runOnClient(mc -> { LavaConfig.fogNearPlaneLava = 1.5f; LavaConfig.fogFarPlaneLava = 20;
                LavaConfig.fogShapeLava = FogShape.CYLINDER; });
            context.waitTicks(3);
            check(context, FogType.LAVA, 1.5f, 20, FogShape.CYLINDER, "lava custom cylinder");
            context.runOnClient(mc -> { LavaConfig.fogNearPlaneLava = 0; LavaConfig.fogFarPlaneLava = 10;
                LavaConfig.fogShapeLava = FogShape.SPHERE; });
            context.runOnClient(mc -> LavaConfig.enableLava = false);
            context.waitTicks(3);
            check(context, FogType.LAVA, 0, 5, FogShape.SPHERE, "vanilla lava fire resistance");
            context.runOnClient(mc -> LavaConfig.enableLava = true);
            sp.getServer().runCommand("fill 64 70 -8 80 70 120 minecraft:sea_lantern");
            sp.getServer().runCommand("fill 64 71 -8 80 78 120 minecraft:powder_snow");
            sp.getServer().runCommand("tp @p 72 71 0 0 0");
            context.waitFor(mc -> mc.gameRenderer.mainCamera().getFogType() == FogType.POWDER_SNOW);
            context.waitTicks(5);
            check(context, FogType.POWDER_SNOW, 0, 6, FogShape.SPHERE, "snow configured");
            context.takeScreenshot("snow-clear");
            context.runOnClient(mc -> { PowderedSnowConfig.fogNearPlaneSnow = 3; PowderedSnowConfig.fogFarPlaneSnow = 15;
                PowderedSnowConfig.fogShapeSnow = FogShape.CYLINDER; });
            context.waitTicks(3);
            check(context, FogType.POWDER_SNOW, 3, 15, FogShape.CYLINDER, "snow custom cylinder");
            context.runOnClient(mc -> { PowderedSnowConfig.fogNearPlaneSnow = 0; PowderedSnowConfig.fogFarPlaneSnow = 6;
                PowderedSnowConfig.fogShapeSnow = FogShape.SPHERE; });
            context.runOnClient(mc -> PowderedSnowConfig.enablePowderedSnow = false);
            context.waitTicks(3);
            check(context, FogType.POWDER_SNOW, 0, 2, FogShape.SPHERE, "vanilla snow");
            context.runOnClient(mc -> PowderedSnowConfig.enablePowderedSnow = true);
        }
    }

    private static void check(ClientGameTestContext context, FogType type, float start, float end, FogShape shape, String name) {
        context.runOnClient(mc -> {
            if (mc.gameRenderer.mainCamera().getFogType() != type) throw new AssertionError(name + " camera environment");
            FogData fog = mc.gameRenderer.gameRenderState().levelRenderState.cameraRenderState.fogData;
            near(shape == FogShape.SPHERE ? fog.environmentalStart : fog.renderDistanceStart, start, name + " start");
            near(shape == FogShape.SPHERE ? fog.environmentalEnd : fog.renderDistanceEnd, end, name + " end");
            if (shape == FogShape.CYLINDER) {
                near(fog.environmentalStart, Float.MAX_VALUE, name + " spherical fog disabled start");
                near(fog.environmentalEnd, Float.MAX_VALUE, name + " spherical fog disabled end");
            }
            near(fog.skyEnd, end, name + " sky");
            near(fog.cloudEnd, end, name + " clouds");
            System.out.println("CLEARWATER PASS " + name + " start=" + start + " end=" + end);
        });
    }

    private static void near(float actual, float expected, String name) {
        if (!Float.isFinite(actual) || Math.abs(actual - expected) > 0.1f) throw new AssertionError(name + ": expected " + expected + ", got " + actual);
    }
}
