package com.paulo9z2.chamado_do_mar.client.config;

import com.paulo9z2.chamado_do_mar.ChamadoDoMar;
import com.paulo9z2.chamado_do_mar.config.ChamadoDoMarConfig;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin.Context;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier.AfterBakeItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class MLItemModelToggle implements ModelLoadingPlugin {
   private static final Identifier TRIDENT_DEFINITION = Identifier.fromNamespaceAndPath("minecraft", "trident");
   private static final Identifier VANILLA_DEFINITION = Identifier.fromNamespaceAndPath("chamado_do_mar", "trident_vanilla");
   private static final Identifier MJOLNIR_DEFINITION = Identifier.fromNamespaceAndPath("chamado_do_mar", "trident_mjolnir");
   private static final Identifier STORMBREAKER_DEFINITION = Identifier.fromNamespaceAndPath("chamado_do_mar", "trident_stormbreaker");
   private static final Identifier PERCY_DEFINITION = Identifier.fromNamespaceAndPath("chamado_do_mar", "trident_percy");
   private static boolean fallbackWarned = false;

   public void initialize(Context pluginContext) {
      pluginContext.modifyItemModelAfterBake()
         .register(
            (AfterBakeItem)(original, context) -> !TRIDENT_DEFINITION.equals(context.itemId()) ? original : new MLItemModelToggle.ToggleItemModel(original)
         );
   }

   private static final class ToggleItemModel implements ItemModel {
      private final ItemModel poseidon;

      private ToggleItemModel(ItemModel poseidon) {
         this.poseidon = poseidon;
      }

      public void update(
         ItemStackRenderState state,
         ItemStack stack,
         ItemModelResolver resolver,
         ItemDisplayContext displayContext,
         ClientLevel level,
         ItemOwner owner,
         int seed
      ) {
         ItemModel resolved = switch (ChamadoDoMarConfig.tridentModelStyle()) {
            case POSEIDON -> this.poseidon;
            case MJOLNIR -> resolve(MLItemModelToggle.MJOLNIR_DEFINITION);
            case STORMBREAKER -> resolve(MLItemModelToggle.STORMBREAKER_DEFINITION);
            case PERCY -> resolve(MLItemModelToggle.PERCY_DEFINITION);
            case VANILLA -> resolve(MLItemModelToggle.VANILLA_DEFINITION);
         };
         ItemModel chosen = resolved != null ? resolved : this.poseidon;
         chosen.update(state, stack, resolver, displayContext, level, owner, seed);
      }

      private static ItemModel resolve(Identifier definition) {
         try {
            return Minecraft.getInstance().getModelManager().getItemModel(definition);
         } catch (Throwable t) {
            if (!MLItemModelToggle.fallbackWarned) {
               MLItemModelToggle.fallbackWarned = true;
               ChamadoDoMar.LOGGER.warn("[model] definicao {} indisponivel — mantendo o modelo Poseidon", definition, t);
            }

            return null;
         }
      }
   }
}
