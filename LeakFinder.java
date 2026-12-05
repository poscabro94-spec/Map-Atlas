package com.mapatlas;

import com.mapatlas.compat.Compat;
import com.mapatlas.core.Find;
import com.mapatlas.core.G;
import com.mapatlas.core.Gfx;
import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_7923;

public final class LeakFinder {
   public static final int GLOW = -45096;
   private static final List<LeakFinder.Art> ARTS = new ArrayList();
   private static final Map<Integer, LeakFinder.Hit> BY_ID = new LinkedHashMap();
   private static boolean loaded;
   public static boolean glowAll = true;
   private static final Map<class_1799, Boolean> CACHE = new IdentityHashMap();
   private static long cacheAt;

   private LeakFinder() {
   }

   private static Path file() {
      return G.game.configDir().resolve("mapatlas-leaks.tsv");
   }

   public static List<LeakFinder.Art> arts() {
      load();
      return ARTS;
   }

   public static LeakFinder.Hit find(int var0) {
      load();
      return (LeakFinder.Hit)BY_ID.get(var0);
   }

   private static void reindex() {
      BY_ID.clear();

      for (LeakFinder.Art var1 : ARTS) {
         for (int[] var3 : var1.maps) {
            BY_ID.putIfAbsent(var3[2], new LeakFinder.Hit(var1, var3[0], var3[1], var3[2]));
         }
      }

      CACHE.clear();
   }

   private static String clean(String var0) {
      return var0 == null ? "" : var0.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
   }

   public static void load() {
      if (!loaded) {
         loaded = true;
         ARTS.clear();

         try {
            Path var0 = file();
            if (Files.exists(var0, new LinkOption[0])) {
               LeakFinder.Art var1 = null;

               for (String var3 : Files.readAllLines(var0)) {
                  String[] var4 = var3.split("\t", -1);

                  try {
                     switch (var4[0]) {
                        case "G":
                           glowAll = Boolean.parseBoolean(var4[1]);
                           break;
                        case "A":
                           var1 = new LeakFinder.Art(var4[1]);
                           var1.glow = var4.length < 3 || Boolean.parseBoolean(var4[2]);
                           if (var4.length > 3) {
                              try {
                                 var1.wide = Integer.parseInt(var4[3]);
                              } catch (Exception var8) {
                              }
                           }

                           ARTS.add(var1);
                           break;
                        case "B":
                           if (var1 != null && var4.length >= 3 && !var4[2].isEmpty()) {
                              var1.buyers.put(Integer.parseInt(var4[1]), var4[2]);
                           }
                           break;
                        case "M":
                           if (var1 != null) {
                              var1.maps.add(new int[]{Integer.parseInt(var4[1]), Integer.parseInt(var4[2]), Integer.parseInt(var4[3])});
                           }
                     }
                  } catch (Exception var9) {
                  }
               }
            }
         } catch (Exception var10) {
            System.err.println("[Map Atlas] leak finder load: " + var10);
         }

         reindex();
      }
   }

   public static void save() {
      reindex();

      try {
         Files.createDirectories(file().getParent(), new FileAttribute[0]);
         BufferedWriter var0 = Files.newBufferedWriter(file(), new OpenOption[0]);

         try {
            var0.write("G\t" + glowAll + "\n");

            for (LeakFinder.Art var2 : ARTS) {
               var0.write("A\t" + clean(var2.name) + "\t" + var2.glow + "\t" + var2.wide + "\n");

               for (Entry var4 : var2.buyers.entrySet()) {
                  if (!((String)var4.getValue()).isBlank()) {
                     var0.write("B\t" + var4.getKey() + "\t" + clean((String)var4.getValue()) + "\n");
                  }
               }

               for (int[] var9 : var2.maps) {
                  var0.write("M\t" + var9[0] + "\t" + var9[1] + "\t" + var9[2] + "\n");
               }
            }
         } catch (Throwable var6) {
            if (var0 != null) {
               try {
                  var0.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }
            }

            throw var6;
         }

         if (var0 != null) {
            var0.close();
         }
      } catch (Exception var7) {
         System.err.println("[Map Atlas] leak finder save: " + var7);
      }
   }

   public static void delete(LeakFinder.Art var0) {
      ARTS.remove(var0);
      save();
   }

   public static class_1799 held() {
      try {
         class_310 var0 = class_310.method_1551();
         if (var0.field_1724 == null) {
            return null;
         }

         class_1799 var1 = var0.field_1724.method_6047();
         if (var1 == null || var1.method_7960()) {
            var1 = var0.field_1724.method_6079();
         }

         return var1 != null && !var1.method_7960() ? var1 : null;
      } catch (Throwable var2) {
         return null;
      }
   }

   public static List<List<Integer>> groupsInHeld() {
      ArrayList var0 = new ArrayList();
      class_1799 var1 = held();
      if (var1 == null) {
         return var0;
      }

      int var2 = Containers.mapId(var1);
      if (var2 >= 0) {
         var0.add(new ArrayList(List.of(var2)));
         return var0;
      }

      ArrayList var3 = new ArrayList();

      try {
         for (class_1799 var5 : Compat.contents(var1)) {
            if (var5 != null && !var5.method_7960()) {
               int var6 = Containers.mapId(var5);
               if (var6 >= 0) {
                  var3.add(var6);
               } else {
                  List var7 = Containers.mapsIn(var5);
                  if (!var7.isEmpty()) {
                     var0.add(new ArrayList(var7));
                  }
               }
            }
         }
      } catch (Throwable var8) {
      }

      if (!var3.isEmpty()) {
         var0.add(0, var3);
      }

      return var0;
   }

   public static int[] addHeld(LeakFinder.Art var0) {
      load();
      List var1 = groupsInHeld();
      int var2 = var0.pieces();
      int var3 = 0;
      int var4 = 0;

      for (List var6 : var1) {
         var2++;
         int var7 = 0;

         for (int var9 : var6) {
            var7++;
            if (BY_ID.containsKey(var9)) {
               var4++;
            } else {
               var0.maps.add(new int[]{var2, var7, var9});
               BY_ID.put(var9, new LeakFinder.Hit(var0, var2, var7, var9));
               var3++;
            }
         }
      }

      save();
      return new int[]{var3, var4};
   }

   public static List<Integer> idsInHeld() {
      ArrayList var0 = new ArrayList();

      for (List var2 : groupsInHeld()) {
         var0.addAll(var2);
      }

      return var0;
   }

   public static int[] addCopy(LeakFinder.Art var0, int var1, int var2) {
      return addIds(var0, var1, var2, idsInHeld());
   }

   public static int[] addIds(LeakFinder.Art var0, int var1, int var2, List<Integer> var3) {
      load();
      int var4 = 0;
      int var5 = 0;
      int var6 = var2;

      for (int var8 : var3) {
         if (BY_ID.containsKey(var8)) {
            var5++;
            var6++;
         } else {
            var0.maps.add(new int[]{var6, var1, var8});
            BY_ID.put(var8, new LeakFinder.Hit(var0, var6, var1, var8));
            var4++;
            var6++;
         }
      }

      save();
      return new int[]{var4, var5};
   }

   public static void swap(LeakFinder.Art var0, int var1, int var2, int var3, boolean var4) {
      if (var2 != var3) {
         for (int[] var6 : var0.maps) {
            if (var4 || var6[1] == var1) {
               if (var6[0] == var2) {
                  var6[0] = var3;
               } else if (var6[0] == var3) {
                  var6[0] = var2;
               }
            }
         }

         save();
      }
   }

   public static void transpose(LeakFinder.Art var0) {
      String var1 = var0.buyer(1);

      for (int[] var3 : var0.maps) {
         int var4 = var3[0];
         var3[0] = var3[1];
         var3[1] = var4;
      }

      var0.buyers.clear();
      if (!var1.isBlank()) {
         var0.buyers.put(1, var1);
      }

      var0.wide = 0;
      save();
   }

   public static boolean heldIsBundle() {
      try {
         class_1799 var0 = held();
         return var0 == null ? false : String.valueOf(class_7923.field_41178.method_10221(var0.method_7909())).contains("bundle");
      } catch (Throwable var1) {
         return false;
      }
   }

   public static LeakFinder.Art byName(String var0) {
      load();

      for (LeakFinder.Art var2 : ARTS) {
         if (var2.name.equalsIgnoreCase(var0.trim())) {
            return var2;
         }
      }

      return null;
   }

   public static LeakFinder.Art newArt(String var0) {
      load();
      LeakFinder.Art var1 = new LeakFinder.Art(var0);
      ARTS.add(var1);
      return var1;
   }

   private static boolean glows(class_1799 var0) {
      long var1 = System.currentTimeMillis();
      if (var1 - cacheAt > 1500L) {
         CACHE.clear();
         cacheAt = var1;
      }

      Boolean var3 = (Boolean)CACHE.get(var0);
      if (var3 != null) {
         return var3;
      }

      boolean var4 = false;
      int var5 = Containers.mapId(var0);
      if (var5 >= 0) {
         var4 = glowing(var5);
      } else {
         try {
            for (int var7 : Containers.mapsIn(var0)) {
               if (glowing(var7)) {
                  var4 = true;
                  break;
               }
            }
         } catch (Throwable var8) {
         }
      }

      if (CACHE.size() > 4096) {
         CACHE.clear();
      }

      CACHE.put(var0, var4);
      return var4;
   }

   private static boolean glowing(int var0) {
      LeakFinder.Hit var1 = (LeakFinder.Hit)BY_ID.get(var0);
      return var1 != null && var1.art().glow;
   }

   public static void slot(Gfx var0, class_1799 var1, int var2, int var3) {
      try {
         load();
         if (!glowAll || BY_ID.isEmpty() || var1 == null || var1.method_7960() || !glows(var1)) {
            return;
         }

         var0.fill(var2, var3, var2 + 16, var3 + 16, Find.glowColor(-45096) & 2147483647);
         var0.fill(var2 - 1, var3 - 1, var2 + 17, var3, -45096);
         var0.fill(var2 - 1, var3 + 16, var2 + 17, var3 + 17, -45096);
         var0.fill(var2 - 1, var3, var2, var3 + 16, -45096);
         var0.fill(var2 + 16, var3, var2 + 17, var3 + 16, -45096);
      } catch (Throwable var5) {
      }
   }

   public static final class Art {
      public String name;
      public boolean glow = true;
      public int wide;
      public final List<int[]> maps = new ArrayList();
      public final Map<Integer, String> buyers = new TreeMap();

      Art(String var1) {
         this.name = var1;
      }

      public int pieces() {
         int var1 = 0;

         for (int[] var3 : this.maps) {
            var1 = Math.max(var1, var3[0]);
         }

         return var1;
      }

      public int copies() {
         int var1 = 0;

         for (int[] var3 : this.maps) {
            var1 = Math.max(var1, var3[1]);
         }

         return var1;
      }

      public List<Integer> idsOf(int var1) {
         ArrayList var2 = new ArrayList();

         for (int var3 = 1; var3 <= this.pieces(); var3++) {
            for (int[] var5 : this.maps) {
               if (var5[0] == var3 && var5[1] == var1) {
                  var2.add(var5[2]);
               }
            }
         }

         return var2;
      }

      public String buyer(int var1) {
         return (String)this.buyers.getOrDefault(var1, "");
      }

      public int wideOr() {
         int var1 = Math.max(1, this.pieces());
         return this.wide > 0 ? Math.min(this.wide, var1) : Math.max(1, (int)Math.ceil(Math.sqrt(var1)));
      }

      public int idAt(int var1, int var2) {
         for (int[] var4 : this.maps) {
            if (var4[0] == var1 && var4[1] == var2) {
               return var4[2];
            }
         }

         return -1;
      }
   }

   public record Hit(LeakFinder.Art art, int piece, int copy, int id) {
      public String buyer() {
         return this.art.buyer(this.copy);
      }
   }
}
