package com.mapatlas;

import com.mapatlas.compat.Compat;
import com.mapatlas.core.Async;
import com.mapatlas.core.Cfg;
import com.mapatlas.core.G;
import com.mapatlas.core.Gfx;
import com.mapatlas.core.Models;
import com.mapatlas.core.Theme;
import com.mapatlas.core.WorldGfx;
import com.mapatlas.ui.Overlays;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_1806;
import net.minecraft.class_310;

public final class Hooks {
   private static boolean warned;

   private Hooks() {
   }

   public static void hud(Gfx var0) {
      MapArtPin.draw(var0);
      Async.drainMain();
      class_310 var1 = class_310.method_1551();
      if (var1.field_1724 != null && var1.field_1687 != null && !Compat.hudHidden()) {
         try {
            Overlays.hud(var0);
         } catch (RuntimeException var3) {
            once(var3);
         }
      }
   }

   public static void slot(Gfx var0, class_1799 var1, int var2, int var3) {
      LeakFinder.slot(var0, var1, var2, var3);
      if (var1 != null && !var1.method_7960()) {
         try {
            if (Cfg.I.slotMapIcons && var1.method_7909() instanceof class_1806) {
               int var4 = Containers.mapId(var1);
               if (var4 >= 0) {
                  Overlays.slotIcon(var0, var4, var2, var3);
               }
            }

            if (Containers.hasTarget(var1)) {
               Overlays.slotGlow(var0, var2, var3);
            }
         } catch (RuntimeException var5) {
            once(var5);
         }
      }
   }

   public static void container(Gfx var0, class_1735 var1) {
      try {
         if (var1 != null && var1.method_7681()) {
            int var2 = Containers.mapId(var1.method_7677());
            if (var2 >= 0) {
               Overlays.hover(var0, var2);
            }
         }

         String var4 = AhFinder.status();
         if (!var4.isEmpty()) {
            Overlays.banner(var0, var4, false);
         }
      } catch (RuntimeException var3) {
         once(var3);
      }
   }

   public static boolean hideHeldMap(class_1799 var0) {
      return Cfg.I.mapVisible && var0 != null && var0.method_7909() instanceof class_1806;
   }

   public static void world(WorldGfx var0) {
      MapArtPin.world(var0);

      try {
         areaGrid(var0);
         Models.render(var0);
      } catch (RuntimeException var2) {
         once(var2);
      }
   }

   private static void once(Throwable var0) {
      if (!warned) {
         warned = true;
         System.err.println("[mapatlas] render hook failed (further errors are not logged): " + var0);
         var0.printStackTrace();
      }
   }

   private static void ring(WorldGfx var0, double var1, double var3, double var5, double var7, double var9, double var11, int var13) {
      var0.quad(new double[]{var1, var9, var3, var5, var9, var3, var5, var9, var3 + var11, var1, var9, var3 + var11}, var13);
      var0.quad(new double[]{var1, var9, var7 - var11, var5, var9, var7 - var11, var5, var9, var7, var1, var9, var7}, var13);
      var0.quad(new double[]{var1, var9, var3 + var11, var1 + var11, var9, var3 + var11, var1 + var11, var9, var7 - var11, var1, var9, var7 - var11}, var13);
      var0.quad(new double[]{var5 - var11, var9, var3 + var11, var5, var9, var3 + var11, var5, var9, var7 - var11, var5 - var11, var9, var7 - var11}, var13);
   }

   private static void areaGrid(WorldGfx var0) {
      Cfg var1 = Cfg.I;
      if (var1.featureThreeEnabled && var1.mapAreaOverlayVisible && G.game.inWorld()) {
         double[] var2 = G.game.playerPos();
         int var3 = 128;
         int var6 = G.game.heldMapId();
         int[] var7 = var6 >= 0 ? G.game.mapInfo(var6) : null;
         int var4;
         int var5;
         if (var7 != null) {
            var3 = 128 << var7[2];
            var4 = var7[0] - var3 / 2;
            var5 = var7[1] - var3 / 2;
         } else {
            var4 = Math.floorDiv((int)Math.floor(var2[0]) + 64, 128) * 128 - 64;
            var5 = Math.floorDiv((int)Math.floor(var2[2]) + 64, 128) * 128 - 64;
         }

         int var8 = (int)Math.floor(var2[0]);
         int var9 = (int)Math.floor(var2[2]);
         int var10 = var4 + Math.floorDiv(var8 - var4, var3) * var3;
         int var11 = var5 + Math.floorDiv(var9 - var5, var3) * var3;
         double var12 = var1.mapAreaOverlayLockY ? var1.mapAreaOverlayLockedY : var2[1] + 0.1;
         float var14 = Math.max(0.1F, Math.min(1.0F, var1.mapAreaGridOpacity));
         Theme.Colors var15 = Theme.current();
         int var16 = Theme.alphaF(Theme.mix(var15.accent(), -1, 0.38F), Math.min(1.0F, var14 + 0.28F));
         int var17 = Theme.alphaF(var15.frameInner(), var14 * 0.55F);
         int var18 = Theme.alphaF(-5618688, var14 * 0.85F);
         double var19 = Math.max(1.0, Math.abs(var0.camY() - var12) / 14.0);
         double var21 = Math.max(0.5F, Math.min(4.0F, var1.mapAreaGridThickness)) * 0.035 * var19;
         if (var1.mapAreaShowAllTiles) {
            int var23 = Math.min(G.game.renderDistanceBlocks(), 320);
            int var24 = var4 + Math.floorDiv(var8 - var23 - var4, var3) * var3;
            int var25 = var5 + Math.floorDiv(var9 - var23 - var5, var3) * var3;

            for (int var26 = var24; var26 <= var8 + var23; var26 += var3) {
               for (int var27 = var25; var27 <= var9 + var23; var27 += var3) {
                  if (var26 != var10 || var27 != var11) {
                     ring(var0, var26, var27, var26 + var3, var27 + var3, var12, var21, var17);
                     if (var1.showNooblineOverlay) {
                        ring(var0, var26, var27 - 1, var26 + var3, var27, var12 + 1.0, var21, var18);
                     }
                  }
               }
            }
         }

         ring(var0, var10, var11, var10 + var3, var11 + var3, var12 + 0.005, var21 * 1.35, var16);
         if (var1.showNooblineOverlay) {
            ring(var0, var10, var11 - 1, var10 + var3, var11, var12 + 1.0, var21 * 1.2, var18);
         }
      }
   }
}
