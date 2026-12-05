package com.mapatlas;

import com.mapatlas.compat.Compat;
import com.mapatlas.core.Find;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_1799;
import net.minecraft.class_1806;
import net.minecraft.class_9209;
import net.minecraft.class_9334;

public final class Containers {
   private static final int MAX_DEPTH = 4;
   private static final Map<class_1799, Boolean> TARGET_CACHE = new IdentityHashMap();
   private static int cacheVersion = -1;
   private static long cacheBorn;

   private Containers() {
   }

   public static int mapId(class_1799 var0) {
      if (var0 != null && !var0.method_7960() && var0.method_7909() instanceof class_1806) {
         class_9209 var1 = (class_9209)var0.method_58694(class_9334.field_49646);
         return var1 == null ? -1 : var1.comp_2315();
      } else {
         return -1;
      }
   }

   public static void collect(class_1799 var0, List<Integer> var1, int var2) {
      if (var0 != null && !var0.method_7960() && var2 <= 4) {
         int var3 = mapId(var0);
         if (var3 >= 0) {
            var1.add(var3);
         } else {
            List var4 = Compat.contents(var0);
            if (var4 != null) {
               for (class_1799 var6 : var4) {
                  collect(var6, var1, var2 + 1);
               }
            }
         }
      }
   }

   private static boolean scan(class_1799 var0, int var1) {
      if (var0 != null && !var0.method_7960() && var1 <= 4) {
         int var2 = mapId(var0);
         if (var2 >= 0) {
            return Find.isTarget(var2);
         }

         List var3 = Compat.contents(var0);
         if (var3 == null) {
            return false;
         }

         for (class_1799 var5 : var3) {
            if (scan(var5, var1 + 1)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean hasTarget(class_1799 var0) {
      if (Find.active() && var0 != null && !var0.method_7960()) {
         int var1 = mapId(var0);
         if (var1 >= 0) {
            return Find.isTarget(var1);
         }

         long var2 = System.currentTimeMillis();
         if (cacheVersion != Find.version() || var2 - cacheBorn > 1500L || TARGET_CACHE.size() > 4096) {
            TARGET_CACHE.clear();
            cacheVersion = Find.version();
            cacheBorn = var2;
         }

         Boolean var4 = (Boolean)TARGET_CACHE.get(var0);
         if (var4 == null) {
            var4 = scan(var0, 0);
            TARGET_CACHE.put(var0, var4);
         }

         return var4;
      } else {
         return false;
      }
   }

   public static List<Integer> mapsIn(class_1799 var0) {
      ArrayList var1 = new ArrayList();
      collect(var0, var1, 0);
      return var1;
   }
}
