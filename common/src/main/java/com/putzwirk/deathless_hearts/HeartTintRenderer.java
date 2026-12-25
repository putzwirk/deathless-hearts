package com.putzwirk.deathless_hearts;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.resources.Identifier;

public final class HeartTintRenderer {
    private static final Identifier PIPELINE_ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "pipeline/heart_tint");
    private static final Identifier SHADER_ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "core/heart_tint");
    private static final RenderPipeline PIPELINE = RenderPipeline.builder()
            .withLocation(PIPELINE_ID)
            .withVertexShader(SHADER_ID)
            .withFragmentShader(SHADER_ID)
            .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
            .withUniform("Projection", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .build();

    private HeartTintRenderer() {
    }

    public static RenderPipeline pipeline() {
        return PIPELINE;
    }
}
