package net.auctionmod.gui.widget;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.auctionmod.render.FontHelper;
import net.auctionmod.render.RenderUtils;
import net.auctionmod.render.Theme;
import net.auctionmod.sound.AuctionSounds;
import net.minecraft.class_1144;
import net.minecraft.class_11909;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_6382;

public class SidebarTab extends class_339 {
   private final BooleanSupplier selected;
   private final Runnable action;
   private final Supplier<class_1799> icon;
   private float hover = 0.0F;

   public SidebarTab(int x, int y, int width, int height, String label, Supplier<class_1799> icon, BooleanSupplier selected, Runnable action) {
      super(x, y, width, height, class_2561.method_43470(label));
      this.icon = icon;
      this.selected = selected;
      this.action = action;
   }

   protected void method_48579(class_332 context, int mouseX, int mouseY, float delta) {
      class_327 tr = class_310.method_1551().field_1772;
      this.hover += ((this.method_49606() ? 1.0F : 0.0F) - this.hover) * 0.3F;
      int x = this.method_46426();
      int y = this.method_46427();
      int w = this.method_25368();
      int h = this.method_25364();
      int acc = Theme.accent();
      boolean isSelected = this.selected.getAsBoolean();
      if (isSelected) {
         int strips = 8;

         for(int i = 0; i < strips; ++i) {
            int x1 = x + i * w / strips;
            int x2 = x + (i + 1) * w / strips;
            context.method_25294(x1, y, x2, y + h, Theme.withAlpha(acc, 0.3F * (1.0F - (float)i / (float)strips)));
         }

         context.method_25294(x, y, x + 2, y + h, acc);
      } else if (this.hover > 0.02F) {
         RenderUtils.fillRounded(context, x, y, w, h, Theme.withAlpha(-1, 0.06F * this.hover));
      }

      class_1799 stack = this.icon != null ? (class_1799)this.icon.get() : class_1799.field_8037;
      int textX = x + 8;
      if (stack != null && !stack.method_7960()) {
         context.method_51427(stack, x + 3, y + (h - 16) / 2);
         textX = x + 22;
      }

      int color = isSelected ? -1 : RenderUtils.interpolateColor(-7035976, -1906448, this.hover);
      FontHelper.draw(context, tr, this.method_25369().getString(), textX, y + (h - 8) / 2, color);
   }

   public void method_25348(class_11909 click, boolean doubled) {
      this.action.run();
   }

   public void method_25354(class_1144 soundManager) {
      AuctionSounds.click();
   }

   protected void method_47399(class_6382 builder) {
      this.method_37021(builder);
   }
}
