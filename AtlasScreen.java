package com.mapatlas;

import com.mapatlas.compat.BaseScreen;
import com.mapatlas.compat.Compat;
import com.mapatlas.core.Async;
import com.mapatlas.core.Gfx;
import com.mapatlas.ui.Ui;
import com.mapatlas.ui.UiRoot;

public final class AtlasScreen extends BaseScreen {
   private final Ui ui = new Ui();
   private final UiRoot root;

   public AtlasScreen(UiRoot var1) {
      this.root = var1;
   }

   public UiRoot root() {
      return this.root;
   }

   @Override
   protected void draw(Gfx var1, int var2, int var3, float var4) {
      Async.drainMain();
      this.ui.begin(var1, var2, var3, var4);

      try {
         this.root.draw(this.ui, var1.width(), var1.height());
      } catch (RuntimeException var6) {
         System.err.println("[mapatlas] UI error: " + var6);
         var6.printStackTrace();
      }

      this.ui.end();
   }

   @Override
   protected boolean onMouseDown(double var1, double var3, int var5) {
      this.ui.mouseDown(var5);
      return true;
   }

   @Override
   protected boolean onMouseUp(double var1, double var3, int var5) {
      this.ui.mouseUp(var5);
      return true;
   }

   @Override
   protected boolean onScroll(double var1, double var3, double var5) {
      this.ui.mouseWheel(var5);
      return true;
   }

   @Override
   protected boolean onKey(int var1, int var2, int var3) {
      if (this.ui.keyDown(var1, var3)) {
         return true;
      } else if (var1 == Compat.boundKey(MapAtlasClient.key(0))) {
         Compat.setScreen(null);
         return true;
      } else {
         return false;
      }
   }

   @Override
   protected boolean onChar(String var1) {
      return this.ui.charTyped(var1);
   }

   @Override
   protected void onRemoved() {
      this.root.closed();
   }
}
