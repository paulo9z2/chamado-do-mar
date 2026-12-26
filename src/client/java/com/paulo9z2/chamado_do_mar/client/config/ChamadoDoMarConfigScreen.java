package com.paulo9z2.chamado_do_mar.client.config;

import com.paulo9z2.chamado_do_mar.client.ChamadoDoMarClient;
import com.paulo9z2.chamado_do_mar.config.ChamadoDoMarConfig;
import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.ListOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.DoubleSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;

public final class ChamadoDoMarConfigScreen {
   private ChamadoDoMarConfigScreen() {
   }

   public static Screen create(Screen parent) {
      ChamadoDoMarConfig cfg = ChamadoDoMarConfig.get();
      Option<Boolean> chunkLoading = toggle("chunkLoading", cfg.chunkLoading, () -> ChamadoDoMarConfig.get().chunkLoading, value -> {
         ChamadoDoMarConfig.get().chunkLoading = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Integer> chunkRadius = Option.<Integer>createBuilder()
         .name(Component.translatable("chamado_do_mar.config.chunkLoadRadius"))
         .description(desc("chamado_do_mar.config.chunkLoadRadius"))
         .binding(1, () -> ChamadoDoMarConfig.get().chunkLoadRadius, value -> {
            ChamadoDoMarConfig.get().chunkLoadRadius = value;
            ChamadoDoMarConfig.markDirty();
         })
         .controller(opt -> ((IntegerSliderControllerBuilder)IntegerSliderControllerBuilder.create(opt).range(0, 8)).step(1))
         .instant(true)
         .build();
      Option<Boolean> teleport = toggle("teleportWhenTooFar", cfg.teleportWhenTooFar, () -> ChamadoDoMarConfig.get().teleportWhenTooFar, value -> {
         ChamadoDoMarConfig.get().teleportWhenTooFar = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Double> maxDistance = Option.<Double>createBuilder()
         .name(Component.translatable("chamado_do_mar.config.maxLoadDistance"))
         .description(desc("chamado_do_mar.config.maxLoadDistance"))
         .binding(100.0, () -> ChamadoDoMarConfig.get().maxLoadDistance, value -> {
            ChamadoDoMarConfig.get().maxLoadDistance = value;
            ChamadoDoMarConfig.markDirty();
         })
         .controller(opt -> ((DoubleSliderControllerBuilder)DoubleSliderControllerBuilder.create(opt).range(16.0, 512.0)).step(4.0))
         .instant(true)
         .build();
      Option<Boolean> allWeather = toggle("allWeatherChanneling", cfg.allWeatherChanneling, () -> ChamadoDoMarConfig.get().allWeatherChanneling, value -> {
         ChamadoDoMarConfig.get().allWeatherChanneling = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Boolean> rodChanneling = toggle(
         "channelingOnLightningRod", cfg.channelingOnLightningRod, () -> ChamadoDoMarConfig.get().channelingOnLightningRod, value -> {
            ChamadoDoMarConfig.get().channelingOnLightningRod = value;
            ChamadoDoMarConfig.markDirty();
         }
      );
      chunkRadius.setAvailable(cfg.chunkLoading);
      chunkLoading.addListener((opt, value) -> chunkRadius.setAvailable(value));
      maxDistance.setAvailable(cfg.teleportWhenTooFar);
      teleport.addListener((opt, value) -> maxDistance.setAvailable(value));
      rodChanneling.setAvailable(cfg.allWeatherChanneling);
      allWeather.addListener((opt, value) -> rodChanneling.setAvailable(value));
      Option<Boolean> commandLightning = toggle("commandLightning", cfg.commandLightning, () -> ChamadoDoMarConfig.get().commandLightning, value -> {
         ChamadoDoMarConfig.get().commandLightning = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Integer> commandInterval = Option.<Integer>createBuilder()
         .name(Component.translatable("chamado_do_mar.config.commandLightningIntervalTicks"))
         .description(desc("chamado_do_mar.config.commandLightningIntervalTicks"))
         .binding(8, () -> ChamadoDoMarConfig.get().commandLightningIntervalTicks, value -> {
            ChamadoDoMarConfig.get().commandLightningIntervalTicks = value;
            ChamadoDoMarConfig.markDirty();
         })
         .controller(opt -> ((IntegerSliderControllerBuilder)IntegerSliderControllerBuilder.create(opt).range(2, 40)).step(1))
         .instant(true)
         .build();
      Option<Boolean> commandDamage = toggle("commandLightningDamage", cfg.commandLightningDamage, () -> ChamadoDoMarConfig.get().commandLightningDamage, value -> {
         ChamadoDoMarConfig.get().commandLightningDamage = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Boolean> lightningDestruction = toggle(
         "commandLightningDestruction", cfg.commandLightningDestruction, () -> ChamadoDoMarConfig.get().commandLightningDestruction, value -> {
            ChamadoDoMarConfig.get().commandLightningDestruction = value;
            ChamadoDoMarConfig.markDirty();
         }
      );
      Option<Integer> destructionRadius = Option.<Integer>createBuilder()
         .name(Component.translatable("chamado_do_mar.config.lightningDestructionRadius"))
         .description(desc("chamado_do_mar.config.lightningDestructionRadius"))
         .binding(2, () -> ChamadoDoMarConfig.get().lightningDestructionRadius, value -> {
            ChamadoDoMarConfig.get().lightningDestructionRadius = value;
            ChamadoDoMarConfig.markDirty();
         })
         .controller(opt -> ((IntegerSliderControllerBuilder)IntegerSliderControllerBuilder.create(opt).range(0, 4)).step(1))
         .instant(true)
         .build();
      Option<Boolean> crossDimRecall = toggle("crossDimensionalRecall", cfg.crossDimensionalRecall, () -> ChamadoDoMarConfig.get().crossDimensionalRecall, value -> {
         ChamadoDoMarConfig.get().crossDimensionalRecall = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Boolean> energyTrail = toggle("recallEnergyTrail", cfg.recallEnergyTrail, () -> ChamadoDoMarConfig.get().recallEnergyTrail, value -> {
         ChamadoDoMarConfig.get().recallEnergyTrail = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Boolean> recallLightning = toggle("recallLightning", cfg.recallLightning, () -> ChamadoDoMarConfig.get().recallLightning, value -> {
         ChamadoDoMarConfig.get().recallLightning = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Boolean> recallLightningDamage = toggle("recallLightningDamage", cfg.recallLightningDamage, () -> ChamadoDoMarConfig.get().recallLightningDamage, value -> {
         ChamadoDoMarConfig.get().recallLightningDamage = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Boolean> recallMicroArcs = toggle("recallMicroArcs", cfg.recallMicroArcs, () -> ChamadoDoMarConfig.get().recallMicroArcs, value -> {
         ChamadoDoMarConfig.get().recallMicroArcs = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Boolean> tridentBoost = toggle("tridentBoost", cfg.tridentBoost, () -> ChamadoDoMarConfig.get().tridentBoost, value -> {
         ChamadoDoMarConfig.get().tridentBoost = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Integer> boostMaxClicks = Option.<Integer>createBuilder()
         .name(Component.translatable("chamado_do_mar.config.boostMaxClicks"))
         .description(desc("chamado_do_mar.config.boostMaxClicks"))
         .binding(8, () -> ChamadoDoMarConfig.get().boostMaxClicks, value -> {
            ChamadoDoMarConfig.get().boostMaxClicks = value;
            ChamadoDoMarConfig.markDirty();
         })
         .controller(opt -> ((IntegerSliderControllerBuilder)IntegerSliderControllerBuilder.create(opt).range(1, 16)).step(1))
         .instant(true)
         .build();
      Option<Boolean> tridentSolidMode = toggle("tridentSolidMode", cfg.tridentSolidMode, () -> ChamadoDoMarConfig.get().tridentSolidMode, value -> {
         ChamadoDoMarConfig.get().tridentSolidMode = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Boolean> sentinelMode = toggle("sentinelMode", cfg.sentinelMode, () -> ChamadoDoMarConfig.get().sentinelMode, value -> {
         ChamadoDoMarConfig.get().sentinelMode = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Integer> sentinelRange = Option.<Integer>createBuilder()
         .name(Component.translatable("chamado_do_mar.config.sentinelRange"))
         .description(desc("chamado_do_mar.config.sentinelRange"))
         .binding(16, () -> ChamadoDoMarConfig.get().sentinelRange, value -> {
            ChamadoDoMarConfig.get().sentinelRange = value;
            ChamadoDoMarConfig.markDirty();
         })
         .controller(opt -> ((IntegerSliderControllerBuilder)IntegerSliderControllerBuilder.create(opt).range(4, 48)).step(1))
         .instant(true)
         .build();
      Option<Integer> sentinelInterval = Option.<Integer>createBuilder()
         .name(Component.translatable("chamado_do_mar.config.sentinelIntervalTicks"))
         .description(desc("chamado_do_mar.config.sentinelIntervalTicks"))
         .binding(40, () -> ChamadoDoMarConfig.get().sentinelIntervalTicks, value -> {
            ChamadoDoMarConfig.get().sentinelIntervalTicks = value;
            ChamadoDoMarConfig.markDirty();
         })
         .controller(opt -> ((IntegerSliderControllerBuilder)IntegerSliderControllerBuilder.create(opt).range(10, 200)).step(5))
         .instant(true)
         .build();
      Option<Boolean> sentinelLightning = toggle("sentinelLightning", cfg.sentinelLightning, () -> ChamadoDoMarConfig.get().sentinelLightning, value -> {
         ChamadoDoMarConfig.get().sentinelLightning = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Boolean> sentinelLightningDamage = toggle(
         "sentinelLightningDamage", cfg.sentinelLightningDamage, () -> ChamadoDoMarConfig.get().sentinelLightningDamage, value -> {
            ChamadoDoMarConfig.get().sentinelLightningDamage = value;
            ChamadoDoMarConfig.markDirty();
         }
      );
      Option<Boolean> lightningPlayerSafe = toggle(
         "lightningPlayerSafe", cfg.lightningPlayerSafe, () -> ChamadoDoMarConfig.get().lightningPlayerSafe, value -> {
            ChamadoDoMarConfig.get().lightningPlayerSafe = value;
            ChamadoDoMarConfig.markDirty();
         }
      );
      Option<ChamadoDoMarConfig.AutoKillMode> autoKill = Option.<ChamadoDoMarConfig.AutoKillMode>createBuilder()
         .name(Component.translatable("chamado_do_mar.config.autoKillMode"))
         .description(desc("chamado_do_mar.config.autoKillMode"))
         .binding(ChamadoDoMarConfig.AutoKillMode.DESLIGADO, () -> ChamadoDoMarConfig.get().autoKillMode, value -> {
            ChamadoDoMarConfig.get().autoKillMode = value;
            ChamadoDoMarConfig.markDirty();
         })
         .controller(opt -> EnumControllerBuilder.create(opt).enumClass(ChamadoDoMarConfig.AutoKillMode.class))
         .instant(true)
         .build();
      ListOption<String> autoKillFilter = ListOption.<String>createBuilder()
         .name(Component.translatable("chamado_do_mar.config.autoKillMobFilter"))
         .description(desc("chamado_do_mar.config.autoKillMobFilter"))
         .binding(new ArrayList<String>(), () -> ChamadoDoMarConfig.get().autoKillMobFilter, value -> {
            ChamadoDoMarConfig.get().autoKillMobFilter = value;
            ChamadoDoMarConfig.markDirty();
         })
         .controller(StringControllerBuilder::create)
         .initial("minecraft:zombie")
         .insertEntriesAtEnd(true)
         .maximumNumberOfEntries(32)
         .build();
      Option<Integer> autoKillInterval = Option.<Integer>createBuilder()
         .name(Component.translatable("chamado_do_mar.config.autoKillIntervalTicks"))
         .description(desc("chamado_do_mar.config.autoKillIntervalTicks"))
         .binding(10, () -> ChamadoDoMarConfig.get().autoKillIntervalTicks, value -> {
            ChamadoDoMarConfig.get().autoKillIntervalTicks = value;
            ChamadoDoMarConfig.markDirty();
         })
         .controller(opt -> ((IntegerSliderControllerBuilder)IntegerSliderControllerBuilder.create(opt).range(5, 40)).step(1))
         .instant(true)
         .build();
      Option<Boolean> returnOnKill = toggle("sentinelReturnOnKill", cfg.sentinelReturnOnKill, () -> ChamadoDoMarConfig.get().sentinelReturnOnKill, value -> {
         ChamadoDoMarConfig.get().sentinelReturnOnKill = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Boolean> anchorMode = toggle("sentinelAnchorMode", cfg.sentinelAnchorMode, () -> ChamadoDoMarConfig.get().sentinelAnchorMode, value -> {
         ChamadoDoMarConfig.get().sentinelAnchorMode = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Integer> anchorRadius = Option.<Integer>createBuilder()
         .name(Component.translatable("chamado_do_mar.config.sentinelAnchorRadius"))
         .description(desc("chamado_do_mar.config.sentinelAnchorRadius"))
         .binding(8, () -> ChamadoDoMarConfig.get().sentinelAnchorRadius, value -> {
            ChamadoDoMarConfig.get().sentinelAnchorRadius = value;
            ChamadoDoMarConfig.markDirty();
         })
         .controller(opt -> ((IntegerSliderControllerBuilder)IntegerSliderControllerBuilder.create(opt).range(4, 24)).step(1))
         .instant(true)
         .build();
      Option<Integer> maxChase = Option.<Integer>createBuilder()
         .name(Component.translatable("chamado_do_mar.config.sentinelMaxChaseBlocks"))
         .description(desc("chamado_do_mar.config.sentinelMaxChaseBlocks"))
         .binding(12, () -> ChamadoDoMarConfig.get().sentinelMaxChaseBlocks, value -> {
            ChamadoDoMarConfig.get().sentinelMaxChaseBlocks = value;
            ChamadoDoMarConfig.markDirty();
         })
         .controller(opt -> ((IntegerSliderControllerBuilder)IntegerSliderControllerBuilder.create(opt).range(8, 48)).step(2))
         .instant(true)
         .build();
      Option<Integer> maxSentinels = Option.<Integer>createBuilder()
         .name(Component.translatable("chamado_do_mar.config.maxSentinelsPerPlayer"))
         .description(desc("chamado_do_mar.config.maxSentinelsPerPlayer"))
         .binding(3, () -> ChamadoDoMarConfig.get().maxSentinelsPerPlayer, value -> {
            ChamadoDoMarConfig.get().maxSentinelsPerPlayer = value;
            ChamadoDoMarConfig.markDirty();
         })
         .controller(opt -> ((IntegerSliderControllerBuilder)IntegerSliderControllerBuilder.create(opt).range(1, 10)).step(1))
         .instant(true)
         .build();
      sentinelRange.setAvailable(cfg.sentinelMode);
      sentinelInterval.setAvailable(cfg.sentinelMode);
      sentinelLightning.setAvailable(cfg.sentinelMode);
      sentinelLightningDamage.setAvailable(cfg.sentinelMode && cfg.sentinelLightning);
      autoKill.setAvailable(cfg.sentinelMode);
      autoKillFilter.setAvailable(cfg.sentinelMode && cfg.autoKillMode == ChamadoDoMarConfig.AutoKillMode.MOBS_HOSTIS);
      autoKillInterval.setAvailable(cfg.sentinelMode && cfg.autoKillMode == ChamadoDoMarConfig.AutoKillMode.MOBS_HOSTIS);
      returnOnKill.setAvailable(cfg.sentinelMode);
      anchorMode.setAvailable(cfg.sentinelMode);
      anchorRadius.setAvailable(cfg.sentinelMode && cfg.sentinelAnchorMode);
      maxChase.setAvailable(cfg.sentinelMode && cfg.sentinelAnchorMode);
      maxSentinels.setAvailable(cfg.sentinelMode);
      sentinelMode.addListener((opt, value) -> {
         sentinelRange.setAvailable(value);
         sentinelInterval.setAvailable(value);
         sentinelLightning.setAvailable(value);
         sentinelLightningDamage.setAvailable(value && ChamadoDoMarConfig.get().sentinelLightning);
         autoKill.setAvailable(value);
         autoKillFilter.setAvailable(value && ChamadoDoMarConfig.get().autoKillMode == ChamadoDoMarConfig.AutoKillMode.MOBS_HOSTIS);
         autoKillInterval.setAvailable(value && ChamadoDoMarConfig.get().autoKillMode == ChamadoDoMarConfig.AutoKillMode.MOBS_HOSTIS);
         returnOnKill.setAvailable(value);
         anchorMode.setAvailable(value);
         anchorRadius.setAvailable(value && ChamadoDoMarConfig.get().sentinelAnchorMode);
         maxChase.setAvailable(value && ChamadoDoMarConfig.get().sentinelAnchorMode);
         maxSentinels.setAvailable(value);
      });
      autoKill.addListener((opt, value) -> {
         autoKillFilter.setAvailable(value == ChamadoDoMarConfig.AutoKillMode.MOBS_HOSTIS && ChamadoDoMarConfig.get().sentinelMode);
         autoKillInterval.setAvailable(value == ChamadoDoMarConfig.AutoKillMode.MOBS_HOSTIS && ChamadoDoMarConfig.get().sentinelMode);
      });
      anchorMode.addListener((opt, value) -> {
         anchorRadius.setAvailable(value && ChamadoDoMarConfig.get().sentinelMode);
         maxChase.setAvailable(value && ChamadoDoMarConfig.get().sentinelMode);
      });
      sentinelLightning.addListener((opt, value) -> sentinelLightningDamage.setAvailable(value && ChamadoDoMarConfig.get().sentinelMode));
      Option<Boolean> lightningDestructionPath = toggle(
         "commandLightningDestructionPath", cfg.commandLightningDestructionPath, () -> ChamadoDoMarConfig.get().commandLightningDestructionPath, value -> {
            ChamadoDoMarConfig.get().commandLightningDestructionPath = value;
            ChamadoDoMarConfig.markDirty();
         }
      );
      commandInterval.setAvailable(cfg.commandLightning);
      commandDamage.setAvailable(cfg.commandLightning);
      lightningDestruction.setAvailable(cfg.commandLightning);
      lightningDestructionPath.setAvailable(cfg.commandLightning);
      destructionRadius.setAvailable(cfg.commandLightning && cfg.commandLightningDestruction);
      commandLightning.addListener((opt, value) -> {
         commandInterval.setAvailable(value);
         commandDamage.setAvailable(value);
         lightningDestruction.setAvailable(value);
         lightningDestructionPath.setAvailable(value);
         destructionRadius.setAvailable(value && ChamadoDoMarConfig.get().commandLightningDestruction);
      });
      lightningDestruction.addListener((opt, value) -> destructionRadius.setAvailable(value && ChamadoDoMarConfig.get().commandLightning));
      Option<Boolean> poseidonModel = toggle("trident3D", cfg.trident3D, () -> ChamadoDoMarConfig.get().trident3D, value -> {
         ChamadoDoMarConfig.get().trident3D = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Boolean> mjolnirModel = toggle("mjolnir3D", cfg.mjolnir3D, () -> ChamadoDoMarConfig.get().mjolnir3D, value -> {
         ChamadoDoMarConfig.get().mjolnir3D = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Boolean> stormbreakerModel = toggle("stormbreaker3D", cfg.stormbreaker3D, () -> ChamadoDoMarConfig.get().stormbreaker3D, value -> {
         ChamadoDoMarConfig.get().stormbreaker3D = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Boolean> percyModel = toggle("percy3D", cfg.percy3D, () -> ChamadoDoMarConfig.get().percy3D, value -> {
         ChamadoDoMarConfig.get().percy3D = value;
         ChamadoDoMarConfig.markDirty();
      });
      poseidonModel.addListener((opt, value) -> {
         if (value) {
            mjolnirModel.requestSet(false);
            stormbreakerModel.requestSet(false);
            percyModel.requestSet(false);
         }
      });
      mjolnirModel.addListener((opt, value) -> {
         if (value) {
            poseidonModel.requestSet(false);
            stormbreakerModel.requestSet(false);
            percyModel.requestSet(false);
         }
      });
      stormbreakerModel.addListener((opt, value) -> {
         if (value) {
            poseidonModel.requestSet(false);
            mjolnirModel.requestSet(false);
            percyModel.requestSet(false);
         }
      });
      percyModel.addListener((opt, value) -> {
         if (value) {
            poseidonModel.requestSet(false);
            mjolnirModel.requestSet(false);
            stormbreakerModel.requestSet(false);
         }
      });
      ButtonOption recallKeybind = keybindButton("chamado_do_mar.config.keybind", "chamado_do_mar.config.keybind.button", ChamadoDoMarClient.RECALL_KEY);
      ButtonOption lightningKeybind = keybindButton(
         "chamado_do_mar.config.keybindLightning", "chamado_do_mar.config.keybindLightning.button", ChamadoDoMarClient.LIGHTNING_KEY
      );
      Option<Boolean> teleportToTrident = toggle("teleportToTrident", cfg.teleportToTrident, () -> ChamadoDoMarConfig.get().teleportToTrident, value -> {
         ChamadoDoMarConfig.get().teleportToTrident = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Boolean> teleportInNetherPortal = toggle(
         "teleportInNetherPortal", cfg.teleportInNetherPortal, () -> ChamadoDoMarConfig.get().teleportInNetherPortal, value -> {
            ChamadoDoMarConfig.get().teleportInNetherPortal = value;
            ChamadoDoMarConfig.markDirty();
         }
      );
      teleportInNetherPortal.setAvailable(cfg.teleportToTrident);
      teleportToTrident.addListener((opt, value) -> teleportInNetherPortal.setAvailable(value));
      ButtonOption teleportKeybind = keybindButton(
         "chamado_do_mar.config.keybindTeleport", "chamado_do_mar.config.keybindTeleport.button", ChamadoDoMarClient.TELEPORT_KEY
      );
      tridentBoost.addListener((opt, value) -> boostMaxClicks.setAvailable(value));
      Option<Boolean> chargedThrow = toggle("chargedThrow", cfg.chargedThrow, () -> ChamadoDoMarConfig.get().chargedThrow, value -> {
         ChamadoDoMarConfig.get().chargedThrow = value;
         ChamadoDoMarConfig.markDirty();
      });
      Option<Integer> chargedThrowMaxChargeTicks = Option.<Integer>createBuilder()
         .name(Component.translatable("chamado_do_mar.config.chargedThrowMaxChargeTicks"))
         .description(desc("chamado_do_mar.config.chargedThrowMaxChargeTicks"))
         .binding(40, () -> ChamadoDoMarConfig.get().chargedThrowMaxChargeTicks, value -> {
            ChamadoDoMarConfig.get().chargedThrowMaxChargeTicks = value;
            ChamadoDoMarConfig.markDirty();
         })
         .controller(opt -> ((IntegerSliderControllerBuilder)IntegerSliderControllerBuilder.create(opt).range(10, 120)).step(5))
         .instant(true)
         .build();
      Option<Double> chargedThrowMaxForceMultiplier = Option.<Double>createBuilder()
         .name(Component.translatable("chamado_do_mar.config.chargedThrowMaxForceMultiplier"))
         .description(desc("chamado_do_mar.config.chargedThrowMaxForceMultiplier"))
         .binding(1.25, () -> ChamadoDoMarConfig.get().chargedThrowMaxForceMultiplier, value -> {
            ChamadoDoMarConfig.get().chargedThrowMaxForceMultiplier = value;
            ChamadoDoMarConfig.markDirty();
         })
         .controller(opt -> ((DoubleSliderControllerBuilder)DoubleSliderControllerBuilder.create(opt).range(1.0, 2.5)).step(0.05))
         .instant(true)
         .build();
      Option<Double> chargedThrowSpreadReduction = Option.<Double>createBuilder()
         .name(Component.translatable("chamado_do_mar.config.chargedThrowSpreadReduction"))
         .description(desc("chamado_do_mar.config.chargedThrowSpreadReduction"))
         .binding(0.25, () -> ChamadoDoMarConfig.get().chargedThrowSpreadReduction, value -> {
            ChamadoDoMarConfig.get().chargedThrowSpreadReduction = value;
            ChamadoDoMarConfig.markDirty();
         })
         .controller(opt -> ((DoubleSliderControllerBuilder)DoubleSliderControllerBuilder.create(opt).range(0.0, 1.0)).step(0.05))
         .instant(true)
         .build();
      Option<Double> chargedThrowChargeSpeed = Option.<Double>createBuilder()
         .name(Component.translatable("chamado_do_mar.config.chargedThrowChargeSpeed"))
         .description(desc("chamado_do_mar.config.chargedThrowChargeSpeed"))
         .binding(1.0, () -> ChamadoDoMarConfig.get().chargedThrowChargeSpeed, value -> {
            ChamadoDoMarConfig.get().chargedThrowChargeSpeed = value;
            ChamadoDoMarConfig.markDirty();
         })
         .controller(opt -> ((DoubleSliderControllerBuilder)DoubleSliderControllerBuilder.create(opt).range(0.25, 4.0)).step(0.05))
         .instant(true)
         .build();
      ButtonOption chargeKeybind = keybindButton(
         "chamado_do_mar.config.keybindCharge", "chamado_do_mar.config.keybindCharge.button", ChamadoDoMarClient.CHARGE_KEY
      );
      Option<Boolean> tridentFlight = toggle("tridentFlight", cfg.tridentFlight, () -> ChamadoDoMarConfig.get().tridentFlight, value -> {
         ChamadoDoMarConfig.get().tridentFlight = value;
         ChamadoDoMarConfig.markDirty();
      });
      ButtonOption flightKeybind = keybindButton(
         "chamado_do_mar.config.keybindFlight", "chamado_do_mar.config.keybindFlight.button", ChamadoDoMarClient.FLIGHT_KEY
      );
      Option<Integer> flightMaxDuration = Option.<Integer>createBuilder()
         .name(Component.translatable("chamado_do_mar.config.tridentFlightMaxDurationTicks"))
         .description(desc("chamado_do_mar.config.tridentFlightMaxDurationTicks"))
         .binding(100, () -> ChamadoDoMarConfig.get().tridentFlightMaxDurationTicks, value -> {
            ChamadoDoMarConfig.get().tridentFlightMaxDurationTicks = value;
            ChamadoDoMarConfig.markDirty();
         })
         .controller(opt -> ((IntegerSliderControllerBuilder)IntegerSliderControllerBuilder.create(opt).range(20, 200)).step(10))
         .instant(true)
         .build();
      Option<Double> flightFollowDistance = Option.<Double>createBuilder()
         .name(Component.translatable("chamado_do_mar.config.tridentFlightFollowDistance"))
         .description(desc("chamado_do_mar.config.tridentFlightFollowDistance"))
         .binding(1.2, () -> ChamadoDoMarConfig.get().tridentFlightFollowDistance, value -> {
            ChamadoDoMarConfig.get().tridentFlightFollowDistance = value;
            ChamadoDoMarConfig.markDirty();
         })
         .controller(opt -> ((DoubleSliderControllerBuilder)DoubleSliderControllerBuilder.create(opt).range(0.5, 3.0)).step(0.1))
         .instant(true)
         .build();
      flightMaxDuration.setAvailable(cfg.tridentFlight);
      flightFollowDistance.setAvailable(cfg.tridentFlight);
      tridentFlight.addListener((opt, value) -> {
         flightMaxDuration.setAvailable(value);
         flightFollowDistance.setAvailable(value);
      });
      chargedThrowMaxChargeTicks.setAvailable(cfg.chargedThrow);
      chargedThrowMaxForceMultiplier.setAvailable(cfg.chargedThrow);
      chargedThrowSpreadReduction.setAvailable(cfg.chargedThrow);
      chargedThrowChargeSpeed.setAvailable(cfg.chargedThrow);
      chargedThrow.addListener((opt, value) -> {
         chargedThrowMaxChargeTicks.setAvailable(value);
         chargedThrowMaxForceMultiplier.setAvailable(value);
         chargedThrowSpreadReduction.setAvailable(value);
         chargedThrowChargeSpeed.setAvailable(value);
      });
      return YetAnotherConfigLib.createBuilder()
         .title(Component.translatable("chamado_do_mar.config.title"))
         .category(
            ConfigCategory.createBuilder()
               .name(Component.translatable("chamado_do_mar.config.cat.loyalty"))
               .group(
                  OptionGroup.createBuilder()
                     .name(Component.translatable("chamado_do_mar.config.group.loyalty"))
                     .option(toggle("manualLoyalty", cfg.manualLoyalty, () -> ChamadoDoMarConfig.get().manualLoyalty, value -> {
                        ChamadoDoMarConfig.get().manualLoyalty = value;
                        ChamadoDoMarConfig.markDirty();
                     }))
                     .option(crossDimRecall)
                     .option(energyTrail)
                     .option(recallLightning)
                     .option(recallLightningDamage)
                     .option(recallMicroArcs)
                     .option(recallKeybind)
                     .option(tridentBoost)
                     .option(boostMaxClicks)
                     .option(tridentSolidMode)
                     .build()
               )
               .build()
         )
         .category(
            ConfigCategory.createBuilder()
               .name(Component.translatable("chamado_do_mar.config.cat.storm"))
               .group(
                  OptionGroup.createBuilder()
                     .name(Component.translatable("chamado_do_mar.config.group.storm"))
                     .option(commandLightning)
                     .option(commandInterval)
                     .option(commandDamage)
                     .option(lightningDestruction)
                     .option(destructionRadius)
                     .option(lightningDestructionPath)
                     .option(lightningKeybind)
                     .build()
               )
               .build()
         )
         .category(
            ConfigCategory.createBuilder()
               .name(Component.translatable("chamado_do_mar.config.cat.sentinel"))
               .group(
                  OptionGroup.createBuilder()
                     .name(Component.translatable("chamado_do_mar.config.group.sentinel"))
                     .option(sentinelMode)
                     .option(sentinelRange)
                     .option(sentinelInterval)
                     .option(sentinelLightning)
                     .option(sentinelLightningDamage)
                     .option(lightningPlayerSafe)
                     .build()
               )
               .group(
                  OptionGroup.createBuilder()
                     .name(Component.translatable("chamado_do_mar.config.group.autokill"))
                     .option(autoKill)
                     .option(autoKillInterval)
                     .option(returnOnKill)
                     .build()
               )
               .group(autoKillFilter)
               .group(
                  OptionGroup.createBuilder()
                     .name(Component.translatable("chamado_do_mar.config.group.anchor"))
                     .option(anchorMode)
                     .option(anchorRadius)
                     .option(maxChase)
                     .option(maxSentinels)
                     .build()
               )
               .build()
         )
         .category(
            ConfigCategory.createBuilder()
               .name(Component.translatable("chamado_do_mar.config.cat.visual"))
               .group(
                  OptionGroup.createBuilder()
                     .name(Component.translatable("chamado_do_mar.config.group.visual"))
                     .option(poseidonModel)
                     .option(mjolnirModel)
                     .option(stormbreakerModel)
                     .option(percyModel)
                     .build()
               )
               .build()
         )
         .category(
            ConfigCategory.createBuilder()
               .name(Component.translatable("chamado_do_mar.config.cat.channeling"))
               .group(
                  OptionGroup.createBuilder()
                     .name(Component.translatable("chamado_do_mar.config.group.channeling"))
                     .option(allWeather)
                     .option(rodChanneling)
                     .build()
               )
               .build()
         )
         .category(
            ConfigCategory.createBuilder()
               .name(Component.translatable("chamado_do_mar.config.cat.chunks"))
               .group(
                  OptionGroup.createBuilder()
                     .name(Component.translatable("chamado_do_mar.config.group.chunks"))
                     .option(chunkLoading)
                     .option(chunkRadius)
                     .option(teleport)
                     .option(maxDistance)
                     .option(teleportInNetherPortal)
                     .option(toggle("preventVoidDeath", cfg.preventVoidDeath, () -> ChamadoDoMarConfig.get().preventVoidDeath, value -> {
                        ChamadoDoMarConfig.get().preventVoidDeath = value;
                        ChamadoDoMarConfig.markDirty();
                     }))
                     .build()
               )
               .build()
         )
         .category(
            ConfigCategory.createBuilder()
               .name(Component.translatable("chamado_do_mar.config.cat.teleport"))
               .group(
                  OptionGroup.createBuilder()
                     .name(Component.translatable("chamado_do_mar.config.group.teleport"))
                     .option(teleportToTrident)
                     .option(teleportKeybind)
                     .build()
               )
               .build()
         )
         .category(
            ConfigCategory.createBuilder()
               .name(Component.translatable("chamado_do_mar.config.cat.riptide"))
               .group(
                  OptionGroup.createBuilder()
                     .name(Component.translatable("chamado_do_mar.config.group.riptide"))
                     .option(toggle("bucketRiptide", cfg.bucketRiptide, () -> ChamadoDoMarConfig.get().bucketRiptide, value -> {
                        ChamadoDoMarConfig.get().bucketRiptide = value;
                        ChamadoDoMarConfig.markDirty();
                     }))
                     .option(
                        Option.<Double>createBuilder()
                           .name(Component.translatable("chamado_do_mar.config.riptidePowerMultiplier"))
                           .description(desc("chamado_do_mar.config.riptidePowerMultiplier"))
                           .binding(1.0, () -> ChamadoDoMarConfig.get().riptidePowerMultiplier, value -> {
                              ChamadoDoMarConfig.get().riptidePowerMultiplier = value;
                              ChamadoDoMarConfig.markDirty();
                           })
                           .controller(opt -> ((DoubleSliderControllerBuilder)DoubleSliderControllerBuilder.create(opt).range(0.25, 5.0)).step(0.25))
                           .instant(true)
                           .build()
                     )
                     .build()
               )
               .build()
         )
         .category(
            ConfigCategory.createBuilder()
               .name(Component.translatable("chamado_do_mar.config.cat.charged_throw"))
               .group(
                  OptionGroup.createBuilder()
                     .name(Component.translatable("chamado_do_mar.config.group.charged_throw"))
                     .option(chargedThrow)
                     .option(chargeKeybind)
                     .option(chargedThrowMaxChargeTicks)
                     .option(chargedThrowMaxForceMultiplier)
                     .option(chargedThrowSpreadReduction)
                     .option(chargedThrowChargeSpeed)
                     .build()
               )
               .group(
                  OptionGroup.createBuilder()
                     .name(Component.translatable("chamado_do_mar.config.group.flight"))
                     .option(tridentFlight)
                     .option(flightKeybind)
                     .option(flightMaxDuration)
                     .option(flightFollowDistance)
                     .build()
               )
               .build()
         )
         .save(ChamadoDoMarConfig::save)
         .build()
         .generateScreen(parent);
   }

   private static ButtonOption keybindButton(String nameKey, String buttonKey, KeyMapping key) {
      return ButtonOption.createBuilder()
         .name(Component.translatable(nameKey))
         .text(Component.translatable(buttonKey, new Object[]{key.getTranslatedKeyMessage()}))
         .description(
            OptionDescription.of(
               new Component[]{Component.translatable("chamado_do_mar.config.keybind.desc"), Component.translatable("chamado_do_mar.config.keybind.desc2")}
            )
         )
         .action((yaclScreen, option) -> Minecraft.getInstance().setScreenAndShow(new KeyBindsScreen(yaclScreen, Minecraft.getInstance().options)))
         .build();
   }

   private static Option<Boolean> toggle(String field, boolean defaultValue, Supplier<Boolean> getter, Consumer<Boolean> setter) {
      return Option.<Boolean>createBuilder()
         .name(Component.translatable("chamado_do_mar.config." + field))
         .description(desc("chamado_do_mar.config." + field))
         .binding(defaultValue, getter, setter)
         .controller(opt -> BooleanControllerBuilder.create(opt).coloured(true))
         .instant(true)
         .build();
   }

   private static OptionDescription desc(String key) {
      return OptionDescription.of(new Component[]{Component.translatable(key + ".desc")});
   }
}
