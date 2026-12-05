package com.mapatlas;

import com.mapatlas.compat.Compat;
import com.mapatlas.core.Game;
import com.mapatlas.core.Tex;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1661;
import net.minecraft.class_1799;
import net.minecraft.class_22;
import net.minecraft.class_243;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3620;
import net.minecraft.class_9209;

final class GameImpl implements Game {
   private final class_310 mc = class_310.method_1551();
   private int[] palette;

   private class_22 data(int var1) {
      return this.mc.field_1687 != null && var1 >= 0 ? this.mc.field_1687.method_17891(new class_9209(var1)) : null;
   }

   @Override
   public boolean inWorld() {
      return this.mc.field_1724 != null && this.mc.field_1687 != null;
   }

   @Override
   public int heldMapId() {
      if (this.mc.field_1724 == null) {
         return -1;
      }

      int var1 = Containers.mapId(this.mc.field_1724.method_6047());
      return var1 >= 0 ? var1 : Containers.mapId(this.mc.field_1724.method_6079());
   }

   @Override
   public List<Integer> carriedMapIds() {
      ArrayList var1 = new ArrayList();
      if (this.mc.field_1724 == null) {
         return var1;
      }

      class_1661 var2 = this.mc.field_1724.method_31548();

      for (int var3 = 0; var3 < var2.method_5439(); var3++) {
         Containers.collect(var2.method_5438(var3), var1, 0);
      }

      return new ArrayList(new LinkedHashSet(var1));
   }

   @Override
   public List<Integer> heldContainerMapIds() {
      if (this.mc.field_1724 == null) {
         return null;
      }

      class_1799 var1 = this.mc.field_1724.method_6047();
      List var2 = Compat.contents(var1);
      if (var2 == null) {
         var1 = this.mc.field_1724.method_6079();
         var2 = Compat.contents(var1);
      }

      return var2 == null ? null : Containers.mapsIn(var1);
   }

   @Override
   public byte[] liveColors(int var1) {
      class_22 var2 = this.data(var1);
      return var2 == null ? null : var2.field_122;
   }

   @Override
   public boolean isLocked(int var1) {
      class_22 var2 = this.data(var1);
      return var2 != null && var2.field_17403;
   }

   @Override
   public int[] mapInfo(int var1) {
      class_22 var2 = this.data(var1);
      return var2 == null ? null : new int[]{var2.field_116, var2.field_115, Math.max(0, Math.min(4, var2.field_119))};
   }

   @Override
   public void markMapDirty(int var1) {
      class_22 var2 = this.data(var1);
      if (var2 != null) {
         Compat.markMapDirty(new class_9209(var1), var2);
      }
   }

   @Override
   public Tex newTex(int var1, int var2) {
      return Compat.newTex(var1, var2);
   }

   @Override
   public int[] palette() {
      if (this.palette == null) {
         int[] var1 = new int[]{180, 220, 255, 135};
         int[] var2 = new int[256];

         for (int var3 = 4; var3 < 256; var3++) {
            int var4;
            try {
               var4 = class_3620.method_38479(var3 >> 2).field_16011;
            } catch (Throwable var6) {
               var4 = 0;
            }

            if (var4 != 0) {
               int var5 = var1[var3 & 3];
               var2[var3] = 0xFF000000 | (var4 >> 16 & 0xFF) * var5 / 255 << 16 | (var4 >> 8 & 0xFF) * var5 / 255 << 8 | (var4 & 0xFF) * var5 / 255;
            }
         }

         this.palette = var2;
      }

      return this.palette;
   }

   @Override
   public Path gameDir() {
      return this.mc.field_1697.toPath();
   }

   @Override
   public Path configDir() {
      return FabricLoader.getInstance().getConfigDir();
   }

   @Override
   public String worldKey() {
      String var1 = this.mc.method_1558() != null ? this.mc.method_1558().field_3761 : "singleplayer";
      var1 = var1 == null ? "unknown" : var1.toLowerCase().replaceAll("[^a-z0-9._-]+", "_");
      return var1.isEmpty() ? "unknown" : var1;
   }

   @Override
   public void chat(String var1) {
      Compat.chat("§b[Map Atlas]§r " + var1);
   }

   @Override
   public void closeScreen() {
      Compat.setScreen(null);
   }

   @Override
   public void openPath(Path var1) {
      Compat.openPath(var1);
   }

   @Override
   public String clipboard() {
      try {
         return this.mc.field_1774.method_1460();
      } catch (Throwable var2) {
         return "";
      }
   }

   @Override
   public void setClipboard(String var1) {
      this.mc.field_1774.method_1455(var1);
   }

   @Override
   public String keyName(int var1) {
      class_304 var2 = MapAtlasClient.key(var1);
      return var2 == null ? "?" : var2.method_16007().getString();
   }

   @Override
   public double[] playerPos() {
      return this.mc.field_1724 == null
         ? new double[]{0.0, 64.0, 0.0}
         : new double[]{this.mc.field_1724.method_23317(), this.mc.field_1724.method_23318(), this.mc.field_1724.method_23321()};
   }

   @Override
   public double[] playerLook() {
      if (this.mc.field_1724 == null) {
         return new double[]{0.0, 0.0, 1.0};
      }

      class_243 var1 = this.mc.field_1724.method_5828(1.0F);
      return new double[]{var1.field_1352, var1.field_1351, var1.field_1350};
   }

   @Override
   public int renderDistanceBlocks() {
      return Math.max(2, (Integer)this.mc.field_1690.method_42503().method_41753()) * 16;
   }

   @Override
   public void playSound(boolean var1) {
      Compat.playUi(var1);
   }

   @Override
   public void startAuctionFind() {
      AhFinder.start(true);
   }

   @Override
   public void stopAuctionFind() {
      AhFinder.stop("Stopped.");
   }

   @Override
   public boolean auctionFindRunning() {
      return AhFinder.running();
   }

   @Override
   public String auctionFindStatus() {
      return AhFinder.status();
   }
}
