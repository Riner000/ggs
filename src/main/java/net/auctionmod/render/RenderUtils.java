package net.auctionmod.render;

import net.minecraft.class_310;
import net.minecraft.class_332;
import org.joml.Matrix3x2fStack;

public class RenderUtils {
   public static float snapToPixel(float value, float extraScale) {
      class_310 mc = class_310.method_1551();
      float factor = (float)(mc != null ? mc.method_22683().method_4495() : 1) * extraScale;
      return factor <= 0.0F ? value : (float)Math.round(value * factor) / factor;
   }

   public static float snapToPixel(float value) {
      return snapToPixel(value, 1.0F);
   }

   public static void drawRingArc(class_332 context, float cx, float cy, float innerR, float outerR, float startAngleRad, float sweepAngleRad, int color) {
      if (!(sweepAngleRad <= 0.001F)) {
         float sweep = Math.min(((float)Math.PI * 2F), sweepAngleRad);
         int steps = Math.max(8, (int)Math.ceil((double)(sweep * outerR * 1.2F)));
         float step = sweep / (float)steps;
         int ri = Math.round(innerR);
         int ro = Math.round(outerR);
         Matrix3x2fStack m = context.method_51448();
         m.pushMatrix();
         m.translate(cx, cy);

         for(int i = 0; i <= steps; ++i) {
            m.pushMatrix();
            m.rotate(startAngleRad + (float)i * step);
            context.method_25294(ri, -1, ro, 1, color);
            m.popMatrix();
         }

         m.popMatrix();
      }
   }

   public static void drawClockArrow(class_332 context, float cx, float cy, float needleLength, float angleRad, int color) {
      Matrix3x2fStack m = context.method_51448();
      m.pushMatrix();
      m.translate(cx, cy);
      m.rotate(angleRad);
      context.method_25294(-2, -1, Math.round(needleLength * 0.6F), 1, color);
      context.method_25294(0, 0, Math.round(needleLength), 1, color);
      m.popMatrix();
      context.method_25294((int)cx - 1, (int)cy - 1, (int)cx + 2, (int)cy + 2, color);
   }

   public static void drawBorder(class_332 context, int x, int y, int width, int height, int color) {
      context.method_25294(x, y, x + width, y + 1, color);
      context.method_25294(x, y + height - 1, x + width, y + height, color);
      context.method_25294(x, y + 1, x + 1, y + height - 1, color);
      context.method_25294(x + width - 1, y + 1, x + width, y + height - 1, color);
   }

   public static void drawRoundedBorder(class_332 context, int x, int y, int w, int h, int color) {
      context.method_25294(x + 2, y, x + w - 2, y + 1, color);
      context.method_25294(x + 2, y + h - 1, x + w - 2, y + h, color);
      context.method_25294(x, y + 2, x + 1, y + h - 2, color);
      context.method_25294(x + w - 1, y + 2, x + w, y + h - 2, color);
      context.method_25294(x + 1, y + 1, x + 2, y + 2, color);
      context.method_25294(x + w - 2, y + 1, x + w - 1, y + 2, color);
      context.method_25294(x + 1, y + h - 2, x + 2, y + h - 1, color);
      context.method_25294(x + w - 2, y + h - 2, x + w - 1, y + h - 1, color);
   }

   public static void fillRounded(class_332 context, int x, int y, int w, int h, int color) {
      if (w >= 3 && h >= 3) {
         context.method_25294(x + 1, y, x + w - 1, y + h, color);
         context.method_25294(x, y + 1, x + 1, y + h - 1, color);
         context.method_25294(x + w - 1, y + 1, x + w, y + h - 1, color);
      } else {
         context.method_25294(x, y, x + w, y + h, color);
      }
   }

   public static void fillPill(class_332 context, int x, int y, int w, int h, int color) {
      float r = (float)Math.min(w, h) / 2.0F;

      for(int row = 0; row < h; ++row) {
         float dy = (float)row + 0.5F - (float)h / 2.0F;
         float dx = (float)Math.sqrt((double)Math.max(0.0F, r * r - dy * dy));
         int inset = Math.round(r - dx);
         if (w - 2 * inset > 0) {
            context.method_25294(x + inset, y + row, x + w - inset, y + row + 1, color);
         }
      }

   }

   public static void drawShadow(class_332 context, int x, int y, int w, int h) {
      int layers = 5;

      for(int i = 1; i <= layers; ++i) {
         float f = 1.0F - (float)(i - 1) / (float)layers;
         float a = 0.14F * f * f;
         drawRoundedBorder(context, x - i, y - i + 1, w + 2 * i, h + 2 * i, Theme.withAlpha(-16777216, a));
      }

   }

   public static void drawGlassPanel(class_332 context, int x, int y, int w, int h, int accent, float breath, float bgOpacity) {
      drawShadow(context, x, y, w, h);
      int top = Theme.withAlpha(-15787472, bgOpacity);
      int bottom = Theme.withAlpha(-16315368, bgOpacity);
      context.method_25296(x + 1, y + 1, x + w - 1, y + h - 1, top, bottom);
      int border = interpolateColor(Theme.withAlpha(accent, 0.4F), Theme.withAlpha(accent, 0.95F), breath);
      drawRoundedBorder(context, x, y, w, h, border);
      context.method_25294(x + 2, y + 1, x + w - 2, y + 2, Theme.withAlpha(-1, 0.05F));
   }

   public static void drawFadeLine(class_332 context, int x, int y, int w, int color) {
      int segments = 24;
      float baseAlpha = (float)(color >>> 24 & 255) / 255.0F;

      for(int i = 0; i < segments; ++i) {
         float t = (float)i / (float)(segments - 1);
         float a = 1.0F - Math.abs(t - 0.5F) * 2.0F;
         int x1 = x + i * w / segments;
         int x2 = x + (i + 1) * w / segments;
         context.method_25294(x1, y, x2, y + 1, Theme.withAlpha(color, a * baseAlpha));
      }

   }

   public static void drawVignette(class_332 context, int w, int h, int rgb, float alpha) {
      if (!(alpha <= 0.01F)) {
         int band = Math.max(8, Math.min(w, h) / 4);
         int strong = Theme.withAlpha(rgb, alpha);
         int none = Theme.withAlpha(rgb, 0.0F);
         context.method_25296(0, 0, w, band, strong, none);
         context.method_25296(0, h - band, w, h, none, strong);
         int strips = 10;
         int stripW = Math.max(1, band / strips);

         for(int i = 0; i < strips; ++i) {
            float f = 1.0F - (float)i / (float)strips;
            int c = Theme.withAlpha(rgb, alpha * f * f);
            context.method_25294(i * stripW, 0, (i + 1) * stripW, h, c);
            context.method_25294(w - (i + 1) * stripW, 0, w - i * stripW, h, c);
         }

      }
   }

   public static void drawPixelArt(class_332 context, int x, int y, String[] rows, int[] palette, int scale) {
      for(int row = 0; row < rows.length; ++row) {
         String line = rows[row];

         for(int col = 0; col < line.length(); ++col) {
            char ch = line.charAt(col);
            if (ch >= '1' && ch <= '9') {
               int idx = ch - 49;
               if (idx < palette.length) {
                  int px = x + col * scale;
                  int py = y + row * scale;
                  context.method_25294(px, py, px + scale, py + scale, palette[idx]);
               }
            }
         }
      }

   }

   public static void drawPanel(class_332 context, int x, int y, int width, int height, int bgColor, int borderColor) {
      int glow = borderColor & 16777215 | 402653184;
      context.method_25294(x - 1, y - 1, x + width + 1, y + height + 1, glow);
      context.method_25294(x, y, x + width, y + height, bgColor);
      drawBorder(context, x, y, width, height, borderColor);
      int innerBorder = borderColor & 16777215 | 805306368;
      drawBorder(context, x + 1, y + 1, width - 2, height - 2, innerBorder);
      int highlight = borderColor & 16777215 | 1073741824;
      context.method_25294(x + 2, y + 1, x + width - 2, y + 2, highlight);
   }

   public static void drawSeparator(class_332 context, int x, int y, int width, int color) {
      int fadeColor = color & 16777215 | 536870912;
      context.method_25294(x, y, x + width, y + 1, color);
      context.method_25294(x, y + 1, x + width, y + 2, fadeColor);
   }

   public static void drawWingLines(class_332 context, int centerX, int y, int titleHalfWidth, int maxExtent, int color) {
      int fadeColor = color & 16777215 | 805306368;
      int gap = 4;
      int leftEnd = centerX - titleHalfWidth - gap;
      int leftStart = Math.max(centerX - maxExtent, leftEnd - 40);
      if (leftStart < leftEnd) {
         context.method_25294(leftStart, y, leftEnd, y + 1, fadeColor);
         context.method_25294(leftStart + 8, y, leftEnd, y + 1, color);
      }

      int rightStart = centerX + titleHalfWidth + gap;
      int rightEnd = Math.min(centerX + maxExtent, rightStart + 40);
      if (rightStart < rightEnd) {
         context.method_25294(rightStart, y, rightEnd, y + 1, fadeColor);
         context.method_25294(rightStart, y, rightEnd - 8, y + 1, color);
      }

   }

   public static void drawCornerAccents(class_332 context, int x, int y, int w, int h, int color) {
      int len = 4;
      context.method_25294(x, y, x + len, y + 1, color);
      context.method_25294(x, y, x + 1, y + len, color);
      context.method_25294(x + w - len, y, x + w, y + 1, color);
      context.method_25294(x + w - 1, y, x + w, y + len, color);
      context.method_25294(x, y + h - 1, x + len, y + h, color);
      context.method_25294(x, y + h - len, x + 1, y + h, color);
      context.method_25294(x + w - len, y + h - 1, x + w, y + h, color);
      context.method_25294(x + w - 1, y + h - len, x + w, y + h, color);
   }

   public static void drawSlotBox(class_332 context, int x, int y, int size) {
      context.method_25294(x, y, x + size, y + size, -16446700);
      drawBorder(context, x, y, size, size, -14800581);
      context.method_25294(x + 1, y + 1, x + size - 1, y + 2, -16644585);
      context.method_25294(x + 1, y + 1, x + 2, y + size - 1, -16644585);
   }

   public static void drawPrizeSlot(class_332 context, int x, int y, int size, int color, long nowMs) {
      drawShadow(context, x, y, size, size);
      context.method_25296(x + 1, y + 1, x + size - 1, y + size - 1, -15328473, -16118507);
      context.method_25296(x + 1, y + 1, x + size - 1, y + size - 1, Theme.withAlpha(color, 0.1F), Theme.withAlpha(color, 0.02F));
      drawRoundedBorder(context, x, y, size, size, Theme.withAlpha(color, 0.75F));
      float p = (float)(nowMs % 3200L) / 3200.0F;
      if (p < 0.5F) {
         float t = p / 0.5F;
         float offset = (float)(-size) + t * (float)size * 2.0F;
         context.method_44379(x + 1, y + 1, x + size - 1, y + size - 1);
         Matrix3x2fStack m = context.method_51448();
         m.pushMatrix();
         m.translate((float)x + (float)size / 2.0F + offset, (float)y + (float)size / 2.0F);
         m.rotate(0.6F);
         context.method_25294(-4, -size, 4, size, Theme.withAlpha(-1, 0.04F));
         context.method_25294(-2, -size, 2, size, Theme.withAlpha(-1, 0.06F));
         context.method_25294(-1, -size, 1, size, Theme.withAlpha(-1, 0.07F));
         m.popMatrix();
         context.method_44380();
      }

   }

   public static int interpolateColor(int color1, int color2, float ratio) {
      float r = Math.max(0.0F, Math.min(1.0F, ratio));
      int a1 = color1 >> 24 & 255;
      int r1 = color1 >> 16 & 255;
      int g1 = color1 >> 8 & 255;
      int b1 = color1 & 255;
      int a2 = color2 >> 24 & 255;
      int r2 = color2 >> 16 & 255;
      int g2 = color2 >> 8 & 255;
      int b2 = color2 & 255;
      int a = (int)((float)a1 + (float)(a2 - a1) * r);
      int red = (int)((float)r1 + (float)(r2 - r1) * r);
      int g = (int)((float)g1 + (float)(g2 - g1) * r);
      int b = (int)((float)b1 + (float)(b2 - b1) * r);
      return a << 24 | red << 16 | g << 8 | b;
   }
}
