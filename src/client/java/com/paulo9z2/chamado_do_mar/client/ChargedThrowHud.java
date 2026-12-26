package com.paulo9z2.chamado_do_mar.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class ChargedThrowHud {
   private static final int SEGMENTS = 4;
   private static final int SEGMENT_WIDTH = 10;
   private static final int SEGMENT_GAP = 2;
   private static final int BAR_HEIGHT = 2;
   private static final int PADDING = 2;
   private static final int TOTAL_WIDTH = SEGMENTS * SEGMENT_WIDTH + (SEGMENTS - 1) * SEGMENT_GAP;
   private static final int INK = 0xB80B1319;
   private static final int TRACK = 0x667A8C92;
   private static final int SEA_GLASS = 0xFF83BFC4;
   private static final int FOAM = 0xFFD9EEEF;

   private ChargedThrowHud() {
   }

   public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
      if (!ChamadoDoMarClient.isChargeHudVisible()) {
         return;
      }

      Minecraft client = Minecraft.getInstance();
      if (client.player == null || client.gui.screen() != null || client.gui.hud.isHidden()) {
         return;
      }

      double charge = ChamadoDoMarClient.getChargeProgress();
      int centerX = graphics.guiWidth() / 2;
      int centerY = graphics.guiHeight() / 2;
      int x0 = centerX - TOTAL_WIDTH / 2;
      int y0 = centerY + 12;

      graphics.fill(
         x0 - PADDING, y0 - PADDING, x0 + TOTAL_WIDTH + PADDING, y0 + BAR_HEIGHT + PADDING, INK
      );

      int activeColor = charge >= 1.0 ? FOAM : SEA_GLASS;
      for (int i = 0; i < SEGMENTS; i++) {
         int sx = x0 + i * (SEGMENT_WIDTH + SEGMENT_GAP);
         graphics.fill(sx, y0, sx + SEGMENT_WIDTH, y0 + BAR_HEIGHT, TRACK);

         double segStart = i / (double)SEGMENTS;
         double segEnd = (i + 1) / (double)SEGMENTS;
         double fillRatio = Math.clamp((charge - segStart) / (segEnd - segStart), 0.0, 1.0);
         if (fillRatio > 0.0) {
            int filledWidth = Math.max(1, (int)Math.round(SEGMENT_WIDTH * fillRatio));
            graphics.fill(sx, y0, sx + filledWidth, y0 + BAR_HEIGHT, activeColor);
         }
      }
   }
}
