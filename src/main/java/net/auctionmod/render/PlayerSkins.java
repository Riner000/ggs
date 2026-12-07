package net.auctionmod.render;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import net.minecraft.class_11786;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_634;
import net.minecraft.class_640;
import net.minecraft.class_8685;
import net.minecraft.class_9296;

public final class PlayerSkins {
   private static final Pattern VALID_NAME = Pattern.compile("[A-Za-z0-9_]{3,16}");
   private static final Pattern FORMATTING = Pattern.compile("§[0-9a-fk-orxA-FK-ORX]");
   private static final Map<String, CompletableFuture<Optional<class_11786.class_11787>>> REMOTE = new ConcurrentHashMap();

   private PlayerSkins() {
   }

   public static String normalize(String name) {
      if (name == null) {
         return "";
      } else {
         String s = FORMATTING.matcher(name).replaceAll("").trim();

         int i;
         for(i = 0; i < s.length() && !Character.isLetterOrDigit(s.charAt(i)) && s.charAt(i) != '_'; ++i) {
         }

         return s.substring(i);
      }
   }

   public static class_640 findEntry(String name) {
      class_310 mc = class_310.method_1551();
      if (mc != null && name != null && !name.isBlank()) {
         class_634 handler = mc.method_1562();
         if (handler == null) {
            return null;
         } else {
            class_640 exact = handler.method_2874(name);
            if (exact != null) {
               return exact;
            } else {
               String target = normalize(name);
               if (target.isEmpty()) {
                  return null;
               } else {
                  class_640 byDisplay = null;
                  Pattern word = Pattern.compile("(^|[^A-Za-z0-9_])" + Pattern.quote(target) + "([^A-Za-z0-9_]|$)", 2);

                  for(class_640 entry : handler.method_2880()) {
                     String profileName = entry.method_2966().name();
                     if (profileName != null && (profileName.equalsIgnoreCase(name) || normalize(profileName).equalsIgnoreCase(target))) {
                        return entry;
                     }

                     if (byDisplay == null) {
                        class_2561 display = entry.method_2971();
                        if (display != null && word.matcher(FORMATTING.matcher(display.getString()).replaceAll("")).find()) {
                           byDisplay = entry;
                        }
                     }
                  }

                  return byDisplay;
               }
            }
         }
      } else {
         return null;
      }
   }

   private static CompletableFuture<Optional<class_11786.class_11787>> remote(String name) {
      String target = normalize(name);
      if (!VALID_NAME.matcher(target).matches()) {
         return null;
      } else {
         class_310 mc = class_310.method_1551();
         return mc == null ? null : (CompletableFuture)REMOTE.computeIfAbsent(target.toLowerCase(Locale.ROOT), (key) -> {
            try {
               return mc.method_73362().method_74320(class_9296.method_74889(target));
            } catch (Exception var4) {
               return CompletableFuture.completedFuture(Optional.empty());
            }
         });
      }
   }

   public static void prefetch(String name) {
      if (findEntry(name) == null) {
         remote(name);
      }

   }

   public static class_8685 find(String name) {
      class_640 entry = findEntry(name);
      if (entry != null) {
         return entry.method_52810();
      } else {
         CompletableFuture<Optional<class_11786.class_11787>> future = remote(name);
         if (future != null && future.isDone() && !future.isCompletedExceptionally()) {
            Optional<class_11786.class_11787> result = (Optional)future.getNow(Optional.empty());
            if (result.isPresent()) {
               return ((class_11786.class_11787)result.get()).method_73503();
            }
         }

         return null;
      }
   }

   public static Status status(String name) {
      if (findEntry(name) != null) {
         return PlayerSkins.Status.FOUND;
      } else {
         CompletableFuture<Optional<class_11786.class_11787>> future = remote(name);
         if (future == null) {
            return PlayerSkins.Status.NOT_FOUND;
         } else if (!future.isDone()) {
            return PlayerSkins.Status.LOADING;
         } else if (future.isCompletedExceptionally()) {
            return PlayerSkins.Status.NOT_FOUND;
         } else {
            return ((Optional)future.getNow(Optional.empty())).isPresent() ? PlayerSkins.Status.FOUND : PlayerSkins.Status.NOT_FOUND;
         }
      }
   }

   public static enum Status {
      FOUND,
      LOADING,
      NOT_FOUND;

      // $FF: synthetic method
      private static Status[] $values() {
         return new Status[]{FOUND, LOADING, NOT_FOUND};
      }
   }
}
