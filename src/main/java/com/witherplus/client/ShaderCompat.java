package com.witherplus.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.hp.hpslib.render.vfx.HpsShaderCompat;

// 光影包兼容与安全渲染类型入口：开光影时走粒子着色器（gbuffers_textured_lit），避免 spidereyes 通道丢色变白。
public final class ShaderCompat extends RenderType {
    public static final ResourceLocation WHITE = HpsShaderCompat.WHITE_TEXTURE;
    private static final ShaderStateShard PARTICLE_VFX_SHADER = new ShaderStateShard(GameRenderer::getParticleShader);

    private static final Function<ResourceLocation, RenderType> ADDITIVE = Util.memoize(t -> create(
            "witherplus_shader_additive", DefaultVertexFormat.PARTICLE, VertexFormat.Mode.QUADS, 8192, false, true,
            CompositeState.builder()
                    .setShaderState(PARTICLE_VFX_SHADER)
                    .setTextureState(new TextureStateShard(t, false, false))
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setLightmapState(LIGHTMAP)
                    .setWriteMaskState(COLOR_WRITE)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setOutputState(PARTICLES_TARGET)
                    .createCompositeState(false)));

    private static final Function<ResourceLocation, RenderType> TRANSLUCENT = Util.memoize(t -> create(
            "witherplus_shader_translucent", DefaultVertexFormat.PARTICLE, VertexFormat.Mode.QUADS, 8192, false, true,
            CompositeState.builder()
                    .setShaderState(PARTICLE_VFX_SHADER)
                    .setTextureState(new TextureStateShard(t, false, false))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setLightmapState(LIGHTMAP)
                    .setWriteMaskState(COLOR_WRITE)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setOutputState(PARTICLES_TARGET)
                    .createCompositeState(false)));

    private static final Function<ResourceLocation, RenderType> SOLID = Util.memoize(t -> create(
            "witherplus_shader_solid", DefaultVertexFormat.PARTICLE, VertexFormat.Mode.QUADS, 8192, true, false,
            CompositeState.builder()
                    .setShaderState(PARTICLE_VFX_SHADER)
                    .setTextureState(new TextureStateShard(t, false, false))
                    .setTransparencyState(NO_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setLightmapState(LIGHTMAP)
                    .setWriteMaskState(COLOR_DEPTH_WRITE)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setOutputState(PARTICLES_TARGET)
                    .createCompositeState(false)));

    private ShaderCompat() {
        super("", DefaultVertexFormat.PARTICLE, VertexFormat.Mode.QUADS, 256, false, false, () -> {}, () -> {});
    }

    public static boolean active() {
        return HpsShaderCompat.isShaderPackActive();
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
}
