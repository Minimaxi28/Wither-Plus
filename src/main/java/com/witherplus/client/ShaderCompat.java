package com.witherplus.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.lang.reflect.Method;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

public final class ShaderCompat {
    public static final ResourceLocation WHITE = new ResourceLocation("minecraft", "textures/misc/white.png");
    private static boolean checked;
    private static Object irisApi;
    private static Method isShaderPackInUse;

    private static final Function<ResourceLocation, RenderType> ADDITIVE = Util.memoize(t -> RenderType.create(
            "witherplus_shader_add",
            DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS,
            16384,
            false,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(StateAccess.emissiveShader())
                    .setTextureState(new RenderStateShard.TextureStateShard(t, false, false))
                    .setTransparencyState(StateAccess.lightningTransparency())
                    .setCullState(StateAccess.noCull())
                    .setLightmapState(StateAccess.lightmap())
                    .setOverlayState(StateAccess.overlay())
                    .setWriteMaskState(StateAccess.colorWrite())
                    .setDepthTestState(StateAccess.lequalDepthTest())
                    .setOutputState(StateAccess.particlesTarget())
                    .createCompositeState(false)));

    private static final Function<ResourceLocation, RenderType> TRANSLUCENT = Util.memoize(t -> RenderType.create(
            "witherplus_shader_alpha",
            DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS,
            16384,
            false,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(StateAccess.emissiveShader())
                    .setTextureState(new RenderStateShard.TextureStateShard(t, false, false))
                    .setTransparencyState(StateAccess.translucentTransparency())
                    .setCullState(StateAccess.noCull())
                    .setLightmapState(StateAccess.lightmap())
                    .setOverlayState(StateAccess.overlay())
                    .setWriteMaskState(StateAccess.colorWrite())
                    .setDepthTestState(StateAccess.lequalDepthTest())
                    .setOutputState(StateAccess.particlesTarget())
                    .createCompositeState(false)));

    private static final Function<ResourceLocation, RenderType> SOLID = Util.memoize(t -> RenderType.create(
            "witherplus_shader_solid",
            DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS,
            16384,
            true,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(StateAccess.emissiveShader())
                    .setTextureState(new RenderStateShard.TextureStateShard(t, false, false))
                    .setTransparencyState(StateAccess.noTransparency())
                    .setCullState(StateAccess.noCull())
                    .setLightmapState(StateAccess.lightmap())
                    .setOverlayState(StateAccess.overlay())
                    .setWriteMaskState(StateAccess.colorDepthWrite())
                    .setDepthTestState(StateAccess.lequalDepthTest())
                    .setOutputState(StateAccess.particlesTarget())
                    .createCompositeState(false)));

    private ShaderCompat() {
    }

    public static boolean active() {
        if (!checked) {
            checked = true;
            try {
                Class<?> apiClass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                irisApi = apiClass.getMethod("getInstance").invoke(null);
                isShaderPackInUse = apiClass.getMethod("isShaderPackInUse");
            } catch (Throwable ignored) {
                irisApi = null;
                isShaderPackInUse = null;
            }
        }
        if (irisApi == null || isShaderPackInUse == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(isShaderPackInUse.invoke(irisApi));
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static RenderType additive(ResourceLocation texture) {
        return ADDITIVE.apply(texture);
    }

    public static RenderType translucent(ResourceLocation texture) {
        return TRANSLUCENT.apply(texture);
    }

    public static RenderType solid(ResourceLocation texture) {
        return SOLID.apply(texture);
    }

    private static final class StateAccess extends RenderStateShard {
        private StateAccess() {
            super("witherplus_shader_state", () -> {
            }, () -> {
            });
        }

        private static ShaderStateShard emissiveShader() {
            return RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER;
        }

        private static TransparencyStateShard lightningTransparency() {
            return LIGHTNING_TRANSPARENCY;
        }

        private static TransparencyStateShard translucentTransparency() {
            return TRANSLUCENT_TRANSPARENCY;
        }

        private static TransparencyStateShard noTransparency() {
            return NO_TRANSPARENCY;
        }

        private static CullStateShard noCull() {
            return NO_CULL;
        }

        private static LightmapStateShard lightmap() {
            return LIGHTMAP;
        }

        private static OverlayStateShard overlay() {
            return OVERLAY;
        }

        private static WriteMaskStateShard colorWrite() {
            return COLOR_WRITE;
        }

        private static WriteMaskStateShard colorDepthWrite() {
            return COLOR_DEPTH_WRITE;
        }

        private static DepthTestStateShard lequalDepthTest() {
            return LEQUAL_DEPTH_TEST;
        }

        private static OutputStateShard particlesTarget() {
            return PARTICLES_TARGET;
        }
    }
}
