package net.auctionmod.render;

import net.minecraft.class_11719;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_327;
import net.minecraft.class_332;
import org.joml.Matrix3x2fStack;

public class FontHelper {
   private static final class_2960 AUCTION_FONT = class_2960.method_60655("auctionmod", "auction_font");
   private static final class_2583 CUSTOM_STYLE;

   public static class_2561 styled(String text) {
      return class_2561.method_43470(text).method_10862(CUSTOM_STYLE);
   }

   public static void draw(class_332 context, class_327 tr, String text, int x, int y, int color) {
      context.method_27535(tr, styled(text), x, y, color);
   }

   public static void drawNoShadow(class_332 context, class_327 tr, String text, int x, int y, int color) {
      context.method_51439(tr, styled(text), x, y, color, false);
   }

   public static int width(class_327 tr, String text) {
      return tr.method_27525(styled(text));
   }

   public static void drawCentered(class_332 context, class_327 tr, String text, int centerX, int y, int color) {
      draw(context, tr, text, centerX - width(tr, text) / 2, y, color);
   }

   public static void drawScaled(class_332 context, class_327 tr, String text, float x, float y, float scale, int color, boolean shadow) {
      Matrix3x2fStack m = context.method_51448();
      m.pushMatrix();
      m.translate(x, y);
      m.scale(scale, scale);
      if (shadow) {
         draw(context, tr, text, 0, 0, color);
      } else {
         drawNoShadow(context, tr, text, 0, 0, color);
      }

      m.popMatrix();
   }

   public static void drawShimmer(class_332 context, class_327 tr, String text, int x, int y, int baseColor, int highlightColor, long timeMs, int periodMs) {
      int total = width(tr, text);
      float sweep = (float)total + 48.0F;
      float pos = (float)(timeMs % (long)periodMs) / (float)periodMs * sweep - 24.0F;
      int cursor = 0;

      int w;
      for(int i = 0; i < text.length(); cursor += w) {
         int cp = text.codePointAt(i);
         int len = Character.charCount(cp);
         String ch = text.substring(i, i + len);
         i += len;
         w = width(tr, ch);
         float d = Math.abs((float)cursor + (float)w / 2.0F - pos);
         float t = Math.max(0.0F, 1.0F - d / 16.0F);
         t = t * t * (3.0F - 2.0F * t);
         draw(context, tr, ch, x + cursor, y, RenderUtils.interpolateColor(baseColor, highlightColor, t));
      }

   }

   public static String trim(class_327 tr, String text, int maxWidth) {
      if (text == null) {
         return "";
      } else if (width(tr, text) <= maxWidth) {
         return text;
      } else {
         String s;
         for(s = text; !s.isEmpty() && width(tr, s + "..") > maxWidth; s = s.substring(0, s.length() - 1)) {
         }

         return s + "..";
      }
   }

   static {
      CUSTOM_STYLE = class_2583.field_24360.method_27704(new class_11719.class_11721(AUCTION_FONT));
   }
}
