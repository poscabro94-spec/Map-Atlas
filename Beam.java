package com.mapatlas;

import com.mapatlas.core.G;
import com.mapatlas.core.Tex;
import com.mapatlas.core.WorldGfx;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import javax.imageio.ImageIO;

final class Beam {
   private static boolean tried;
   private static boolean vanilla;
   private static Field ctxField;
   private static Method mMatrices;
   private static Method mQueue;
   private static Method push;
   private static Method pop;
   private static Method translate;
   private static Method renderBeam;
   private static Object matrices;
   private static Object queue;
   private static final String TEX = "assets/minecraft/textures/entity/beacon_beam.png";
   private static Tex tex;
   private static int[] base;
   private static int[] frameBuf;
   private static int tw;
   private static int th;
   private static boolean texFailed;
   private static long lastShift = Long.MIN_VALUE;

   private Beam() {
   }

   private static void init(WorldGfx var0) {
      if (!tried) {
         tried = true;

         try {
            ctxField = findField(var0.getClass(), "ctx");
            Class var1 = Class.forName("net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext");
            mMatrices = var1.getMethod("matrices", new Class[0]);
            mQueue = var1.getMethod("commandQueue", new Class[0]);
            Class var2 = Class.forName("net.minecraft.class_4587");
            Class var3 = Class.forName("net.minecraft.class_11659");
            push = var2.getMethod("method_22903", new Class[0]);
            pop = var2.getMethod("method_22909", new Class[0]);
            translate = var2.getMethod("method_22904", new Class[]{double.class, double.class, double.class});
            Class var4 = Class.forName("net.minecraft.class_822");
            renderBeam = var4.getDeclaredMethod("method_3543", new Class[]{var2, var3, float.class, float.class, int.class, int.class, int.class});
            renderBeam.setAccessible(true);
            vanilla = true;
         } catch (Throwable var5) {
            vanilla = false;
            System.err.println("[Map Atlas] vanilla beacon beam not available, using the built-in one: " + var5);
         }
      }
   }

   private static Field findField(Class<?> var0, String var1) throws NoSuchFieldException {
      for (Class var2 = var0; var2 != null; var2 = var2.getSuperclass()) {
         try {
            Field var3 = var2.getDeclaredField(var1);
            var3.setAccessible(true);
            return var3;
         } catch (NoSuchFieldException var4) {
         }
      }

      throw new NoSuchFieldException(var1);
   }

   static void begin(WorldGfx var0) {
      init(var0);
      queue = null;
      matrices = null;
      if (vanilla) {
         try {
            Object var1 = ctxField.get(var0);
            matrices = mMatrices.invoke(var1, new Object[0]);
            queue = mQueue.invoke(var1, new Object[0]);
         } catch (Throwable var2) {
            queue = null;
            matrices = null;
         }
      }

      if (matrices == null || queue == null) {
         loadTex();
      }
   }

   static void draw(WorldGfx var0, int var1, int var2, int var3, int var4, double var5) {
      double var7 = var0.camX();
      double var9 = var0.camY();
      double var11 = var0.camZ();
      boolean var13 = false;
      if (matrices != null && queue != null) {
         try {
            float var14 = (float)(System.currentTimeMillis() % 2000L) / 50.0F;
            float var15 = (float)Math.max(1.0, var5 / 96.0);
            push.invoke(matrices, new Object[0]);

            try {
               translate.invoke(matrices, new Object[]{var1 - var7, var2 - var9, var3 - var11});
               renderBeam.invoke(null, new Object[]{matrices, queue, var15, var14, 0, 2048, var4});
            } finally {
               pop.invoke(matrices, new Object[0]);
            }

            var13 = true;
         } catch (Throwable var20) {
            vanilla = false;
            queue = null;
            matrices = null;
            loadTex();
         }
      }

      if (!var13) {
         fallback(var0, var1, var2, var3, var4, var5);
      }

      outline(var0, var1, var2, var3, (var4 & 16777215) == 16777215 ? -1325400065 : var4 & 16777215 | -1073741824);
   }

   private static void outline(WorldGfx var0, int var1, int var2, int var3, int var4) {
      double var5 = 0.002;
      double var7 = 0.035;
      double var9 = var1 - var5;
      double var11 = var2 - var5;
      double var13 = var3 - var5;
      double var15 = var1 + 1 + var5;
      double var17 = var2 + 1 + var5;
      double var19 = var3 + 1 + var5;

      for (double var24 : new double[]{var11, var17}) {
         for (double var29 : new double[]{var13, var19}) {
            bar(var0, var9, var24 - var7 / 2.0, var29 - var7 / 2.0, var15, var24 + var7 / 2.0, var29 + var7 / 2.0, var4);
         }
      }

      for (double var37 : new double[]{var11, var17}) {
         for (double var45 : new double[]{var9, var15}) {
            bar(var0, var45 - var7 / 2.0, var37 - var7 / 2.0, var13, var45 + var7 / 2.0, var37 + var7 / 2.0, var19, var4);
         }
      }

      for (double var38 : new double[]{var9, var15}) {
         for (double var46 : new double[]{var13, var19}) {
            bar(var0, var38 - var7 / 2.0, var11, var46 - var7 / 2.0, var38 + var7 / 2.0, var17, var46 + var7 / 2.0, var4);
         }
      }
   }

   private static void bar(WorldGfx var0, double var1, double var3, double var5, double var7, double var9, double var11, int var13) {
      face(var0, new double[]{var1, var3, var5, var7, var3, var5, var7, var9, var5, var1, var9, var5}, var13);
      face(var0, new double[]{var1, var3, var11, var7, var3, var11, var7, var9, var11, var1, var9, var11}, var13);
      face(var0, new double[]{var1, var3, var5, var1, var3, var11, var1, var9, var11, var1, var9, var5}, var13);
      face(var0, new double[]{var7, var3, var5, var7, var3, var11, var7, var9, var11, var7, var9, var5}, var13);
      face(var0, new double[]{var1, var3, var5, var7, var3, var5, var7, var3, var11, var1, var3, var11}, var13);
      face(var0, new double[]{var1, var9, var5, var7, var9, var5, var7, var9, var11, var1, var9, var11}, var13);
   }

   private static void face(WorldGfx var0, double[] var1, int var2) {
      var0.quad(var1, var2);
      var0.quad(new double[]{var1[9], var1[10], var1[11], var1[6], var1[7], var1[8], var1[3], var1[4], var1[5], var1[0], var1[1], var1[2]}, var2);
   }

   private static void loadTex() {
      if (tex == null && !texFailed) {
         try {
            InputStream var0 = Beam.class.getClassLoader().getResourceAsStream("assets/minecraft/textures/entity/beacon_beam.png");
            if (var0 == null) {
               var0 = Thread.currentThread().getContextClassLoader().getResourceAsStream("assets/minecraft/textures/entity/beacon_beam.png");
            }

            if (var0 == null) {
               texFailed = true;
               return;
            }

            InputStream var2 = var0;

            BufferedImage var1;
            try {
               var1 = ImageIO.read(var2);
            } catch (Throwable var6) {
               if (var2 != null) {
                  try {
                     var2.close();
                  } catch (Throwable var5) {
                     var6.addSuppressed(var5);
                  }
               }

               throw var6;
            }

            if (var2 != null) {
               var2.close();
            }

            if (var1 == null) {
               texFailed = true;
               return;
            }

            tw = var1.getWidth();
            th = var1.getHeight();
            base = var1.getRGB(0, 0, tw, th, null, 0, tw);
            frameBuf = new int[base.length];
            tex = G.game.newTex(tw, th);
            if (tex == null) {
               texFailed = true;
            }
         } catch (Throwable var7) {
            texFailed = true;
         }
      }
   }

   private static void scroll() {
      if (tex != null) {
         long var0 = System.currentTimeMillis() / 50L % th;
         if (var0 != lastShift) {
            lastShift = var0;
            int var2 = (int)var0;

            for (int var3 = 0; var3 < th; var3++) {
               System.arraycopy(base, (var3 + var2) % th * tw, frameBuf, var3 * tw, tw);
            }

            try {
               tex.upload(frameBuf);
            } catch (Throwable var4) {
               texFailed = true;
               tex = null;
            }
         }
      }
   }

   private static void fallback(WorldGfx var0, int var1, int var2, int var3, int var4, double var5) {
      double var7 = var1 + 0.5;
      double var9 = var3 + 0.5;
      double var11 = var2;
      double var13 = Math.max(var2 + 64, 320);
      float var15 = (float)Math.max(1.0, var5 / 96.0);
      double var16 = System.currentTimeMillis() % 2000L / 50.0;
      double var18 = Math.toRadians(var16 * 2.25 - 45.0);
      if (tex != null) {
         scroll();
         double var20 = 0.2 * var15;
         double[] var22 = new double[4];
         double[] var23 = new double[4];

         for (int var24 = 0; var24 < 4; var24++) {
            double var25 = var18 + (Math.PI / 4) + var24 * Math.PI / 2.0;
            var22[var24] = var7 + Math.cos(var25) * var20 * Math.sqrt(2.0);
            var23[var24] = var9 + Math.sin(var25) * var20 * Math.sqrt(2.0);
         }

         for (double var34 = var11; var34 < var13; var34++) {
            double var26 = Math.min(var13, var34 + 1.0);
            float var28 = (float)((var34 - var11) % 16.0 / 16.0);
            float var29 = var28 + (float)((var26 - var34) / 16.0);

            for (int var30 = 0; var30 < 4; var30++) {
               int var31 = var30 + 1 & 3;
               var0.texQuad(
                  tex,
                  new double[]{
                     var22[var30], var34, var23[var30], var22[var31], var34, var23[var31], var22[var31], var26, var23[var31], var22[var30], var26, var23[var30]
                  },
                  0.0F,
                  var29,
                  1.0F,
                  var28
               );
            }
         }
      } else {
         double var32 = 0.2 * var15;
         box(var0, var7 - var32, var11, var9 - var32, var7 + var32, var13, var9 + var32, var4 & 16777215 | -805306368);
      }

      double var33 = 0.25 * var15;
      box(var0, var7 - var33, var11, var9 - var33, var7 + var33, var13, var9 + var33, var4 & 16777215 | 536870912);
   }

   private static void box(WorldGfx var0, double var1, double var3, double var5, double var7, double var9, double var11, int var13) {
      face(var0, new double[]{var1, var3, var5, var7, var3, var5, var7, var9, var5, var1, var9, var5}, var13);
      face(var0, new double[]{var1, var3, var11, var7, var3, var11, var7, var9, var11, var1, var9, var11}, var13);
      face(var0, new double[]{var1, var3, var5, var1, var3, var11, var1, var9, var11, var1, var9, var5}, var13);
      face(var0, new double[]{var7, var3, var5, var7, var3, var11, var7, var9, var11, var7, var9, var5}, var13);
   }
}
