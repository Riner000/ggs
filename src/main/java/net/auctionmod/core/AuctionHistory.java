package net.auctionmod.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

public final class AuctionHistory {
   private static final int MAX_ENTRIES = 200;
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
   private static final Type LIST_TYPE = (new TypeToken<List<Entry>>() {
   }).getType();
   private static final List<Entry> ENTRIES = new ArrayList();
   private static boolean loaded = false;

   private AuctionHistory() {
   }

   private static Path file() {
      return FabricLoader.getInstance().getConfigDir().resolve("auctionmod_history.json");
   }

   public static synchronized void load() {
      loaded = true;
      ENTRIES.clear();
      Path path = file();
      if (Files.exists(path, new LinkOption[0])) {
         try {
            Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);

            try {
               List<Entry> list = (List)GSON.fromJson(reader, LIST_TYPE);
               if (list != null) {
                  for(Entry e : list) {
                     if (e != null) {
                        ENTRIES.add(e);
                     }
                  }
               }
            } catch (Throwable var6) {
               if (reader != null) {
                  try {
                     reader.close();
                  } catch (Throwable var5) {
                     var6.addSuppressed(var5);
                  }
               }

               throw var6;
            }

            if (reader != null) {
               reader.close();
            }
         } catch (Exception e) {
            e.printStackTrace();
         }

      }
   }

   private static void save() {
      try {
         Path path = file();
         Files.createDirectories(path.getParent());
         Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8);

         try {
            GSON.toJson(ENTRIES, LIST_TYPE, writer);
         } catch (Throwable var5) {
            if (writer != null) {
               try {
                  writer.close();
               } catch (Throwable var4) {
                  var5.addSuppressed(var4);
               }
            }

            throw var5;
         }

         if (writer != null) {
            writer.close();
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   private static void ensureLoaded() {
      if (!loaded) {
         load();
      }

   }

   public static synchronized void add(class_1799 prize, String winner, double amount) {
      ensureLoaded();
      Entry e = new Entry();
      e.itemId = prize != null && !prize.method_7960() ? class_7923.field_41178.method_10221(prize.method_7909()).toString() : "minecraft:air";
      e.count = prize != null && !prize.method_7960() ? prize.method_7947() : 1;
      e.winner = winner == null ? "" : winner;
      e.amount = amount;
      e.time = System.currentTimeMillis();
      ENTRIES.add(0, e);

      while(ENTRIES.size() > 200) {
         ENTRIES.remove(ENTRIES.size() - 1);
      }

      save();
   }

   public static synchronized void clear() {
      ensureLoaded();
      ENTRIES.clear();
      save();
   }

   public static synchronized List<Entry> entries() {
      ensureLoaded();
      return Collections.unmodifiableList(new ArrayList(ENTRIES));
   }

   public static synchronized int count() {
      ensureLoaded();
      return ENTRIES.size();
   }

   public static synchronized double totalAmount() {
      ensureLoaded();
      double sum = (double)0.0F;

      for(Entry e : ENTRIES) {
         sum += e.amount;
      }

      return sum;
   }

   public static synchronized double maxAmount() {
      ensureLoaded();
      double max = (double)0.0F;

      for(Entry e : ENTRIES) {
         max = Math.max(max, e.amount);
      }

      return max;
   }

   public static final class Entry {
      public String itemId = "minecraft:air";
      public int count = 1;
      public String winner = "";
      public double amount = (double)0.0F;
      public long time = 0L;
      private transient class_1799 cachedStack;

      public class_1799 toStack() {
         if (this.cachedStack == null) {
            class_2960 id = class_2960.method_12829(this.itemId == null ? "" : this.itemId);
            class_1792 item = id != null && class_7923.field_41178.method_10250(id) ? (class_1792)class_7923.field_41178.method_63535(id) : class_1802.field_8077;
            this.cachedStack = new class_1799(item, Math.max(1, this.count));
         }

         return this.cachedStack;
      }
   }
}
