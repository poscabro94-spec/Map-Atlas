package com.mapatlas;

import com.mapatlas.compat.Compat;
import com.mapatlas.core.Async;
import com.mapatlas.core.Cfg;
import com.mapatlas.core.Find;
import com.mapatlas.core.G;
import com.mapatlas.core.MapCache;
import com.mapatlas.core.MapTextures;
import com.mapatlas.core.Models;
import com.mapatlas.core.Overrides;
import com.mapatlas.core.Palette;
import com.mapatlas.ui.Hub;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Join;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_342;
import net.minecraft.class_437;
import net.minecraft.class_465;

public final class MapAtlasClient implements ClientModInitializer {
   public static final String MOD_ID = "mapatlas";
   private static final int[] DEFAULT_KEYS = new int[]{92, 77, 66, 71, 82, 86, 74, 72};
   private static final String[] KEY_IDS = new String[]{
      "open_config",
      "toggle_map",
      "toggle_map_area_overlay",
      "open_gallery_builder",
      "register_held_map",
      "toggle_visual_override",
      "auction_find",
      "toggle_find"
   };
   private static final class_304[] KEYS = new class_304[DEFAULT_KEYS.length];
   private static final boolean[] wasDown = new boolean[DEFAULT_KEYS.length];
   private static int tickCount;
   private static boolean restorePending;
   private static class_437 polledScreen;

   public static class_304 key(int var0) {
      return var0 >= 0 && var0 < KEYS.length ? KEYS[var0] : null;
   }

   public void onInitializeClient() {
      G.game = new GameImpl();
      Cfg.init(FabricLoader.getInstance().getConfigDir().resolve("map-atlas.json"));

      try {
         Palette.init(G.game.palette());
      } catch (Throwable var2) {
         System.err.println("[mapatlas] palette not ready at init, retrying on first tick: " + var2);
      }

      for (int var1 = 0; var1 < KEYS.length; var1++) {
         KEYS[var1] = Compat.registerKey("key.mapatlas." + KEY_IDS[var1], DEFAULT_KEYS[var1]);
      }

      Compat.init();
      ClientTickEvents.END_CLIENT_TICK.register(MapAtlasClient::tick);
      ClientPlayConnectionEvents.JOIN.register((Join)(var0, var1x, var2x) -> var2x.execute(() -> {
         Overrides.onWorldChange();
         MapCache.onWorldChange();
         MapTextures.invalidateAll();
         Models.onWorldChange();
         restorePending = true;
      }));
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(var0, var1x) -> {
         Models.save();
         Cfg.saveNow();
         AhFinder.stop("stopped (disconnected).");
      });
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)var0 -> {
         Models.save();
         Cfg.saveNow();
      });
   }

   public static void open(Hub.Id var0) {
      Compat.setScreen(new AtlasScreen(new Hub(var0)));
   }

   private static void toggleMsg(String var0, boolean var1) {
      G.game.chat(var0 + ": " + (var1 ? "§aON" : "§cOFF"));
   }

   private static void fire(int var0, class_310 var1) {
      Cfg var2 = Cfg.I;
      switch (var0) {
         case 0:
            if (!(Compat.screen() instanceof AtlasScreen)) {
               open(null);
            }
            break;
         case 1:
            var2.mapVisible = !var2.mapVisible;
            Cfg.save();
            break;
         case 2:
            if (!var2.featureThreeEnabled) {
               return;
            }

            var2.mapAreaOverlayVisible = !var2.mapAreaOverlayVisible;
            Cfg.save();
            toggleMsg("Area grid", var2.mapAreaOverlayVisible);
            break;
         case 3:
            if (var2.featureTwoEnabled && !(Compat.screen() instanceof AtlasScreen)) {
               open(Hub.Id.BUILDER);
            }
            break;
         case 4:
            if (!var2.featureFiveEnabled || Compat.screen() instanceof AtlasScreen) {
               return;
            }

            if (G.game.heldMapId() < 0) {
               G.game.chat("Hold a filled map in your main or off hand.");
            } else {
               open(Hub.Id.REGISTERED);
            }
            break;
         case 5:
            var2.featureFourEnabled = !var2.featureFourEnabled;
            Cfg.save();
            if (G.secret) {
               toggleMsg("Visual overrides", var2.featureFourEnabled);
            }
            break;
         case 6:
            AhFinder.toggle();
            break;
         case 7:
            Find.setActive(!Find.active());
            toggleMsg("Find mode (" + Find.count() + " tracked)", Find.active());
      }
   }

   private static void tick(class_310 var0) {
      Async.drainMain();
      if (!Palette.ready()) {
         Palette.init(G.game.palette());
      }

      if (restorePending && var0.field_1724 != null) {
         restorePending = false;
         Models.restore();
      }

      class_437 var1 = Compat.screen();
      if (var1 == null) {
         for (int var2 = 0; var2 < KEYS.length; var2++) {
            while (KEYS[var2].method_1436()) {
               fire(var2, var0);
            }

            wasDown[var2] = false;
         }
      } else if (var1 instanceof class_465 && !(var1.method_25399() instanceof class_342)) {
         boolean var7 = var1 != polledScreen;

         for (int var8 = 0; var8 < KEYS.length; var8++) {
            if (var8 != 0 && var8 != 3 && var8 != 4) {
               int var9 = Compat.boundKey(KEYS[var8]);
               boolean var10 = var9 > 0 && Compat.isKeyDown(var9);
               if (var10 && !wasDown[var8] && !var7) {
                  fire(var8, var0);
               }

               wasDown[var8] = var10;

               while (KEYS[var8].method_1436()) {
               }
            }
         }
      } else {
         for (class_304 var5 : KEYS) {
            while (var5.method_1436()) {
            }
         }
      }

      polledScreen = var1;
      if (var0.field_1724 != null && var0.field_1687 != null) {
         Overrides.tick();
         AhFinder.tick();
      }

      if (++tickCount % 20 == 0) {
         Cfg.flushIfDirty();
      }
   }
}
