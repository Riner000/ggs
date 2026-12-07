package net.auctionmod.gui.widget;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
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

public class ColorSwatchRow extends class_339 {
   private static final int CHIP_W = 42;
   private static final int CHIP_H = 16;
   private static final int GAP = 5;
   private final int[] colors;
   private final String[] names;
   private final IntSupplier getter;
   private final IntConsumer setter;

   public ColorSwatchRow(int x, int y, int[] colors, String[] names, IntSupplier getter, IntConsumer setter) {
      super(x, y, colors.length * 47 - 5, 16, class_2561.method_43470("Màu chủ đề"));
      this.colors = colors;
      this.names = names;
      this.getter = getter;
      this.setter = setter;
   }

   protected void method_48579(class_332 context, int mouseX, int mouseY, float delta) {
      class_327 tr = class_310.method_1551().field_1772;
      int selected = this.getter.getAsInt() | -16777216;

      for(int i = 0; i < this.colors.length; ++i) {
         int cx = this.method_46426() + i * 47;
         int cy = this.method_46427();
         int color = this.colors[i] | -16777216;
         boolean isSelected = color == selected;
         boolean hovered = mouseX >= cx && mouseX < cx + 42 && mouseY >= cy && mouseY < cy + 16;
         if (isSelected) {
            RenderUtils.fillRounded(context, cx, cy, 42, 16, Theme.withAlpha(color, 0.16F));
            RenderUtils.drawRoundedBorder(context, cx, cy, 42, 16, Theme.withAlpha(color, 0.85F));
         } else {
            RenderUtils.fillRounded(context, cx, cy, 42, 16, Theme.withAlpha(-1, hovered ? 0.06F : 0.025F));
            RenderUtils.drawRoundedBorder(context, cx, cy, 42, 16, Theme.withAlpha(-1, hovered ? 0.18F : 0.08F));
         }

         RenderUtils.fillPill(context, cx + 5, cy + 5, 6, 6, color);
         String name = i < this.names.length ? this.names[i] : "";
         int textColor = isSelected ? -1 : (hovered ? -1906448 : -7035976);
         FontHelper.draw(context, tr, name, cx + 14, cy + 4, textColor);
      }

   }

   public void method_25348(class_11909 click, boolean doubled) {
      double localX = click.comp_4798() - (double)this.method_46426();
      int index = (int)(localX / (double)47.0F);
      double inChip = localX - (double)(index * 47);
      if (index >= 0 && index < this.colors.length && inChip <= (double)42.0F) {
         this.setter.accept(this.colors[index]);
         ConfigManager.save();
      }

   }

   public void method_25354(class_1144 soundManager) {
      AuctionSounds.click();
   }

   protected void method_47399(class_6382 builder) {
      this.method_37021(builder);
   }
}
