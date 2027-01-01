package com.timofey.supernatural;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SupernaturalMod.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(SupernaturalMod.DEAN.get(), c -> new Renderer(c, "dean", "steve"));
        event.registerEntityRenderer(SupernaturalMod.SAM.get(), c -> new Renderer(c, "sam", "kai"));
    }

    private static class Renderer extends HumanoidMobRenderer<HunterEntity, PlayerModel<HunterEntity>> {
        private final ResourceLocation own;
        private final ResourceLocation fallback;

        Renderer(EntityRendererProvider.Context context, String name, String vanilla) {
            super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
            own = new ResourceLocation(SupernaturalMod.ID, "textures/entity/" + name + ".png");
            fallback = new ResourceLocation("minecraft", "textures/entity/player/wide/" + vanilla + ".png");
        }

        // Если в моде лежит свой скин, берём его, иначе стандартный
        @Override
        public ResourceLocation getTextureLocation(HunterEntity entity) {
            return Minecraft.getInstance().getResourceManager().getResource(own).isPresent() ? own : fallback;
        }
    }
}
