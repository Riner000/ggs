package net.auctionmod.gui.widget;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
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

public class ToggleRow extends class_339 {
   private static final int SWITCH_W = 20;
   private static final int SWITCH_H = 10;
   private final BooleanSupplier getter;
   private final Consumer<Boolean> setter;
   private float anim = -1.0F;
   private float hover = 0.0F;

   public ToggleRow(int x, int y, int width, int height, String label, BooleanSupplier getter, Consumer<Boolean> setter) {
      super(x, y, width, height, class_2561.method_43470(label));
      this.getter = getter;
      this.setter = setter;
   }

   protected void method_48579(class_332 context, int mouseX, int mouseY, float delta) {
      class_327 tr = class_310.method_1551().field_1772;
      boolean on = this.getter.getAsBoolean();
      if (this.anim < 0.0F) {
         this.anim = on ? 1.0F : 0.0F;
      }

      this.anim += ((on ? 1.0F : 0.0F) - this.anim) * 0.3F;
      this.hover += ((this.method_49606() ? 1.0F : 0.0F) - this.hover) * 0.3F;
      int x = this.method_46426();
      int y = this.method_46427();
      int w = this.method_25368();
      int h = this.method_25364();
      int acc = Theme.accent();
      if (this.hover > 0.02F) {
         RenderUtils.fillRounded(context, x, y, w, h, Theme.withAlpha(-1, 0.04F * this.hover));
      }

      int labelColor = RenderUtils.interpolateColor(-1906448, -1, this.hover);
      FontHelper.draw(context, tr, this.method_25369().getString(), x + 4, y + (h - 8) / 2, labelColor);
      int sx = x + w - 20 - 4;
      int sy = y + (h - 10) / 2;
      int offTrack = RenderUtils.interpolateColor(-14011323, -13418155, this.hover);
      int track = RenderUtils.interpolateColor(offTrack, acc, this.anim);
      RenderUtils.fillPill(context, sx, sy, 20, 10, track);
      int knob = 8;
      int knobX = sx + 1 + Math.round(this.anim * (float)(20 - knob - 2));
      RenderUtils.fillPill(context, knobX, sy + 2, knob, knob, 1073741824);
      RenderUtils.fillPill(context, knobX, sy + 1, knob, knob, -460036);
   }

   public void method_25348(class_11909 click, boolean doubled) {
      this.setter.accept(!this.getter.getAsBoolean());
      ConfigManager.save();
   }

   public void method_25354(class_1144 soundManager) {
      AuctionSounds.click();
   }

   protected void method_47399(class_6382 builder) {
      this.method_37021(builder);
   }
}
