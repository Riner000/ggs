package net.auctionmod.gui.widget;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;
import net.auctionmod.config.ConfigManager;
import net.auctionmod.render.FontHelper;
import net.auctionmod.render.RenderUtils;
import net.auctionmod.render.Theme;
import net.auctionmod.sound.AuctionSounds;
import net.minecraft.class_1144;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_6382;

public class ModernSlider extends class_339 {
   private final String label;
   private final double min;
   private final double max;
   private final double step;
   private final DoubleSupplier getter;
   private final DoubleConsumer setter;
   private final DoubleFunction<String> formatter;
   private float hover = 0.0F;

   public ModernSlider(int x, int y, int width, int height, String label, double min, double max, double step, DoubleSupplier getter, DoubleConsumer setter, DoubleFunction<String> formatter) {
      super(x, y, width, height, class_2561.method_43470(label));
      this.label = label;
      this.min = min;
      this.max = max;
      this.step = step;
      this.getter = getter;
      this.setter = setter;
      this.formatter = formatter;
   }

   private int trackLeft() {
      return this.method_46426() + 4;
   }

   private int trackRight() {
      return this.method_46426() + this.method_25368() - 4;
   }

   protected void method_48579(class_332 context, int mouseX, int mouseY, float delta) {
      class_327 tr = class_310.method_1551().field_1772;
      this.hover += ((this.method_49606() ? 1.0F : 0.0F) - this.hover) * 0.3F;
      int acc = Theme.accent();
      double value = this.getter.getAsDouble();
      String prefix = this.label + ": ";
      FontHelper.draw(context, tr, prefix, this.method_46426() + 4, this.method_46427() + 1, -1906448);
      FontHelper.draw(context, tr, (String)this.formatter.apply(value), this.method_46426() + 4 + FontHelper.width(tr, prefix), this.method_46427() + 1, Theme.accentBright());
      int tl = this.trackLeft();
      int trr = this.trackRight();
      int ty = this.method_46427() + 15;
      float t = (float)((value - this.min) / (this.max - this.min));
      t = Math.max(0.0F, Math.min(1.0F, t));
      int knobX = tl + Math.round(t * (float)(trr - tl));
      RenderUtils.fillPill(context, tl, ty, trr - tl, 4, -14800581);
      if (knobX - tl >= 4) {
         RenderUtils.fillPill(context, tl, ty, knobX - tl, 4, acc);
      }

      int knob = this.hover > 0.5F ? 9 : 8;
      int kx = knobX - knob / 2;
      int ky = ty + 2 - knob / 2;
      RenderUtils.fillPill(context, kx, ky + 1, knob, knob, 1073741824);
      RenderUtils.fillPill(context, kx, ky, knob, knob, -460036);
   }

   private void setFromMouse(double mouseX) {
      double t = (mouseX - (double)this.trackLeft()) / (double)(this.trackRight() - this.trackLeft());
      t = Math.max((double)0.0F, Math.min((double)1.0F, t));
      double v = this.min + t * (this.max - this.min);
      v = (double)Math.round(v / this.step) * this.step;
      v = Math.max(this.min, Math.min(this.max, v));
      this.setter.accept(v);
   }

   public void method_25348(class_11909 click, boolean doubled) {
      this.setFromMouse(click.comp_4798());
   }

   protected void method_25349(class_11909 click, double offsetX, double offsetY) {
      this.setFromMouse(click.comp_4798());
   }

   public void method_25357(class_11909 click) {
      ConfigManager.save();
   }

   public void method_25354(class_1144 soundManager) {
      AuctionSounds.click();
   }

   protected void method_47399(class_6382 builder) {
      this.method_37021(builder);
   }
}
