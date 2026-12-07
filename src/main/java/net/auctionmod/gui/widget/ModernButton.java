package net.auctionmod.gui.widget;

import net.auctionmod.render.FontHelper;
import net.auctionmod.render.RenderUtils;
import net.auctionmod.render.Theme;
import net.auctionmod.sound.AuctionSounds;
import net.minecraft.class_1144;
import net.minecraft.class_11909;
import net.minecraft.class_156;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_6382;

public class ModernButton extends class_339 {
   private final Runnable action;
   private int accentOverride = 0;
   private boolean filled = false;
   private boolean silent = false;
   private float hover = 0.0F;
   private long pressedMs = -100000L;

   public ModernButton(int x, int y, int width, int height, String label, Runnable action) {
      super(x, y, width, height, class_2561.method_43470(label));
      this.action = action;
   }

   public ModernButton accent(int color) {
      this.accentOverride = color | -16777216;
      return this;
   }

   public ModernButton filled() {
      this.filled = true;
      return this;
   }

   public ModernButton silent() {
      this.silent = true;
      return this;
   }

   protected void method_48579(class_332 context, int mouseX, int mouseY, float delta) {
      float alpha = this.method_75798();
      if (!(alpha <= 0.02F)) {
         class_327 tr = class_310.method_1551().field_1772;
         boolean hot = this.field_22763 && this.method_49606();
         this.hover += ((hot ? 1.0F : 0.0F) - this.hover) * 0.3F;
         int acc = this.accentOverride != 0 ? this.accentOverride : Theme.accent();
         int press = class_156.method_658() - this.pressedMs < 120L ? 1 : 0;
         int x = this.method_46426();
         int y = this.method_46427() + press;
         int w = this.method_25368();
         int h = this.method_25364();
         int top;
         int bottom;
         int border;
         int text;
         if (this.filled) {
            top = RenderUtils.interpolateColor(acc, -1, 0.22F + 0.15F * this.hover);
            bottom = RenderUtils.interpolateColor(acc, -16777216, 0.12F - 0.08F * this.hover);
            border = Theme.lighten(acc, 0.35F + 0.2F * this.hover);
            text = -15068672;
         } else {
            top = RenderUtils.interpolateColor(-16051680, acc, 0.12F + 0.12F * this.hover);
            bottom = RenderUtils.interpolateColor(-16315370, acc, 0.05F + 0.08F * this.hover);
            border = Theme.withAlpha(acc, 0.45F + 0.5F * this.hover);
            text = this.field_22763 ? (this.hover > 0.5F ? -1 : -1906448) : -10193781;
         }

         context.method_25296(x + 1, y + 1, x + w - 1, y + h - 1, Theme.mulAlpha(top, alpha), Theme.mulAlpha(bottom, alpha));
         RenderUtils.drawRoundedBorder(context, x, y, w, h, Theme.mulAlpha(border, alpha));
         context.method_25294(x + 2, y + 1, x + w - 2, y + 2, Theme.withAlpha(-1, (0.07F + 0.08F * this.hover) * alpha));
         String label = this.method_25369().getString();
         int tw = FontHelper.width(tr, label);
         int tx = x + (w - tw) / 2;
         int ty = y + (h - 8) / 2;
         if (this.filled) {
            FontHelper.drawNoShadow(context, tr, label, tx, ty, Theme.mulAlpha(text, alpha));
         } else {
            FontHelper.draw(context, tr, label, tx, ty, Theme.mulAlpha(text, alpha));
         }

      }
   }

   public void method_25348(class_11909 click, boolean doubled) {
      this.pressedMs = class_156.method_658();
      this.action.run();
   }

   public void method_25354(class_1144 soundManager) {
      if (!this.silent) {
         AuctionSounds.click();
      }

   }

   protected void method_47399(class_6382 builder) {
      this.method_37021(builder);
   }
}
