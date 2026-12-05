package com.mapatlas;

import com.mapatlas.compat.Compat;
import com.mapatlas.core.Cfg;
import com.mapatlas.core.Find;
import com.mapatlas.core.G;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1661;
import net.minecraft.class_1703;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_465;

public final class AhFinder {
   private static AhFinder.State state = AhFinder.State.IDLE;
   private static String status = "";
   private static long statusAt;
   private static int ticks;
   private static int pages;
   private static int lastSig;
   private static int nullTicks;
   private static int lockTicks;
   private static boolean flipPending;
   private static int flipAt;
   private static int flipSig;
   private static boolean pageHit;
   private static final List<Integer> hitPages = new ArrayList();

   private AhFinder() {
   }

   public static boolean running() {
      return state != AhFinder.State.IDLE;
   }

   public static String status() {
      if (state == AhFinder.State.WATCH) {
         try {
            poll();
         } catch (Throwable var1) {
         }
      }

      return state == AhFinder.State.IDLE && System.currentTimeMillis() - statusAt > 8000L ? "" : status;
   }

   private static void say(String var0) {
      status = var0;
      statusAt = System.currentTimeMillis();
   }

   private static String key() {
      return G.game.keyName(6);
   }

   private static class_465<?> menuScreen() {
      class_310 var0 = class_310.method_1551();
      if (Compat.screen() instanceof class_465 var1 && var0.field_1724 != null) {
         return var1.method_17577() == var0.field_1724.field_7498 ? null : var1;
      } else {
         return null;
      }
   }

   public static void toggle() {
      class_465 var0 = menuScreen();
      if (state == AhFinder.State.WATCH && var0 != null) {
         poll();
         flip(var0.method_17577());
      } else if (state != AhFinder.State.IDLE) {
         stop("Stopped.");
      } else {
         start(false);
      }
   }

   public static void start(boolean var0) {
      class_310 var1 = class_310.method_1551();
      if (var1.field_1724 != null) {
         if (Find.count() == 0) {
            G.game.chat("No tracked maps. Add map IDs on the Find page (or click maps in a gallery) first.");
         } else {
            if (!Find.active()) {
               Find.setActive(true);
            }

            hitPages.clear();
            pages = 0;
            ticks = 0;
            lastSig = 0;
            nullTicks = 0;
            lockTicks = 0;
            flipPending = false;
            pageHit = false;
            if (!var0 && menuScreen() != null) {
               state = AhFinder.State.WATCH;
               say("Auction scan on. Flip pages - " + key() + " = next page.");
            } else {
               if (var0) {
                  Compat.setScreen(null);
               }

               String var2 = Cfg.I.ahCommand == null ? "" : Cfg.I.ahCommand.trim();

               while (var2.startsWith("/")) {
                  var2 = var2.substring(1);
               }

               if (var2.isEmpty()) {
                  var2 = "ah map";
               }

               var1.field_1724.field_3944.method_45730(var2);
               state = AhFinder.State.WAIT_OPEN;
               say("Auction scan: opening /" + var2 + " ...");
            }
         }
      }
   }

   public static void stop(String var0) {
      if (state != AhFinder.State.IDLE) {
         state = AhFinder.State.IDLE;
         flipPending = false;
         say("Auction scan: " + var0);
      }
   }

   private static void finish(String var0, boolean var1) {
      state = AhFinder.State.IDLE;
      flipPending = false;
      say("Auction scan: " + var0);
      G.game.chat(var0);
      if (Cfg.I.ahSound) {
         G.game.playSound(var1);
      }
   }

   private static boolean top(class_1735 var0) {
      return !(var0.field_7871 instanceof class_1661);
   }

   private static int signature(class_1703 var0) {
      int var1 = 17;
      int var2 = 0;

      for (class_1735 var4 : var0.field_7761) {
         if (top(var4)) {
            class_1799 var5 = var4.method_7677();
            if (var5.method_7960()) {
               var1 = var1 * 31 + 1;
            } else {
               var2++;
               var1 = var1 * 31 + System.identityHashCode(var5.method_7909());
               var1 = var1 * 31 + var5.method_7947();
               var1 = var1 * 31 + Containers.mapId(var5);
               var1 = var1 * 31 + var5.method_7964().getString().hashCode();
            }
         }
      }

      if (var2 == 0) {
         return 0;
      } else {
         return var1 == 0 ? 1 : var1;
      }
   }

   private static class_1735 nextArrow(class_1703 var0) {
      ArrayList var1 = new ArrayList();

      for (class_1735 var3 : var0.field_7761) {
         if (top(var3)) {
            var1.add(var3);
         }
      }

      class_1735 var9 = null;
      byte var10 = 0;

      for (int var4 = Math.max(0, var1.size() - 9); var4 < var1.size(); var4++) {
         class_1799 var5 = ((class_1735)var1.get(var4)).method_7677();
         if (!var5.method_7960()) {
            String var6 = var5.method_7964().getString().toLowerCase();
            boolean var7 = var5.method_31574(class_1802.field_8107) || var5.method_31574(class_1802.field_8236) || var5.method_31574(class_1802.field_8087);
            byte var8 = 0;
            if (var6.contains("next")) {
               var8 = (byte)(var7 ? 4 : 3);
            } else if (var7 && !var6.contains("prev") && !var6.contains("back") && !var6.contains("first")) {
               var8 = 1;
            }

            if (var8 > 0 && var8 >= var10) {
               var9 = (class_1735)var1.get(var4);
               var10 = var8;
            }
         }
      }

      return var9;
   }

   private static List<String> matches(class_1703 var0) {
      ArrayList var1 = new ArrayList();

      for (class_1735 var3 : var0.field_7761) {
         if (top(var3)) {
            class_1799 var4 = var3.method_7677();
            if (!var4.method_7960() && Containers.hasTarget(var4)) {
               int var5 = Containers.mapId(var4);
               var1.add(var5 >= 0 ? "#" + var5 : "a container with a tracked map");
            }
         }
      }

      return var1;
   }

   private static void flip(class_1703 var0) {
      if (lockTicks > 0) {
         say("Auction scan: page " + pages + " has your map - it's glowing. Press " + key() + " again to keep going.");
         lockTicks = 0;
      } else {
         class_1735 var1 = nextArrow(var0);
         if (var1 == null) {
            say("Auction scan: no Next page button here (last page?).");
         } else {
            flipSig = lastSig;
            flipPending = true;
            flipAt = ticks;
            Compat.clickSlot(var0.field_7763, var1.field_7874);
         }
      }
   }

   public static void tick() {
      if (state != AhFinder.State.IDLE) {
         class_310 var0 = class_310.method_1551();
         if (var0.field_1724 == null) {
            state = AhFinder.State.IDLE;
         } else {
            ticks++;
            class_465 var1 = menuScreen();
            if (state == AhFinder.State.WAIT_OPEN) {
               if (var1 != null) {
                  state = AhFinder.State.WATCH;
                  ticks = 0;
                  lastSig = 0;
               } else if (ticks > 120) {
                  finish("the auction menu did not open. Check the command on the Find page.", false);
               }
            } else if (var1 == null) {
               if (++nullTicks > 12) {
                  end("menu closed after " + pages + " page" + (pages == 1 ? "" : "s"));
               }
            } else {
               nullTicks = 0;
               if (lockTicks > 0) {
                  lockTicks--;
               }

               poll();
            }
         }
      }
   }

   private static void poll() {
      class_465 var0 = menuScreen();
      if (var0 != null && state == AhFinder.State.WATCH) {
         class_1703 var1 = var0.method_17577();
         int var2 = signature(var1);
         if (var2 != 0) {
            if (var2 != lastSig) {
               lastSig = var2;
               pages++;
               pageHit = false;
               if (flipPending && var2 != flipSig) {
                  flipPending = false;
               }
            }

            if (!pageHit) {
               List var3 = matches(var1);
               if (!var3.isEmpty()) {
                  pageHit = true;
                  hitPages.add(pages);
                  lockTicks = Math.max(20, Cfg.I.ahClickDelayTicks);
                  if (Cfg.I.ahStopOnFirst) {
                     finish("FOUND " + String.join(", ", var3) + " on page " + pages + " - it's glowing.", true);
                     return;
                  }

                  G.game.chat("Found " + String.join(", ", var3) + " on page " + pages + ".");
                  if (Cfg.I.ahSound) {
                     G.game.playSound(true);
                  }
               }
            }

            if (Cfg.I.ahMaxPages > 0 && pages >= Cfg.I.ahMaxPages) {
               end("checked " + pages + " pages (limit on the Find page)");
            } else {
               if (!pageHit) {
                  say("Auction scan: page " + pages + " clear" + (hitPages.isEmpty() ? "" : " | hits on " + join(hitPages)) + "  -  " + key() + " = next page");
               }
            }
         }
      }
   }

   private static void end(String var0) {
      if (hitPages.isEmpty()) {
         finish(var0 + " - no tracked map found.", false);
      } else {
         finish(var0 + ". Tracked maps were on page" + (hitPages.size() == 1 ? " " : "s ") + join(hitPages) + ".", true);
      }
   }

   private static String join(List<Integer> var0) {
      StringBuilder var1 = new StringBuilder();

      for (int var2 = 0; var2 < var0.size(); var2++) {
         var1.append(var2 == 0 ? "" : ", ").append(var0.get(var2));
      }

      return var1.toString();
   }

   enum State {
      IDLE,
      WAIT_OPEN,
      WATCH;
   }
}
