package com.paulo9z2.chamado_do_mar.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.paulo9z2.chamado_do_mar.ChamadoDoMar;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;

public final class ChamadoDoMarConfig {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
   private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("chamado_do_mar.json");
   private static final int AUTOSAVE_DELAY_TICKS = 40;
   private static ChamadoDoMarConfig instance = new ChamadoDoMarConfig();
   private static volatile boolean dirty = false;
   private static volatile int dirtyTicks = 0;
   public boolean manualLoyalty = true;
   public boolean trident3D = true;
   public boolean mjolnir3D = false;
   public boolean stormbreaker3D = false;
   public boolean percy3D = false;
   public static final boolean STORMBREAKER_IN_DEVELOPMENT = false;
   public boolean teleportToTrident = true;
   public boolean teleportInNetherPortal = true;
   public boolean allWeatherChanneling = true;
   public boolean channelingOnLightningRod = true;
   public boolean chunkLoading = true;
   public int chunkLoadRadius = 1;
   public boolean teleportWhenTooFar = true;
   public double maxLoadDistance = 100.0;
   public boolean preventVoidDeath = true;
   public boolean bucketRiptide = true;
   public double riptidePowerMultiplier = 1.0;
   public boolean recallEnergyTrail = true;
   public boolean recallLightning = true;
   public boolean recallMicroArcs = true;
   public boolean recallLightningDamage = false;
   public boolean sentinelMode = false;
   public boolean sentinelTestMode = false;
   public boolean sentinelDebug = false;
   public int sentinelRange = 16;
   public int sentinelIntervalTicks = 40;
   public boolean sentinelLightning = false;
   public boolean sentinelLightningDamage = false;
   public boolean lightningPlayerSafe = true;
   public boolean tridentBoost = false;
   public int boostMaxClicks = 8;
   public boolean tridentSolidMode = false;
   public boolean commandLightning = true;
   public int commandLightningIntervalTicks = 8;
   public boolean commandLightningDamage = false;
   public boolean commandLightningDestruction = false;
   public int lightningDestructionRadius = 2;
   public boolean commandLightningDestructionPath = false;
   public boolean crossDimensionalRecall = false;
   public ChamadoDoMarConfig.AutoKillMode autoKillMode = ChamadoDoMarConfig.AutoKillMode.DESLIGADO;
   public List<String> autoKillMobFilter = new ArrayList<>();
   public boolean sentinelReturnOnKill = false;
   public int sentinelAnchorRadius = 8;
   public int sentinelMaxChaseBlocks = 12;
   public boolean sentinelAnchorMode = false;
   public int autoKillIntervalTicks = 10;
   public int maxSentinelsPerPlayer = 3;
   public boolean chargedThrow = true;
   public int chargedThrowMaxChargeTicks = 40;
   public double chargedThrowMaxForceMultiplier = 1.25;
   public double chargedThrowSpreadReduction = 0.25;
   public double chargedThrowChargeSpeed = 1.0;
   public boolean tridentFlight = true;
   public int tridentFlightMaxDurationTicks = 100;
   public double tridentFlightFollowDistance = 1.2;

   private ChamadoDoMarConfig() {
   }

   public static ChamadoDoMarConfig get() {
      return instance;
   }

   public static TridentModelStyle tridentModelStyle() {
      ChamadoDoMarConfig c = instance;
      if (c.mjolnir3D) {
         return TridentModelStyle.MJOLNIR;
      } else if (c.stormbreaker3D) {
         return TridentModelStyle.STORMBREAKER;
      } else if (c.percy3D) {
         return TridentModelStyle.PERCY;
      } else {
         return c.trident3D ? TridentModelStyle.POSEIDON : TridentModelStyle.VANILLA;
      }
   }

   public static void load() {
      if (!Files.exists(FILE)) {
         ChamadoDoMar.LOGGER.info("[config] nenhum arquivo em {} — usando defaults", FILE);
         save();
      } else {
         try (Reader reader = Files.newBufferedReader(FILE)) {
            ChamadoDoMarConfig loaded = (ChamadoDoMarConfig)GSON.fromJson(reader, ChamadoDoMarConfig.class);
            if (loaded != null) {
               instance = loaded;
            }
         } catch (IOException | RuntimeException e) {
            ChamadoDoMar.LOGGER.error("[config] falha ao ler {} — mantendo defaults", FILE, e);
         }

         sanitize();
      }
   }

   public static void save() {
      sanitize();

      try {
         Files.createDirectories(FILE.getParent());

         try (Writer writer = Files.newBufferedWriter(FILE)) {
            GSON.toJson(instance, writer);
         }

         dirty = false;
      } catch (IOException e) {
         ChamadoDoMar.LOGGER.error("[config] falha ao gravar {}", FILE, e);
      }
   }

   public static void markDirty() {
      dirty = true;
      dirtyTicks = 0;
   }

   public static boolean isDirty() {
      return dirty;
   }

   public static void autosave() {
      if (dirty) {
         if (++dirtyTicks >= 40) {
            save();
         }
      }
   }

   private static void sanitize() {
      instance.chunkLoadRadius = Math.clamp(instance.chunkLoadRadius, 0, 8);
      instance.maxLoadDistance = Math.clamp(instance.maxLoadDistance, 16.0, 512.0);
      instance.riptidePowerMultiplier = Math.clamp(instance.riptidePowerMultiplier, 0.25, 5.0);
      instance.commandLightningIntervalTicks = Math.clamp(instance.commandLightningIntervalTicks, 2, 40);
      instance.lightningDestructionRadius = Math.clamp(instance.lightningDestructionRadius, 0, 4);
      instance.boostMaxClicks = Math.clamp(instance.boostMaxClicks, 1, 16);
      instance.sentinelRange = Math.clamp(instance.sentinelRange, 4, 48);
      instance.sentinelIntervalTicks = Math.clamp(instance.sentinelIntervalTicks, 10, 200);
      instance.sentinelAnchorRadius = Math.clamp(instance.sentinelAnchorRadius, 4, 24);
      instance.sentinelMaxChaseBlocks = Math.clamp(instance.sentinelMaxChaseBlocks, 8, 48);
      instance.autoKillIntervalTicks = Math.clamp(instance.autoKillIntervalTicks, 5, 40);
      instance.maxSentinelsPerPlayer = Math.clamp(instance.maxSentinelsPerPlayer, 1, 10);
      instance.chargedThrowMaxChargeTicks = Math.clamp(instance.chargedThrowMaxChargeTicks, 10, 120);
      instance.chargedThrowMaxForceMultiplier = Double.isFinite(instance.chargedThrowMaxForceMultiplier)
         ? Math.clamp(instance.chargedThrowMaxForceMultiplier, 1.0, 2.5)
         : 1.25;
      instance.chargedThrowSpreadReduction = Double.isFinite(instance.chargedThrowSpreadReduction)
         ? Math.clamp(instance.chargedThrowSpreadReduction, 0.0, 1.0)
         : 0.25;
      instance.chargedThrowChargeSpeed = Double.isFinite(instance.chargedThrowChargeSpeed)
         ? Math.clamp(instance.chargedThrowChargeSpeed, 0.25, 4.0)
         : 1.0;
      instance.tridentFlightMaxDurationTicks = Math.clamp(instance.tridentFlightMaxDurationTicks, 20, 200);
      instance.tridentFlightFollowDistance = Double.isFinite(instance.tridentFlightFollowDistance)
         ? Math.clamp(instance.tridentFlightFollowDistance, 0.5, 3.0)
         : 1.2;
      if (instance.autoKillMode == null) {
         instance.autoKillMode = ChamadoDoMarConfig.AutoKillMode.DESLIGADO;
      }
      if (instance.autoKillMobFilter == null) {
         instance.autoKillMobFilter = new ArrayList<>();
      }
   }

   public enum AutoKillMode {
      DESLIGADO,
      MOBS_HOSTIS;
   }
}
