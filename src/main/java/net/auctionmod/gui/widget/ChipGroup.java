package net.auctionmod.gui.widget;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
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

public class ChipGroup extends class_339 {
   private final String[] labels;
   private final int chipW;
   private final int gap;
   private final IntSupplier selected;
   private final IntConsumer onPick;

   public ChipGroup(int x, int y, int chipW, int height, int gap, String[] labels, IntSupplier selected, IntConsumer onPick) {
      super(x, y, labels.length * (chipW + gap) - gap, height, class_2561.method_43470("Chọn nhanh"));
      this.labels = labels;
      this.chipW = chipW;
      this.gap = gap;
      this.selected = selected;
      this.onPick = onPick;
   }

   protected void method_48579(class_332 context, int mouseX, int mouseY, float delta) {
      class_327 tr = class_310.method_1551().field_1772;
      int acc = Theme.accent();
      int sel = this.selected.getAsInt();
      int h = this.method_25364();

      for(int i = 0; i < this.labels.length; ++i) {
         int cx = this.method_46426() + i * (this.chipW + this.gap);
         int cy = this.method_46427();
         boolean isSel = i == sel;
         boolean hovered = mouseX >= cx && mouseX < cx + this.chipW && mouseY >= cy && mouseY < cy + h;
         int text;
         if (isSel) {
            RenderUtils.fillRounded(context, cx, cy, this.chipW, h, Theme.withAlpha(acc, 0.18F));
            RenderUtils.drawRoundedBorder(context, cx, cy, this.chipW, h, Theme.withAlpha(acc, 0.85F));
            text = -1;
         } else {
            RenderUtils.fillRounded(context, cx, cy, this.chipW, h, Theme.withAlpha(-1, hovered ? 0.05F : 0.025F));
            RenderUtils.drawRoundedBorder(context, cx, cy, this.chipW, h, Theme.withAlpha(-1, hovered ? 0.2F : 0.08F));
            text = hovered ? -1906448 : -7035976;
         }

         int tw = FontHelper.width(tr, this.labels[i]);
         FontHelper.draw(context, tr, this.labels[i], cx + (this.chipW - tw) / 2, cy + (h - 8) / 2, text);
      }

   }

   public void method_25348(class_11909 click, boolean doubled) {
      double localX = click.comp_4798() - (double)this.method_46426();
      int index = (int)(localX / (double)(this.chipW + this.gap));
      double inChip = localX - (double)(index * (this.chipW + this.gap));
      if (index >= 0 && index < this.labels.length && inChip <= (double)this.chipW) {
         this.onPick.accept(index);
      }

   }

   public void method_25354(class_1144 soundManager) {
      AuctionSounds.click();
   }

   protected void method_47399(class_6382 builder) {
      this.method_37021(builder);
   }
}
