package net.auctionmod.core;

import java.util.Locale;

public class MoneyParser {
   public static double parseAmount(String raw) {
      if (raw == null) {
         return (double)0.0F;
      } else {
         String clean = raw.trim().replace(",", "");
         if (clean.endsWith(".") || clean.endsWith("!")) {
            clean = clean.substring(0, clean.length() - 1).trim();
         }

         if (clean.isEmpty()) {
            return (double)0.0F;
         } else {
            char lastChar = Character.toLowerCase(clean.charAt(clean.length() - 1));
            double multiplier = (double)1.0F;
            String numberPart = clean;
            if (lastChar == 'k') {
               multiplier = (double)1000.0F;
               numberPart = clean.substring(0, clean.length() - 1).trim();
            } else if (lastChar == 'm') {
               multiplier = (double)1000000.0F;
               numberPart = clean.substring(0, clean.length() - 1).trim();
            } else if (lastChar == 'b') {
               multiplier = (double)1.0E9F;
               numberPart = clean.substring(0, clean.length() - 1).trim();
            }

            try {
               double value = Double.parseDouble(numberPart);
               return Math.max((double)0.0F, value * multiplier);
            } catch (NumberFormatException var8) {
               return (double)0.0F;
            }
         }
      }
   }

   public static String formatMoney(double amount) {
      if (amount <= (double)0.0F) {
         return "0";
      } else if (amount >= (double)1.0E9F) {
         double val = amount / (double)1.0E9F;
         return formatCompact(val) + "B";
      } else if (amount >= (double)1000000.0F) {
         double val = amount / (double)1000000.0F;
         return formatCompact(val) + "M";
      } else if (amount >= (double)1000.0F) {
         double val = amount / (double)1000.0F;
         return formatCompact(val) + "K";
      } else {
         return amount == (double)((long)amount) ? String.format(Locale.US, "%d", (long)amount) : String.format(Locale.US, "%.1f", amount);
      }
   }

   private static String formatCompact(double val) {
      if (val == (double)((long)val)) {
         return String.format(Locale.US, "%d", (long)val);
      } else {
         String str = String.format(Locale.US, "%.2f", val);
         if (str.endsWith("0")) {
            str = str.substring(0, str.length() - 1);
         }

         if (str.endsWith(".0")) {
            str = str.substring(0, str.length() - 2);
         }

         return str;
      }
   }
}
