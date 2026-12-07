package net.auctionmod.chat;

import java.text.Normalizer;
import java.text.Normalizer.Form;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.auctionmod.core.AuctionSession;
import net.auctionmod.core.MoneyParser;
import net.minecraft.class_2561;
import net.minecraft.class_310;

public class ChatPaymentListener {
   private static final Pattern VIETNAMESE_PAYMENT_PATTERN = Pattern.compile("(?:^|[^A-Za-z0-9_.])(\\.?[A-Za-z0-9_]{3,16})\\s+đã\\s+(?:trả|chuyển)\\s+cho\\s+bạn\\s+\\$\\s*([0-9.,]+[kKmMbB]?)", 66);
   private static final Pattern VIETNAMESE_RECEIVED_PATTERN = Pattern.compile("bạn\\s+nhận\\s+được\\s+\\$\\s*([0-9.,]+[kKmMbB]?)\\s+từ\\s+(\\.?[A-Za-z0-9_]{3,16})(?![A-Za-z0-9_])", 66);
   private static final Pattern ENGLISH_PAYMENT_PATTERN = Pattern.compile("(?:^|[^A-Za-z0-9_.])(\\.?[A-Za-z0-9_]{3,16})\\s+paid\\s+you\\s+\\$\\s*([0-9.,]+[kKmMbB]?)", 2);

   public static ParsedPayment parsePaymentMessage(String raw) {
      if (raw != null && !raw.isEmpty()) {
         String clean = Normalizer.normalize(raw.replaceAll("§[0-9a-fk-orxA-FK-ORX]", ""), Form.NFC).trim();
         if (clean.isEmpty()) {
            return null;
         } else {
            Matcher viMatcher = VIETNAMESE_PAYMENT_PATTERN.matcher(clean);
            if (viMatcher.find()) {
               String player = viMatcher.group(1);
               double amount = MoneyParser.parseAmount(viMatcher.group(2));
               if (amount > (double)0.0F) {
                  return new ParsedPayment(player, amount);
               }
            }

            Matcher viReceivedMatcher = VIETNAMESE_RECEIVED_PATTERN.matcher(clean);
            if (viReceivedMatcher.find()) {
               String player = viReceivedMatcher.group(2);
               double amount = MoneyParser.parseAmount(viReceivedMatcher.group(1));
               if (amount > (double)0.0F) {
                  return new ParsedPayment(player, amount);
               }
            }

            Matcher enMatcher = ENGLISH_PAYMENT_PATTERN.matcher(clean);
            if (enMatcher.find()) {
               String player = enMatcher.group(1);
               double amount = MoneyParser.parseAmount(enMatcher.group(2));
               if (amount > (double)0.0F) {
                  return new ParsedPayment(player, amount);
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   public static void onChatMessage(class_2561 text) {
      if (text != null) {
         AuctionSession session = AuctionSession.getInstance();
         if (session.isRunning()) {
            class_310 client = class_310.method_1551();
            if (client != null) {
               ParsedPayment payment = parsePaymentMessage(text.getString());
               if (payment != null) {
                  client.execute(() -> session.registerBid(payment.player(), payment.amount(), client));
               }

            }
         }
      }
   }

   public static record ParsedPayment(String player, double amount) {
   }
}
