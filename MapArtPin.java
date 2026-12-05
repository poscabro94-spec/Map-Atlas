package com.mapatlas;

import com.mapatlas.compat.Compat;
import com.mapatlas.compat.ItemIcons;
import com.mapatlas.core.Async;
import com.mapatlas.core.G;
import com.mapatlas.core.Gfx;
import com.mapatlas.core.MapArt;
import com.mapatlas.core.WorldGfx;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.class_1661;
import net.minecraft.class_1799;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3620;
import net.minecraft.class_638;
import net.minecraft.class_7923;

public final class MapArtPin {
   public static final byte UNKNOWN = 0;
   public static final byte OK = 1;
   public static final byte MISSING = 2;
   public static final byte WRONG = 3;
   private static MapArt.Structure s;
   private static boolean worldCoords;
   private static String loaded = "";
   private static boolean loading;
   private static String error;
   private static String source = "";
   private static int[] itemOfState = new int[0];
   private static int[] blockOfState = new int[0];
   private static String[] items = new String[0];
   private static String[] blocks = new String[0];
   private static byte[] st = new byte[0];
   private static int[] need = new int[0];
   private static int[] okN = new int[0];
   private static int[] wrongN = new int[0];
   private static int okTotal;
   private static int missTotal;
   private static int wrongTotal;
   private static int cursor;
   private static int passes;
   private static long anchorKey = Long.MIN_VALUE;
   private static boolean worldOk = true;
   private static final IdentityHashMap<Object, Integer> BLOCK_IDX = new IdentityHashMap();
   private static final IdentityHashMap<Object, Boolean> COVERS = new IdentityHashMap();
   private static Map<String, Integer> blockIndex = new HashMap();
   private static int version;
   private static boolean finishedSaid;
   private static boolean sawUnfinished;
   private static byte[] colSt = new byte[0];
   private static byte[] colDy = new byte[0];
   private static int colCursor;
   private static int coveredTotal;
   private static Map<String, Integer> have = new HashMap();
   private static long haveAt;
   private static int[] beamCand = new int[0];
   private static int beamCandN;
   private static int nearestMissing = -1;
   private static LitematicaLink.Placement lit;
   private static long litAt;
   private static String autoShownFor = "";
   private static final Map<String, Integer> RGB = new HashMap();
   private static boolean rgbOk = true;
   private static final Set<String> REPLACEABLE = Set.of(
      new String[]{
         "minecraft:water",
         "minecraft:lava",
         "minecraft:bubble_column",
         "minecraft:short_grass",
         "minecraft:tall_grass",
         "minecraft:fern",
         "minecraft:large_fern",
         "minecraft:dead_bush",
         "minecraft:seagrass",
         "minecraft:tall_seagrass",
         "minecraft:snow",
         "minecraft:fire",
         "minecraft:soul_fire",
         "minecraft:vine",
         "minecraft:glow_lichen",
         "minecraft:light",
         "minecraft:structure_void"
      }
   );
   private static final IdentityHashMap<Object, Boolean> REPL = new IdentityHashMap();
   private static int pvW;
   private static int pvH;
   private static int pvOff;
   private static int[] colTop = new int[0];
   private static byte[] colShade = new byte[0];
   private static int[] stateRgb = new int[0];
   public static final int C_MISSING_A = -14539476;
   public static final int C_MISSING_B = -14934235;
   public static final int C_WRONG = -2079430;
   public static final int C_COVER = -24765;
   private static final int MAX_BEAMS = 48;
   private static final int[] chosen = new int[48];
   private static final double[] chosenD = new double[48];
   private static final String[] ARROWS = new String[]{"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};

   private MapArtPin() {
   }

   private static boolean litMode() {
      return MapArt.settings().litematica && LitematicaLink.installed();
   }

   private static void syncLitematica() {
      long var0 = System.currentTimeMillis();
      if (var0 - litAt >= 500L) {
         litAt = var0;
         MapArt.Settings var2 = MapArt.settings();
         LitematicaLink.Placement var3 = litMode() ? LitematicaLink.pick(var2.litPick, lit) : null;
         if (var3 != null && var2.autoShow && !var2.pinOn && !var3.pickId().equals(autoShownFor)) {
            var2.pinOn = true;
            MapArt.save();
         }

         if (var3 != null) {
            autoShownFor = var3.pickId();
         }

         lit = var3;
      }
   }

   public static void follow(LitematicaLink.Placement var0) {
      MapArt.Settings var1 = MapArt.settings();
      var1.litPick = var0 == null ? "" : var0.pickId();
      MapArt.save();
      lit = var0;
      litAt = var0 == null ? 0L : System.currentTimeMillis();
   }

   public static LitematicaLink.Placement litematica() {
      syncLitematica();
      return lit;
   }

   private static String key() {
      if (lit != null) {
         return "lit:" + lit.key();
      } else {
         return litMode() ? "" : MapArt.settings().pinned;
      }
   }

   public static boolean following() {
      return lit != null;
   }

   public static boolean anchored() {
      return lit != null || !litMode() && MapArt.settings().anchored;
   }

   private static int ox() {
      return worldCoords ? 0 : MapArt.settings().ox;
   }

   private static int oy() {
      return worldCoords ? 0 : MapArt.settings().oy;
   }

   private static int oz() {
      return worldCoords ? 0 : MapArt.settings().oz;
   }

   public static boolean active() {
      return MapArt.settings().pinOn && !key().isEmpty();
   }

   public static String title() {
      if (lit != null) {
         return lit.name();
      }

      String var0 = MapArt.baseName(loaded);
      Matcher var1 = Pattern.compile("^(.*)_r(\\d+)c(\\d+)$").matcher(var0);
      return var1.find() ? var1.group(1) + " (row " + var1.group(2) + ", col " + var1.group(3) + ")" : var0;
   }

   public static String source() {
      return source;
   }

   public static int mapRgb(String var0) {
      Integer var1 = (Integer)RGB.get(var0);
      if (var1 != null) {
         return var1;
      }

      int var2 = -1;
      boolean var3 = false;
      if (rgbOk) {
         try {
            class_310 var4 = class_310.method_1551();
            if (var4 != null && var4.field_1687 != null) {
               String var5 = MapArt.blockId(var0);
               int var6 = var5.indexOf(58);
               class_2960 var7 = class_2960.method_60655(var6 < 0 ? "minecraft" : var5.substring(0, var6), var6 < 0 ? var5 : var5.substring(var6 + 1));
               class_2248 var8 = (class_2248)class_7923.field_41175.method_63535(var7);
               if (var8 != null) {
                  class_3620 var9 = var8.method_9564().method_26205(var4.field_1687, new class_2338(0, 64, 0));
                  var3 = true;
                  if (var9 != null && var9.field_16011 != 0) {
                     var2 = var9.field_16011 & 16777215;
                  }
               }
            }
         } catch (Throwable var10) {
            rgbOk = false;
         }
      }

      if (var2 < 0) {
         int var11 = MapArt.baseColorOf(var0);
         if (var11 > 0) {
            int[] var12 = G.game.palette();
            if (var11 * 4 + 2 < var12.length) {
               var2 = var12[var11 * 4 + 2] & 16777215;
            }
         }
      }

      if (var3 || var2 >= 0) {
         RGB.put(var0, var2);
      }

      return var2;
   }

   public static String loadedName() {
      return loaded;
   }

   public static String error() {
      return error;
   }

   public static MapArt.Structure structure() {
      return s;
   }

   public static boolean ready() {
      return s != null && loaded.equals(key());
   }

   public static boolean loading() {
      return loading;
   }

   public static void reload() {
      loaded = "";
      s = null;
      error = null;
      litAt = 0L;
   }

   private static void ensure() {
      syncLitematica();
      String var0 = key();
      if (!var0.isEmpty()) {
         if (!loaded.equals(var0) && !loading) {
            loading = true;
            LitematicaLink.Placement var1 = lit;
            Async.run(
               () -> {
                  MapArt.Structure var2 = null;
                  String var3 = null;
                  String var4 = "";
                  boolean var5 = false;

                  try {
                     if (var1 != null) {
                        try {
                           var2 = LitematicaLink.blocks(var1);
                           var5 = true;
                           var4 = "Litematica (loaded schematic)";
                        } catch (Throwable var12) {
                           String var7 = var12.getMessage() == null ? var12.getClass().getSimpleName() : var12.getMessage();
                           if (var1.file() == null) {
                              throw new IllegalStateException("Litematica didn't give the blocks (" + var7 + ")");
                           }

                           MapArt.Structure var8;
                           try {
                              var8 = MapArt.readAny(var1.file());
                           } catch (Throwable var11) {
                              throw new IllegalStateException(
                                 "Litematica didn't give the blocks (" + var7 + ") and the file can't be read (" + var11.getMessage() + ")"
                              );
                           }

                           int[] var9 = new int[3];

                           for (int var10 = 0; var10 < var8.count; var10++) {
                              var9[0] = var8.data[var10 * 4];
                              var9[1] = var8.data[var10 * 4 + 1];
                              var9[2] = var8.data[var10 * 4 + 2];
                              LitematicaLink.transform(var9, var1.mirror(), var1.rotation());
                              var8.data[var10 * 4] = var9[0] + var1.ox();
                              var8.data[var10 * 4 + 1] = var9[1] + var1.oy();
                              var8.data[var10 * 4 + 2] = var9[2] + var1.oz();
                           }

                           var2 = var8;
                           var5 = true;
                           var4 = "Litematica (from the file)";
                        }
                     } else {
                        var2 = MapArt.readAny(MapArt.resolveNbt((String)var0));
                        var4 = "File";
                     }
                  } catch (Throwable var13) {
                     var3 = "Couldn't read "
                        + (var1 != null ? (var1.file() != null ? var1.file().getFileName() : var1.name()) : var0)
                        + ": "
                        + var13.getMessage();
                  }

                  MapArt.Structure var6 = var2;
                  String var14 = var3;
                  String var15 = var4;
                  boolean var16 = var5;
                  Async.main(() -> {
                     loading = false;
                     if (var0.equals(key())) {
                        loaded = var0;
                        error = var14;
                        source = var15;
                        worldCoords = var16;
                        set(var6);
                     }
                  });
               }
            );
         }
      } else {
         if (s != null || !loaded.isEmpty()) {
            set(null);
            loaded = "";
            error = null;
         }
      }
   }

   private static void set(MapArt.Structure var0) {
      s = var0;
      cursor = 0;
      passes = 0;
      wrongTotal = 0;
      missTotal = 0;
      okTotal = 0;
      anchorKey = Long.MIN_VALUE;
      colCursor = 0;
      coveredTotal = 0;
      BLOCK_IDX.clear();
      COVERS.clear();
      REPL.clear();
      beamCandN = 0;
      nearestMissing = -1;
      finishedSaid = false;
      sawUnfinished = false;
      version++;
      if (var0 == null) {
         items = blocks = new String[0];
         itemOfState = blockOfState = new int[0];
         need = okN = wrongN = new int[0];
         st = new byte[0];
         colTop = new int[0];
         colSt = colDy = new byte[0];
         pvH = 0;
         pvW = 0;
      } else {
         LinkedHashMap var1 = new LinkedHashMap();
         LinkedHashMap var2 = new LinkedHashMap();
         itemOfState = new int[var0.palette.size()];
         blockOfState = new int[var0.palette.size()];

         for (int var3 = 0; var3 < var0.palette.size(); var3++) {
            String var4 = (String)var0.palette.get(var3);
            String var5 = MapArt.itemId(var4);
            String var6 = MapArt.blockId(var4);
            itemOfState[var3] = (Integer)var1.computeIfAbsent(var5, var1x -> var1.size());
            blockOfState[var3] = (Integer)var2.computeIfAbsent(var6, var1x -> var2.size());
         }

         items = (String[])var1.keySet().toArray(new String[0]);
         blocks = (String[])var2.keySet().toArray(new String[0]);
         blockIndex = new HashMap(var2);
         need = new int[items.length];

         for (int var7 = 0; var7 < var0.count; var7++) {
            need[itemOfState[var0.data[var7 * 4 + 3]]]++;
         }

         okN = new int[items.length];
         wrongN = new int[items.length];
         st = new byte[var0.count];
         beamCand = new int[Math.min(4096, Math.max(16, var0.count))];
         buildPicture();
         colSt = new byte[colTop.length];
         colDy = new byte[colTop.length];
      }
   }

   private static int leftOf(int var0) {
      return anchored() ? need[var0] - okN[var0] : need[var0];
   }

   public static int totalLeft() {
      if (s == null) {
         return 0;
      } else {
         return anchored() ? s.count - okTotal : s.count;
      }
   }

   public static int total() {
      return s == null ? 0 : s.count;
   }

   public static int placed() {
      return anchored() ? okTotal : 0;
   }

   public static int wrong() {
      return wrongTotal;
   }

   public static int covered() {
      return coveredTotal;
   }

   public static int missing() {
      return missTotal;
   }

   public static int unknown() {
      return s == null ? 0 : s.count - okTotal - missTotal - wrongTotal;
   }

   public static boolean scannedOnce() {
      return passes > 0;
   }

   public static int matchPct() {
      int var0 = okTotal + wrongTotal;
      return var0 == 0 ? -1 : Math.round(okTotal * 100.0F / var0);
   }

   public static boolean misaligned() {
      return anchored() && passes > 0 && wrongTotal >= 40 && wrongTotal > okTotal;
   }

   private static long anchorKey() {
      return anchored() ? (ox() * 31L + oy()) * 1000003L + oz() : -9223372036854775807L;
   }

   private static boolean airLike(String var0) {
      return var0.equals("minecraft:air") || var0.equals("minecraft:cave_air") || var0.equals("minecraft:void_air");
   }

   private static String idOf(Object var0) {
      return String.valueOf(class_7923.field_41175.method_10221((class_2248)var0));
   }

   private static int blockIdx(class_2680 var0) {
      class_2248 var1 = var0.method_26204();
      Integer var2 = (Integer)BLOCK_IDX.get(var1);
      if (var2 != null) {
         return var2;
      }

      int var3 = -2;

      try {
         String var4 = idOf(var1);
         Integer var5 = (Integer)blockIndex.get(var4);
         if (var5 != null) {
            var3 = var5;
         } else if (airLike(var4)) {
            var3 = -1;
         }
      } catch (Throwable var6) {
      }

      BLOCK_IDX.put(var1, var3);
      return var3;
   }

   private static boolean replaceable(class_2680 var0) {
      class_2248 var1 = var0.method_26204();
      Boolean var2 = (Boolean)REPL.get(var1);
      if (var2 != null) {
         return var2;
      }

      boolean var3;
      try {
         var3 = var0.method_45474();
      } catch (Throwable var7) {
         try {
            var3 = REPLACEABLE.contains(idOf(var1));
         } catch (Throwable var6) {
            var3 = false;
         }
      }

      REPL.put(var1, var3);
      return var3;
   }

   private static boolean coversMap(class_638 var0, class_2680 var1, class_2338 var2) {
      if (var1 == null) {
         return false;
      }

      class_2248 var3 = var1.method_26204();
      Boolean var4 = (Boolean)COVERS.get(var3);
      if (var4 != null) {
         return var4;
      }

      boolean var5;
      try {
         String var6 = idOf(var3);
         if (airLike(var6)) {
            var5 = false;
         } else {
            try {
               class_3620 var7 = var1.method_26205(var0, var2);
               var5 = var7 != null && var7.field_16011 != 0;
            } catch (Throwable var8) {
               var5 = true;
            }
         }
      } catch (Throwable var9) {
         var5 = false;
      }

      COVERS.put(var3, var5);
      return var5;
   }

   private static void count(int var0, byte var1, int var2) {
      int var3 = itemOfState[s.data[var0 * 4 + 3]];
      switch (var1) {
         case 1:
            okN[var3] = okN[var3] + var2;
            okTotal += var2;
            break;
         case 2:
            missTotal += var2;
            break;
         case 3:
            wrongN[var3] = wrongN[var3] + var2;
            wrongTotal += var2;
      }
   }

   private static void resetStatus() {
      Arrays.fill(st, (byte)0);
      Arrays.fill(okN, 0);
      Arrays.fill(wrongN, 0);
      Arrays.fill(colSt, (byte)0);
      coveredTotal = 0;
      wrongTotal = 0;
      missTotal = 0;
      okTotal = 0;
      cursor = 0;
      colCursor = 0;
      passes = 0;
      beamCandN = 0;
      nearestMissing = -1;
      version++;
   }

   private static void scan(int var0) {
      if (s != null && s.count != 0) {
         long var1 = anchorKey();
         if (var1 != anchorKey) {
            anchorKey = var1;
            resetStatus();
         }

         if (anchored() && worldOk) {
            try {
               class_310 var3 = class_310.method_1551();
               class_638 var4 = var3.field_1687;
               if (var4 == null || var3.field_1724 == null) {
                  return;
               }

               int var5 = ox();
               int var6 = oy();
               int var7 = oz();
               int var8 = Integer.MIN_VALUE;
               int var9 = Integer.MIN_VALUE;
               boolean var10 = false;
               boolean var11 = false;
               int var12 = Math.min(var0, s.count);

               for (int var13 = 0; var13 < var12; var13++) {
                  int var14 = cursor;
                  int var15 = var5 + s.data[var14 * 4];
                  int var16 = var6 + s.data[var14 * 4 + 1];
                  int var17 = var7 + s.data[var14 * 4 + 2];
                  int var18 = var15 >> 4;
                  int var19 = var17 >> 4;
                  if (var18 != var8 || var19 != var9) {
                     var8 = var18;
                     var9 = var19;
                     var10 = var4.method_8393(var18, var19);
                  }

                  if (var10) {
                     class_2680 var20 = var4.method_8320(new class_2338(var15, var16, var17));
                     int var21 = var20 == null ? -1 : blockIdx(var20);
                     int var22 = blockOfState[s.data[var14 * 4 + 3]];
                     int var23 = var21 == var22 ? 1 : (var21 != -1 && !replaceable(var20) ? 3 : 2);
                     byte var24 = st[var14];
                     if (var23 != var24) {
                        count(var14, var24, -1);
                        count(var14, (byte)var23, 1);
                        st[var14] = (byte)var23;
                        var11 = true;
                     }
                  }

                  if (++cursor >= s.count) {
                     cursor = 0;
                     passes++;
                     endOfPass();
                  }
               }

               int var29 = colTop.length;
               int var30 = Math.min(var29, Math.max(64, var0 / 3));
               var8 = Integer.MIN_VALUE;

               for (int var31 = 0; var31 < var30; var31++) {
                  int var32 = colCursor;
                  if (++colCursor >= var29) {
                     colCursor = 0;
                  }

                  int var33 = colTop[var32];
                  if (var33 >= 0) {
                     int var34 = var5 + s.data[var33 * 4];
                     int var35 = var6 + s.data[var33 * 4 + 1];
                     int var36 = var7 + s.data[var33 * 4 + 2];
                     int var37 = var34 >> 4;
                     int var38 = var36 >> 4;
                     if (var37 != var8 || var38 != var9) {
                        var8 = var37;
                        var9 = var38;
                        var10 = var4.method_8393(var37, var38);
                     }

                     if (var10) {
                        byte var39 = 1;
                        byte var40 = 0;

                        for (int var25 = 1; var25 <= 2; var25++) {
                           class_2338 var26 = new class_2338(var34, var35 + var25, var36);
                           if (coversMap(var4, var4.method_8320(var26), var26)) {
                              var39 = 2;
                              var40 = (byte)var25;
                              break;
                           }
                        }

                        if (var39 != colSt[var32]) {
                           if (colSt[var32] == 2) {
                              coveredTotal--;
                           }

                           if (var39 == 2) {
                              coveredTotal++;
                           }

                           colSt[var32] = var39;
                           var11 = true;
                        }

                        colDy[var32] = var40;
                     }
                  }
               }

               if (var11) {
                  version++;
               }
            } catch (Throwable var27) {
               worldOk = false;
               error = "Can't read blocks on this version: " + var27.getClass().getSimpleName();
            }
         }
      }
   }

   private static void endOfPass() {
      MapArt.Settings var0 = MapArt.settings();
      int var1 = s.count - okTotal;
      boolean var2 = var1 <= var0.beamAt;
      boolean var3 = var0.beamWrong && wrongTotal + coveredTotal <= 64;
      double[] var4 = G.game.playerPos();
      int var5 = ox();
      int var6 = oy();
      int var7 = oz();
      int var8 = 0;
      int var9 = -1;
      double var10 = Double.MAX_VALUE;

      for (int var12 = 0; var12 < s.count; var12++) {
         byte var13 = st[var12];
         if (var13 == 2 || var13 == 3) {
            if (var13 == 2) {
               double var14 = var5 + s.data[var12 * 4] + 0.5 - var4[0];
               double var16 = var6 + s.data[var12 * 4 + 1] + 0.5 - var4[1];
               double var18 = var7 + s.data[var12 * 4 + 2] + 0.5 - var4[2];
               double var20 = var14 * var14 + var16 * var16 + var18 * var18;
               if (var20 < var10) {
                  var10 = var20;
                  var9 = var12;
               }
            }

            if (var0.beams && var8 < beamCand.length) {
               if (var13 == 3) {
                  if (var3) {
                     beamCand[var8++] = var12;
                  }
               } else {
                  int var25 = itemOfState[s.data[var12 * 4 + 3]];
                  if (var2 || need[var25] - okN[var25] <= var0.beamAt) {
                     beamCand[var8++] = var12;
                  }
               }
            }
         }
      }

      if (var0.beams && var3) {
         for (int var23 = 0; var23 < colSt.length && var8 < beamCand.length; var23++) {
            if (colSt[var23] == 2) {
               beamCand[var8++] = -(var23 + 1);
            }
         }
      }

      beamCandN = var8;
      nearestMissing = var9;
      boolean var24 = okTotal == s.count && coveredTotal == 0;
      if (!var24) {
         sawUnfinished = true;
      } else if (s.count > 0 && sawUnfinished && !finishedSaid) {
         finishedSaid = true;

         try {
            G.game.chat("Map art finished: " + title() + ", all " + String.format(Locale.ROOT, "%,d", new Object[]{s.count}) + " blocks placed. GG!");
            G.game.playSound(true);
         } catch (Throwable var22) {
         }
      }
   }

   private static void refreshHave(long var0) {
      if (var0 - haveAt >= 250L) {
         haveAt = var0;
         HashMap var2 = new HashMap();

         try {
            class_310 var3 = class_310.method_1551();
            if (var3.field_1724 == null) {
               return;
            }

            class_1661 var4 = var3.field_1724.method_31548();

            for (int var5 = 0; var5 < var4.method_5439(); var5++) {
               class_1799 var6 = var4.method_5438(var5);
               if (var6 != null && !var6.method_7960()) {
                  add(var2, var6);

                  try {
                     for (class_1799 var8 : Compat.contents(var6)) {
                        if (var8 != null && !var8.method_7960()) {
                           add(var2, var8);
                        }
                     }
                  } catch (Throwable var9) {
                  }
               }
            }
         } catch (Throwable var10) {
         }

         have = var2;
      }
   }

   private static void add(Map<String, Integer> var0, class_1799 var1) {
      class_2960 var2 = class_7923.field_41178.method_10221(var1.method_7909());
      if (var2 != null) {
         var0.merge(var2.toString(), var1.method_7947(), Integer::sum);
      }
   }

   public static int have(String var0) {
      return (Integer)have.getOrDefault(var0, 0);
   }

   public static List<Object[]> rows() {
      ArrayList var0 = new ArrayList();
      boolean var1 = anchored();

      for (int var2 = 0; var2 < items.length; var2++) {
         var0.add(new Object[]{items[var2], need[var2], leftOf(var2), have(items[var2]), var1 ? okN[var2] : 0, var1 ? wrongN[var2] : 0});
      }

      var0.sort((var0x, var1x) -> var1x[2] != var0x[2] ? (Integer)var1x[2] - (Integer)var0x[2] : ((String)var0x[0]).compareTo((String)var1x[0]));
      return var0;
   }

   public static String shoppingList() {
      StringBuilder var0 = new StringBuilder("Map art: " + title() + "\n");

      for (Object[] var2 : rows()) {
         int var3 = (Integer)var2[2];
         if (var3 > 0) {
            int var4 = Math.max(0, var3 - (Integer)var2[3]);
            var0.append(MapArt.pretty((String)var2[0]))
               .append(": ")
               .append(String.format(Locale.ROOT, "%,d", new Object[]{var3}))
               .append(" (")
               .append(MapArt.breakdown(var3))
               .append(")");
            if (var4 > 0) {
               var0.append(", need ").append(String.format(Locale.ROOT, "%,d", new Object[]{var4})).append(" more");
            }

            var0.append('\n');
         }
      }

      return var0.toString();
   }

   public static void tickFromUi() {
      ensure();
      refreshHave(System.currentTimeMillis());
      scan(4000);
   }

   public static String anchorHere() {
      MapArt.Settings var0 = MapArt.settings();
      double[] var1 = G.game.playerPos();
      int var2 = Math.floorDiv((int)Math.floor(var1[0]) + 64, 128) * 128 - 64;
      int var3 = Math.floorDiv((int)Math.floor(var1[2]) + 64, 128) * 128 - 64;
      int var4 = (int)Math.floor(var1[1]);
      boolean var5 = s != null && s.hasNoobline();
      int var6 = var2;
      int var7 = var5 ? var3 - 1 : var3;
      int var8 = var4 - 1;
      int[] var10 = s == null ? null : align(var2, var3, var4);
      String var9;
      if (var10 != null && var10[3] >= 6) {
         var0.ox = var10[0];
         var0.oy = var10[1];
         var0.oz = var10[2];
         var9 = "Found your build: " + var10[3] + " of " + var10[4] + " checked blocks match";
      } else {
         var0.ox = var6;
         var0.oy = var8;
         var0.oz = var7;
         var9 = "Nothing built here yet, anchored to your map area at your feet. Press again after placing a few blocks to line it up.";
      }

      var0.anchored = true;
      MapArt.save();
      return var9;
   }

   private static int[] align(int var0, int var1, int var2) {
      try {
         class_310 var3 = class_310.method_1551();
         class_638 var4 = var3.field_1687;
         if (var4 != null && s != null && s.count != 0) {
            int var5 = MapArt.splitCols(s);
            int var6 = MapArt.splitRows(s);
            boolean var7 = s.hasNoobline();
            ArrayList var8 = new ArrayList();

            for (int var9 = 0; var9 < Math.min(var5, 4); var9++) {
               for (int var10 = 0; var10 < Math.min(var6, 4); var10++) {
                  for (int var11 = 0; var11 < 2; var11++) {
                     int var12 = var1 - var10 * 128 - (var7 ? 1 : 0) - (var11 == 0 ? 0 : (var7 ? -1 : 1));

                     for (int var13 = var2 - 96; var13 <= var2 + 40; var13++) {
                        var8.add(new int[]{var0 - var9 * 128, var13, var12, 0});
                     }
                  }
               }
            }

            int[] var18 = sample(160);
            int[] var19 = sample(800);

            for (int[] var22 : var8) {
               var22[3] = matches(var4, var22, var18);
            }

            var8.sort((var0x, var1x) -> var1x[3] - var0x[3]);
            int[] var21 = null;
            int var23 = -1;
            int var24 = 0;

            for (int var14 = 0; var14 < Math.min(12, var8.size()); var14++) {
               int[] var15 = (int[])var8.get(var14);
               if (var15[3] == 0) {
                  break;
               }

               int var16 = matches(var4, var15, var19);
               if (var16 > var23) {
                  var23 = var16;
                  var21 = var15;
                  var24 = var19.length;
               }
            }

            return var21 == null ? null : new int[]{var21[0], var21[1], var21[2], var23, var24};
         } else {
            return null;
         }
      } catch (Throwable var17) {
         return null;
      }
   }

   private static int[] sample(int var0) {
      var0 = Math.min(var0, s.count);
      int[] var1 = new int[var0];
      double var2 = (double)s.count / var0;

      for (int var4 = 0; var4 < var0; var4++) {
         var1[var4] = (int)Math.min(s.count - 1, Math.floor(var4 * var2 + var2 / 2.0));
      }

      return var1;
   }

   private static int matches(class_638 var0, int[] var1, int[] var2) {
      int var3 = 0;

      for (int var7 : var2) {
         int var8 = var1[0] + s.data[var7 * 4];
         int var9 = var1[1] + s.data[var7 * 4 + 1];
         int var10 = var1[2] + s.data[var7 * 4 + 2];
         if (var0.method_8393(var8 >> 4, var10 >> 4)) {
            class_2680 var11 = var0.method_8320(new class_2338(var8, var9, var10));
            if (var11 != null && blockIdx(var11) == blockOfState[s.data[var7 * 4 + 3]]) {
               var3++;
            }
         }
      }

      return var3;
   }

   private static void buildPicture() {
      colTop = new int[0];
      if (s != null && s.count != 0) {
         int var0 = Integer.MAX_VALUE;
         int var1 = Integer.MAX_VALUE;
         int var2 = Integer.MIN_VALUE;
         int var3 = Integer.MIN_VALUE;

         for (int var4 = 0; var4 < s.count; var4++) {
            var0 = Math.min(var0, s.data[var4 * 4]);
            var2 = Math.max(var2, s.data[var4 * 4]);
            var1 = Math.min(var1, s.data[var4 * 4 + 2]);
            var3 = Math.max(var3, s.data[var4 * 4 + 2]);
         }

         int var14 = var2 - var0 + 1;
         int var5 = var3 - var1 + 1;
         if ((long)var14 * var5 > 4000000L) {
            pvH = 0;
            pvW = 0;
         } else {
            pvOff = var5 % 128 == 1 ? 1 : 0;
            int[] var6 = new int[var14 * var5];
            int[] var7 = new int[var14 * var5];
            Arrays.fill(var6, -1);
            Arrays.fill(var7, Integer.MIN_VALUE);

            for (int var8 = 0; var8 < s.count; var8++) {
               int var9 = s.data[var8 * 4] - var0 + (s.data[var8 * 4 + 2] - var1) * var14;
               int var10 = s.data[var8 * 4 + 1];
               if (var10 > var7[var9]) {
                  var7[var9] = var10;
                  var6[var9] = var8;
               }
            }

            pvW = var14;
            pvH = Math.max(1, var5 - pvOff);
            colTop = new int[pvW * pvH];
            colShade = new byte[pvW * pvH];

            for (int var15 = 0; var15 < pvH; var15++) {
               for (int var16 = 0; var16 < var14; var16++) {
                  int var17 = var16 + (var15 + pvOff) * var14;
                  colTop[var16 + var15 * var14] = var6[var17];
                  byte var11 = 1;
                  int var12 = var17 - var14;
                  if (var6[var17] >= 0 && var12 >= 0 && var6[var12] >= 0) {
                     int var13 = var7[var17] - var7[var12];
                     var11 = (byte)(var13 > 0 ? 2 : (var13 < 0 ? 0 : 1));
                  }

                  colShade[var16 + var15 * var14] = (byte)var11;
               }
            }

            stateRgb = new int[s.palette.size()];
            Arrays.fill(stateRgb, Integer.MIN_VALUE);
         }
      } else {
         pvH = 0;
         pvW = 0;
      }
   }

   public static int pictureW() {
      return pvW;
   }

   public static int pictureH() {
      return pvH;
   }

   public static int pictureVersion() {
      return version;
   }

   public static int[] picture() {
      if (pvW != 0 && s != null) {
         int[] var0 = new int[pvW * pvH];
         boolean var1 = anchored();
         int[] var2 = new int[]{180, 220, 255};

         for (int var3 = 0; var3 < var0.length; var3++) {
            int var4 = colTop[var3];
            if (var4 < 0) {
               var0[var3] = -15395044;
            } else {
               int var5 = var3 % pvW;
               int var6 = var3 / pvW;
               if (var1 && var3 < colSt.length && colSt[var3] == 2) {
                  var0[var3] = (var5 + var6 & 1) == 0 ? -24765 : -2061771;
               } else {
                  int var7 = s.data[var4 * 4 + 3];
                  int var8 = stateRgb[var7];
                  if (var8 == Integer.MIN_VALUE) {
                     var8 = mapRgb((String)s.palette.get(var7));
                     if (var8 < 0) {
                        var8 = 8421504;
                     }

                     stateRgb[var7] = var8;
                  }

                  int var9 = var2[colShade[var3]];
                  byte var10 = var1 ? st[var4] : 1;
                  if (var10 == 2) {
                     var0[var3] = (var5 + var6 & 1) == 0 ? -14539476 : -14934235;
                  } else if (var10 == 3) {
                     var0[var3] = (var5 + var6 & 1) == 0 ? -2079430 : -4705237;
                  } else {
                     if (var10 == 0) {
                        var9 = var9 * 45 / 100;
                     }

                     int var11 = (var8 >> 16 & 0xFF) * var9 / 255;
                     int var12 = (var8 >> 8 & 0xFF) * var9 / 255;
                     int var13 = (var8 & 0xFF) * var9 / 255;
                     var0[var3] = 0xFF000000 | var11 << 16 | var12 << 8 | var13;
                  }
               }
            }
         }

         return var0;
      } else {
         return null;
      }
   }

   private static boolean candPos(int var0, int[] var1) {
      if (var0 < 0) {
         int var2 = -var0 - 1;
         if (var2 < colSt.length && colSt[var2] == 2) {
            int var3 = colTop[var2];
            var1[0] = ox() + s.data[var3 * 4];
            var1[1] = oy() + s.data[var3 * 4 + 1] + Math.max(1, colDy[var2]);
            var1[2] = oz() + s.data[var3 * 4 + 2];
            return true;
         } else {
            return false;
         }
      } else if (var0 < st.length && (st[var0] == 2 || st[var0] == 3)) {
         var1[0] = ox() + s.data[var0 * 4];
         var1[1] = oy() + s.data[var0 * 4 + 1];
         var1[2] = oz() + s.data[var0 * 4 + 2];
         return true;
      } else {
         return false;
      }
   }

   public static void world(WorldGfx var0) {
      try {
         MapArt.Settings var1 = MapArt.settings();
         syncLitematica();
         if (!var1.pinOn || !var1.beams || !anchored() || s == null || !ready() || passes == 0 || beamCandN == 0) {
            return;
         }

         double var2 = var0.camX();
         double var4 = var0.camZ();
         int[] var6 = new int[3];
         int var7 = 0;

         for (int var8 = 0; var8 < beamCandN; var8++) {
            int var9 = beamCand[var8];
            if (candPos(var9, var6)) {
               double var10 = var6[0] + 0.5 - var2;
               double var12 = var6[2] + 0.5 - var4;
               double var14 = var10 * var10 + var12 * var12;
               if (var7 < 48) {
                  chosen[var7] = var9;
                  chosenD[var7] = var14;
                  var7++;
               } else {
                  int var16 = 0;

                  for (int var17 = 1; var17 < 48; var17++) {
                     if (chosenD[var17] > chosenD[var16]) {
                        var16 = var17;
                     }
                  }

                  if (var14 < chosenD[var16]) {
                     chosen[var16] = var9;
                     chosenD[var16] = var14;
                  }
               }
            }
         }

         if (var7 == 0) {
            return;
         }

         Beam.begin(var0);

         for (int var19 = 0; var19 < var7; var19++) {
            int var20 = chosen[var19];
            if (candPos(var20, var6)) {
               int var21;
               if (var20 < 0) {
                  var21 = -425955;
               } else if (st[var20] == 3) {
                  var21 = -2082256;
               } else if (var1.beamColor == 1) {
                  int var11 = mapRgb((String)s.palette.get(s.data[var20 * 4 + 3]));
                  var21 = var11 < 0 ? -1 : 0xFF000000 | var11;
               } else {
                  var21 = -1;
               }

               Beam.draw(var0, var6[0], var6[1], var6[2], var21, Math.sqrt(chosenD[var19]));
            }
         }
      } catch (Throwable var18) {
      }
   }

   public static void draw(Gfx var0) {
      try {
         MapArt.Settings var1 = MapArt.settings();
         syncLitematica();
         if (!var1.pinOn) {
            return;
         }

         class_310 var2 = class_310.method_1551();
         if (var2.field_1724 == null || Compat.hudHidden()) {
            return;
         }

         if (key().isEmpty()) {
            if (litMode()) {
               renderWaiting(var0, var1);
            }

            return;
         }

         ensure();
         refreshHave(System.currentTimeMillis());
         scan(3000);
         render(var0, var1);
      } catch (Throwable var3) {
      }
   }

   private static String direction(int var0) {
      double[] var1 = G.game.playerPos();
      double[] var2 = G.game.playerLook();
      double var3 = ox() + s.data[var0 * 4] + 0.5 - var1[0];
      double var5 = oz() + s.data[var0 * 4 + 2] + 0.5 - var1[2];
      double var7 = oy() + s.data[var0 * 4 + 1] - Math.floor(var1[1]);
      double var9 = Math.hypot(var2[0], var2[2]);
      double var11 = var9 < 1.0E-4 ? 0.0 : var2[0] / var9;
      double var13 = var9 < 1.0E-4 ? 1.0 : var2[2] / var9;
      double var15 = var3 * var11 + var5 * var13;
      double var17 = var3 * -var13 + var5 * var11;
      double var19 = Math.toDegrees(Math.atan2(var17, var15));
      int var21 = Math.floorMod(Math.round(var19 / 45.0), 8);
      double var22 = Math.hypot(var3, var5);
      String var24 = Math.abs(var7) >= 2.0 ? (var7 > 0.0 ? " up " + (int)var7 : " down " + (int)(-var7)) : "";
      return (var22 < 1.5 ? "here" : ARROWS[var21] + " " + (int)Math.round(var22) + "m") + var24;
   }

   private static int hudX(Gfx var0, MapArt.Settings var1, int var2) {
      return (var1.corner & 1) == 1 ? var0.width() - var2 - 4 : 4;
   }

   private static int hudY(Gfx var0, MapArt.Settings var1, int var2) {
      return (var1.corner & 2) == 2 ? var0.height() - var2 - 40 : 24;
   }

   private static void box(Gfx var0, int var1, int var2, int var3, int var4, int var5) {
      int var6 = -1005711082;
      var0.fill(var1 + 2, var2, var1 + var3 - 2, var2 + 1, var6);
      var0.fill(var1 + 1, var2 + 1, var1 + var3 - 1, var2 + 2, var6);
      var0.fill(var1, var2 + 2, var1 + var3, var2 + var4 - 2, var6);
      var0.fill(var1 + 1, var2 + var4 - 2, var1 + var3 - 1, var2 + var4 - 1, var6);
      var0.fill(var1 + 2, var2 + var4 - 1, var1 + var3 - 2, var2 + var4, var6);
      var0.fill(var1 + 3, var2 + 1, var1 + var3 - 3, var2 + 2, 520093695);
      var0.fill(var1 + 1, var2 + 3, var1 + 3, var2 + var4 - 3, var5);
   }

   private static void renderWaiting(Gfx var0, MapArt.Settings var1) {
      short var2 = 170;
      byte var3 = 26;
      int var4 = hudX(var0, var1, var2);
      int var5 = hudY(var0, var1, var3);
      box(var0, var4, var5, var2, var3, -11546171);
      var0.text("Map art", var4 + 7, var5 + 4, -1, true);
      var0.text("LITEMATICA", var4 + var2 - 5 - var0.textWidth("LITEMATICA"), var5 + 4, -11546171, true);
      var0.text(fit(var0, "Load + place your schematic", var2 - 12), var4 + 7, var5 + 15, -7628632, true);
   }

   private static void render(Gfx var0, MapArt.Settings var1) {
      short var2 = 206;
      List var3 = rows();
      int var4 = 0;

      for (Object[] var6 : var3) {
         if (var4 < var1.pinRows && (Integer)var6[2] > 0) {
            var4++;
         }
      }

      boolean var35 = anchored();
      boolean var36 = s != null && var35 && (wrongTotal > 0 || coveredTotal > 0 || misaligned());
      boolean var7 = s != null && var35 && passes > 0 && nearestMissing >= 0 && nearestMissing < st.length && st[nearestMissing] == 2;
      boolean var8 = s != null && !var35;
      int var9 = 32 + (var36 ? 10 : 0) + (var7 ? 12 : 0) + (var8 ? 10 : 0) + var4 * 11 + (s == null ? 10 : 0) + (var4 > 0 ? 3 : 0);
      int var10 = hudX(var0, var1, var2);
      int var11 = hudY(var0, var1, var9);
      int var12 = lit != null ? -11546171 : -4944641;
      box(var0, var10, var11, var2, var9, var12);
      String var13 = lit != null ? "LITEMATICA" : (var35 ? "ANCHORED" : "NOT ANCHORED");
      int var14 = var0.textWidth(var13);
      String var15 = s == null ? (error != null ? "Map art: error" : "Map art: loading...") : title();
      var0.text(fit(var0, var15, var2 - 14 - var14 - 6), var10 + 7, var11 + 4, -1, true);
      var0.text(var13, var10 + var2 - 5 - var14, var11 + 4, var35 ? var12 : -19372, true);
      if (s == null) {
         if (error != null) {
            var0.text(fit(var0, error, var2 - 12), var10 + 7, var11 + 16, -38037, true);
         }
      } else {
         int var16 = total();
         int var17 = var35 ? okTotal : 0;
         float var18 = var16 == 0 ? 0.0F : var17 * 100.0F / var16;
         String var19 = var35
            ? String.format(Locale.ROOT, "%,d / %,d placed", new Object[]{var17, var16}) + (passes == 0 ? "  checking..." : "")
            : String.format(Locale.ROOT, "%,d blocks to place", new Object[]{var16});
         String var20 = var35 ? String.format(Locale.ROOT, "%.0f%%", new Object[]{Math.floor(var18)}) : "";
         var0.text(fit(var0, var19, var2 - 20 - var0.textWidth(var20)), var10 + 7, var11 + 15, -4668208, true);
         if (var35) {
            var0.text(var20, var10 + var2 - 5 - var0.textWidth(var20), var11 + 15, var18 >= 100.0F ? -11087004 : -1, true);
         }

         int var21 = var11 + 26;
         var0.fill(var10 + 7, var21, var10 + var2 - 5, var21 + 3, 1358954495);
         int var22 = Math.round((var2 - 12) * Math.min(100.0F, var18) / 100.0F);
         var0.fill(var10 + 7, var21, var10 + 7 + var22, var21 + 3, -11087004);
         if (var35 && wrongTotal > 0) {
            int var23 = Math.max(1, Math.round((var2 - 12) * ((float)wrongTotal / var16)));
            var0.fill(var10 + 7 + var22, var21, Math.min(var10 + var2 - 5, var10 + 7 + var22 + var23), var21 + 3, -2079430);
         }

         int var37 = var11 + 33;
         if (var8) {
            var0.text(fit(var0, "Anchor it: Map Art > Pin > Anchor here", var2 - 12), var10 + 7, var37, -19372, true);
            var37 += 10;
         }

         if (var36) {
            String var24;
            if (misaligned()) {
               var24 = "Doesn't line up with what's built" + (lit == null ? " - re-anchor" : "");
            } else {
               StringBuilder var25 = new StringBuilder();
               if (wrongTotal > 0) {
                  var25.append(String.format(Locale.ROOT, "%,d wrong", new Object[]{wrongTotal}));
               }

               if (coveredTotal > 0) {
                  var25.append(var25.length() > 0 ? ", " : "").append(String.format(Locale.ROOT, "%,d on top of the art", new Object[]{coveredTotal}));
               }

               var24 = var25.toString();
            }

            var0.text(fit(var0, var24, var2 - 12), var10 + 7, var37, wrongTotal <= 0 && !misaligned() ? -19372 : -34194, true);
            var37 += 10;
         }

         if (var7) {
            String var38 = items[itemOfState[s.data[nearestMissing * 4 + 3]]];
            String var40 = direction(nearestMissing);
            int var26 = var0.textWidth(var40);
            var0.text("Next", var10 + 7, var37 + 1, -7628632, true);
            if (!ItemIcons.draw(var0, var38, var10 + 31, var37, 10)) {
               var0.fill(var10 + 33, var37 + 2, var10 + 39, var37 + 8, MapArt.swatch(var38));
            }

            var0.text(fit(var0, MapArt.pretty(var38), var2 - 56 - var26), var10 + 44, var37 + 1, -1511950, true);
            var0.text(var40, var10 + var2 - 5 - var26, var37 + 1, -10138, true);
            var37 += 12;
         }

         if (var4 > 0) {
            var0.fill(var10 + 7, var37, var10 + var2 - 5, var37 + 1, 620756991);
            var37 += 3;
         }

         int var39 = 0;

         for (Object[] var42 : var3) {
            if (var39 >= var1.pinRows) {
               break;
            }

            int var27 = (Integer)var42[2];
            if (var27 > 0) {
               String var28 = (String)var42[0];
               int var29 = (Integer)var42[3];
               if (!ItemIcons.draw(var0, var28, var10 + 6, var37 - 1, 10)) {
                  var0.fill(var10 + 8, var37 + 1, var10 + 14, var37 + 7, MapArt.swatch(var28));
               }

               String var30 = MapArt.breakdownShort(var27);
               String var31 = String.format(Locale.ROOT, "%,d", new Object[]{var27}) + (var30.isEmpty() ? "" : " §7" + var30);
               String var32 = String.format(Locale.ROOT, "%,d", new Object[]{var29});
               int var33 = var0.textWidth(var31);
               int var34 = var0.textWidth(var32);
               var0.text(var32, var10 + var2 - 5 - var34, var37, var29 >= var27 ? -11087004 : -30107, true);
               var0.text(var31, var10 + var2 - 12 - var34 - var33, var37, var27 <= var1.beamAt && var35 ? -10138 : -1, true);
               var0.text(fit(var0, MapArt.pretty(var28), var2 - 34 - var34 - var33), var10 + 19, var37, -2235414, true);
               var37 += 11;
               var39++;
            }
         }
      }
   }

   private static String fit(Gfx var0, String var1, int var2) {
      if (var0.textWidth(var1) <= var2) {
         return var1;
      }

      while (var1.length() > 1 && var0.textWidth(var1 + "...") > var2) {
         var1 = var1.substring(0, var1.length() - 1);
      }

      return var1 + "...";
   }
}
