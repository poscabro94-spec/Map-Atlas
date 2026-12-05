package com.mapatlas;

import com.mapatlas.core.G;
import com.mapatlas.core.MapArt;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

public final class LitematicaLink {
   private static Boolean present;
   private static String lastError;
   private static List<LitematicaLink.Placement> cache = new ArrayList();
   private static long cacheAt;
   private static int total;
   private static final String DM = "fi.dy.masa.litematica.data.DataManager";
   private static final Map<String, Method> METHODS = new ConcurrentHashMap();

   private LitematicaLink() {
   }

   public static boolean installed() {
      if (present == null) {
         try {
            Class.forName("fi.dy.masa.litematica.data.DataManager");
            present = true;
         } catch (Throwable var1) {
            present = false;
         }
      }

      return present;
   }

   public static String error() {
      return lastError;
   }

   public static int total() {
      return total;
   }

   private static Object call(Object var0, String var1) throws Exception {
      Method var2 = find(var0.getClass(), var1, 0);
      return var2.invoke(var0, new Object[0]);
   }

   private static Object call(Object var0, String var1, Object var2) throws Exception {
      Method var3 = find(var0.getClass(), var1, 1);
      return var3.invoke(var0, new Object[]{var2});
   }

   private static Method find(Class<?> var0, String var1, int var2) throws NoSuchMethodException {
      String var3 = var0.getName() + "#" + var1 + "/" + var2;
      Method var4 = (Method)METHODS.get(var3);
      if (var4 != null) {
         return var4;
      }

      for (Class var5 = var0; var5 != null && var4 == null; var5 = var5.getSuperclass()) {
         for (Method var9 : var5.getDeclaredMethods()) {
            if (var9.getName().equals(var1) && var9.getParameterCount() == var2 && !var9.isBridge()) {
               var4 = var9;
               break;
            }
         }
      }

      if (var4 == null) {
         for (Method var14 : var0.getMethods()) {
            if (var14.getName().equals(var1) && var14.getParameterCount() == var2) {
               var4 = var14;
               break;
            }
         }
      }

      if (var4 == null) {
         throw new NoSuchMethodException(var0.getSimpleName() + "." + var1);
      }

      try {
         var4.setAccessible(true);
      } catch (Throwable var10) {
      }

      METHODS.put(var3, var4);
      return var4;
   }

   static int[] xyz(Object var0) throws Exception {
      return new int[]{coord(var0, "method_10263", "getX"), coord(var0, "method_10264", "getY"), coord(var0, "method_10260", "getZ")};
   }

   private static int coord(Object var0, String var1, String var2) throws Exception {
      Method var3;
      try {
         var3 = var0.getClass().getMethod(var1, new Class[0]);
      } catch (NoSuchMethodException var5) {
         var3 = var0.getClass().getMethod(var2, new Class[0]);
      }

      return ((Number)var3.invoke(var0, new Object[0])).intValue();
   }

   private static int ordinal(Object var0) {
      return var0 instanceof Enum var1 ? var1.ordinal() : 0;
   }

   private static Object manager() throws Exception {
      Class var0 = Class.forName("fi.dy.masa.litematica.data.DataManager");
      return var0.getMethod("getSchematicPlacementManager", new Class[0]).invoke(null, new Object[0]);
   }

   private static LitematicaLink.Placement read(Object var0, Object var1, double[] var2) {
      try {
         if (call(var0, "isEnabled") instanceof Boolean var4 && !var4) {
            return null;
         } else {
            Object var32 = null;

            try {
               var32 = call(var0, "getSchematicFile");
            } catch (Throwable var29) {
            }

            Path var5 = var32 == null ? null : (var32 instanceof Path var6 ? var6 : Path.of(var32.toString(), new String[0]));
            int[] var33 = xyz(call(var0, "getOrigin"));
            int var7 = 0;
            int var8 = 0;

            try {
               var7 = ordinal(call(var0, "getRotation"));
            } catch (Throwable var28) {
            }

            try {
               var8 = ordinal(call(var0, "getMirror"));
            } catch (Throwable var27) {
            }

            String var9 = String.valueOf(call(var0, "getName"));
            double var10 = var33[0];
            double var12 = var33[1];
            double var14 = var33[2];

            try {
               Object var16 = call(var0, "getEclosingBox");
               if (var16 != null) {
                  int[] var17 = xyz(call(var16, "getPos1"));
                  int[] var18 = xyz(call(var16, "getPos2"));
                  var10 = (var17[0] + var18[0]) / 2.0;
                  var12 = (var17[1] + var18[1]) / 2.0;
                  var14 = (var17[2] + var18[2]) / 2.0;
               }
            } catch (Throwable var26) {
            }

            double var35 = Math.sqrt((var10 - var2[0]) * (var10 - var2[0]) + (var14 - var2[2]) * (var14 - var2[2]));
            StringBuilder var36 = new StringBuilder();
            var36.append(System.identityHashCode(var0)).append('|');

            try {
               var36.append(System.identityHashCode(call(var0, "getSchematic"))).append('|');
            } catch (Throwable var25) {
            }

            var36.append(var33[0]).append(',').append(var33[1]).append(',').append(var33[2]).append('|').append(var7).append('|').append(var8);
            int var19 = 0;

            try {
               Object var20 = call(var0, "getAllSubRegionsPlacements");
               if (var20 instanceof Iterable) {
                  for (Object var23 : (Iterable)var20) {
                     var19++;
                     int[] var24 = xyz(call(var23, "getPos"));
                     var36.append('|')
                        .append(call(var23, "getName"))
                        .append(var24[0])
                        .append(',')
                        .append(var24[1])
                        .append(',')
                        .append(var24[2])
                        .append(ordinal(call(var23, "getRotation")))
                        .append(ordinal(call(var23, "getMirror")))
                        .append(call(var23, "isEnabled"));
                  }
               }
            } catch (Throwable var30) {
            }

            return new LitematicaLink.Placement(var0, var36.toString(), var9, var5, var33[0], var33[1], var33[2], var7, var8, var0 == var1, var35, var19);
         }
      } catch (Throwable var31) {
         lastError = var31.getClass().getSimpleName() + (var31.getMessage() == null ? "" : ": " + var31.getMessage());
         return null;
      }
   }

   public static List<LitematicaLink.Placement> list() {
      long var0 = System.currentTimeMillis();
      if (var0 - cacheAt < 400L) {
         return cache;
      }

      cacheAt = var0;
      ArrayList var2 = new ArrayList();
      if (!installed()) {
         cache = var2;
         total = 0;
         return var2;
      }

      try {
         Object var3 = manager();
         if (var3 == null) {
            cache = var2;
            total = 0;
            return var2;
         }

         Object var4 = null;

         try {
            var4 = call(var3, "getSelectedSchematicPlacement");
         } catch (Throwable var13) {
         }

         Object var5 = call(var3, "getAllSchematicsPlacements");
         double[] var6 = G.game.playerPos();
         int var7 = 0;
         String var8 = null;
         if (var5 instanceof Iterable) {
            for (Object var11 : (Iterable)var5) {
               var7++;
               lastError = null;
               LitematicaLink.Placement var12 = read(var11, var4, var6);
               if (var12 != null) {
                  var2.add(var12);
               } else if (lastError != null) {
                  var8 = lastError;
               }
            }
         }

         total = var7;
         lastError = var8;
         var2.sort((var0x, var1) -> var0x.selected() != var1.selected() ? (var0x.selected() ? -1 : 1) : Double.compare(var0x.dist(), var1.dist()));
      } catch (Throwable var14) {
         lastError = var14.getClass().getSimpleName() + (var14.getMessage() == null ? "" : ": " + var14.getMessage());
      }

      cache = var2;
      return var2;
   }

   public static LitematicaLink.Placement pick(String var0, LitematicaLink.Placement var1) {
      List var2 = list();
      if (var2.isEmpty()) {
         return null;
      }

      if (var0 != null && !var0.isEmpty()) {
         if (var1 != null && var1.pickId().equals(var0)) {
            for (LitematicaLink.Placement var4 : var2) {
               if (var4.handle() == var1.handle()) {
                  return var4;
               }
            }
         }

         for (LitematicaLink.Placement var9 : var2) {
            if (var9.pickId().equals(var0)) {
               return var9;
            }
         }
      }

      for (LitematicaLink.Placement var10 : var2) {
         if (var10.selected()) {
            return var10;
         }
      }

      if (var1 != null) {
         for (LitematicaLink.Placement var11 : var2) {
            if (var11.handle() == var1.handle()) {
               return var11;
            }
         }
      }

      LitematicaLink.Placement var8 = (LitematicaLink.Placement)var2.get(0);
      return var8.dist() <= 256.0 ? var8 : null;
   }

   public static boolean same(LitematicaLink.Placement var0, LitematicaLink.Placement var1) {
      return var0 != null && var1 != null && var0.handle() == var1.handle();
   }

   static void transform(int[] var0, int var1, int var2) {
      int var3 = var0[0];
      int var4 = var0[2];
      if (var1 == 1) {
         var4 = -var4;
      } else if (var1 == 2) {
         var3 = -var3;
      }

      switch (var2 & 3) {
         case 1:
            var0[0] = -var4;
            var0[2] = var3;
            break;
         case 2:
            var0[0] = -var3;
            var0[2] = -var4;
            break;
         case 3:
            var0[0] = var4;
            var0[2] = -var3;
            break;
         default:
            var0[0] = var3;
            var0[2] = var4;
      }
   }

   private static boolean airLike(String var0) {
      return var0.equals("minecraft:air") || var0.equals("minecraft:cave_air") || var0.equals("minecraft:void_air") || var0.equals("minecraft:structure_void");
   }

   static String blockIdOf(Object var0) {
      class_2960 var1 = class_7923.field_41175.method_10221(((class_2680)var0).method_26204());
      return String.valueOf(var1);
   }

   public static MapArt.Structure blocks(LitematicaLink.Placement var0) throws Exception {
      Object var1 = var0.handle();
      Object var2 = call(var1, "getSchematic");
      if (var2 == null) {
         throw new IllegalStateException("Litematica has no schematic for this placement");
      }

      if (call(var2, "getAreaSizes") instanceof Map var4 && !var4.isEmpty()) {
         MapArt.Structure var5 = new MapArt.Structure();
         var5.name = var0.name();
         IdentityHashMap var6 = new IdentityHashMap();
         HashMap var7 = new HashMap();
         int var8 = var0.rotation();
         int var9 = var0.mirror();
         long var10 = 0L;

         for (Object var13 : var4.values()) {
            int[] var14 = xyz(var13);
            var10 += (long)Math.abs(var14[0]) * Math.abs(var14[1]) * Math.abs(var14[2]);
         }

         if (var10 > 48000000L) {
            throw new IllegalStateException(String.format(Locale.ROOT, "too big to track (%,d blocks of space)", new Object[]{var10}));
         }

         int[] var51 = new int[3];
         int var52 = Integer.MAX_VALUE;
         int var53 = Integer.MAX_VALUE;
         int var15 = Integer.MAX_VALUE;
         int var16 = Integer.MIN_VALUE;
         int var17 = Integer.MIN_VALUE;
         int var18 = Integer.MIN_VALUE;

         for (Entry var20 : var4.entrySet()) {
            String var21 = String.valueOf(var20.getKey());
            Object var22 = call(var1, "getRelativeSubRegionPlacement", var21);
            if (var22 != null && (!(call(var22, "isEnabled") instanceof Boolean var24) || var24)) {
               int[] var54 = xyz(call(var22, "getPos"));
               int[] var25 = xyz(var20.getValue());
               int[] var26 = new int[]{
                  var54[0] + (var25[0] >= 0 ? var25[0] - 1 : var25[0] + 1),
                  var54[1] + (var25[1] >= 0 ? var25[1] - 1 : var25[1] + 1),
                  var54[2] + (var25[2] >= 0 ? var25[2] - 1 : var25[2] + 1)
               };
               int[] var27 = new int[]{Math.min(var54[0], var26[0]), Math.min(var54[1], var26[1]), Math.min(var54[2], var26[2])};
               int var28 = ordinal(call(var22, "getRotation"));
               int var29 = ordinal(call(var22, "getMirror"));
               int[] var30 = (int[])var54.clone();
               transform(var30, var9, var8);
               Object var31 = call(var2, "getSubRegionContainer", var21);
               if (var31 != null) {
                  int[] var32 = xyz(call(var31, "getSize"));
                  int var33 = Math.abs(var32[0]);
                  int var34 = Math.abs(var32[1]);
                  int var35 = Math.abs(var32[2]);
                  Method var36 = var31.getClass().getMethod("get", new Class[]{int.class, int.class, int.class});
                  MethodHandle var37 = null;

                  try {
                     var37 = MethodHandles.publicLookup()
                        .unreflect(var36)
                        .asType(MethodType.methodType(Object.class, Object.class, new Class[]{int.class, int.class, int.class}));
                  } catch (Throwable var50) {
                  }

                  int var38 = var27[0] - var54[0];
                  int var39 = var27[1] - var54[1];
                  int var40 = var27[2] - var54[2];

                  for (int var41 = 0; var41 < var34; var41++) {
                     for (int var42 = 0; var42 < var35; var42++) {
                        for (int var43 = 0; var43 < var33; var43++) {
                           Object var44;
                           try {
                              var44 = var37 != null
                                 ? (Object)var37.invokeExact(var31, var43, var41, var42)
                                 : var36.invoke(var31, new Object[]{var43, var41, var42});
                           } catch (Throwable var49) {
                              throw new IllegalStateException("couldn't read block " + var43 + "," + var41 + "," + var42 + ": " + var49);
                           }

                           if (var44 != null) {
                              Integer var45 = (Integer)var6.get(var44);
                              if (var45 == null) {
                                 String var46 = blockIdOf(var44);
                                 if (airLike(var46)) {
                                    var45 = -1;
                                 } else {
                                    var45 = (Integer)var7.get(var46);
                                    if (var45 == null) {
                                       var45 = var5.state(var46);
                                       var7.put(var46, var45);
                                    }
                                 }

                                 var6.put(var44, var45);
                              }

                              if (var45 >= 0) {
                                 if (var5.count >= 6000000) {
                                    throw new IllegalStateException("too big to track (over 6 million blocks)");
                                 }

                                 var51[0] = var38 + var43;
                                 var51[1] = var39 + var41;
                                 var51[2] = var40 + var42;
                                 transform(var51, var9, var8);
                                 transform(var51, var29, var28);
                                 int var55 = var51[0] + var30[0] + var0.ox();
                                 int var47 = var51[1] + var30[1] + var0.oy();
                                 int var48 = var51[2] + var30[2] + var0.oz();
                                 var5.add(var55, var47, var48, var45);
                                 if (var55 < var52) {
                                    var52 = var55;
                                 }

                                 if (var47 < var53) {
                                    var53 = var47;
                                 }

                                 if (var48 < var15) {
                                    var15 = var48;
                                 }

                                 if (var55 > var16) {
                                    var16 = var55;
                                 }

                                 if (var47 > var17) {
                                    var17 = var47;
                                 }

                                 if (var48 > var18) {
                                    var18 = var48;
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         if (var5.count == 0) {
            var5.sx = var5.sy = var5.sz = 0;
            return var5;
         } else {
            var5.sx = var16 - var52 + 1;
            var5.sy = var17 - var53 + 1;
            var5.sz = var18 - var15 + 1;
            return var5;
         }
      } else {
         throw new IllegalStateException("schematic has no regions");
      }
   }

   public record Placement(
      Object handle, String key, String name, Path file, int ox, int oy, int oz, int rotation, int mirror, boolean selected, double dist, int regions
   ) {
      public String pickId() {
         return this.name + "|" + (this.file == null ? "" : this.file.getFileName());
      }
   }
}
