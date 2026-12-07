package net.auctionmod.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import net.fabricmc.loader.api.FabricLoader;

public class ConfigManager {
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
   private static final File CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("auctionmod.json").toFile();
   private static AuctionConfig config = new AuctionConfig();

   public static void load() {
      if (CONFIG_FILE.exists()) {
         try {
            FileReader reader = new FileReader(CONFIG_FILE);

            try {
               AuctionConfig loaded = (AuctionConfig)GSON.fromJson(reader, AuctionConfig.class);
               if (loaded != null) {
                  loaded.sanitize();
                  config = loaded;
               }
            } catch (Throwable var4) {
               try {
                  reader.close();
               } catch (Throwable var3) {
                  var4.addSuppressed(var3);
               }

               throw var4;
            }

            reader.close();
         } catch (Exception e) {
            e.printStackTrace();
         }
      } else {
         save();
      }

   }

   public static void save() {
      try {
         File parent = CONFIG_FILE.getParentFile();
         if (parent != null && !parent.exists()) {
            parent.mkdirs();
         }

         FileWriter writer = new FileWriter(CONFIG_FILE);

         try {
            GSON.toJson(config, writer);
         } catch (Throwable var5) {
            try {
               writer.close();
            } catch (Throwable var4) {
               var5.addSuppressed(var4);
            }

            throw var5;
         }

         writer.close();
      } catch (IOException e) {
         e.printStackTrace();
      }

   }

   public static AuctionConfig getConfig() {
      return config;
   }
}
