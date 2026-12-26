package com.paulo9z2.chamado_do_mar.duck;

import net.minecraft.world.entity.Entity;

public interface ChamadoDoMarTrident {
   void manualLoyalty$recall();

   boolean manualLoyalty$isWaiting();

   void manualLoyalty$setSentinel(boolean var1);

   boolean manualLoyalty$isSentinel();

   boolean manualLoyalty$canEngageSentinel();

   void manualLoyalty$launchSentinelAttack(Entity var1);
}
