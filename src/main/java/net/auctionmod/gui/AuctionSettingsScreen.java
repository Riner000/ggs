package net.auctionmod.gui;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import net.auctionmod.config.AuctionConfig;
import net.auctionmod.config.ConfigManager;
import net.auctionmod.core.AuctionHistory;
import net.auctionmod.core.AuctionSession;
import net.auctionmod.core.MoneyParser;
import net.auctionmod.fx.Easing;
import net.auctionmod.gui.widget.ChipGroup;
import net.auctionmod.gui.widget.ColorSwatchRow;
import net.auctionmod.gui.widget.ModernButton;
import net.auctionmod.gui.widget.ModernSlider;
import net.auctionmod.gui.widget.SidebarTab;
import net.auctionmod.gui.widget.ToggleRow;
import net.auctionmod.render.FontHelper;
import net.auctionmod.render.PlayerSkins;
import net.auctionmod.render.RenderUtils;
import net.auctionmod.render.Theme;
import net.auctionmod.sound.AuctionSounds;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_156;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1814;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_342;
import net.minecraft.class_364;
import net.minecraft.class_437;
import net.minecraft.class_7532;
import net.minecraft.class_7923;
import net.minecraft.class_8685;
import org.joml.Matrix3x2fStack;

public class AuctionSettingsScreen extends class_437 {
   public static final int PANEL_WIDTH = 330;
   public static final int PANEL_HEIGHT = 226;
   private static final int SIDEBAR_W = 78;
   private static final int CONTENT_X = 88;
   private static final int CONTENT_W = 232;
   private static final String[] TAB_NAMES = new String[]{"Phiên", "Hiệu ứng", "Âm thanh", "Giao diện", "Lịch sử"};
   private static final int TAB_HISTORY = 4;
   private static final int CARD_Y = 27;
   private static final int CARD_H = 58;
   private static final int ID_BOX_X = 56;
   private static final int ID_BOX_W = 128;
   private static final int COUNT_BOX_X = 188;
   private static final int COUNT_BOX_W = 36;
   private static final int FIELD_BOX_H = 15;
   private static final int CHIP_W = 38;
   private static final int CHIP_GAP = 4;
   private static final int CUSTOM_BOX_X = 170;
   private static final int CUSTOM_BOX_W = 62;
   private static final int CUSTOM_BOX_H = 14;
   private static final int TIME_ROW_Y = 101;
   private static final int MIN_ROW_Y = 131;
   private static final int SUGGEST_Y = 64;
   private static final int MAX_VISIBLE_SUGGESTIONS = 5;
   private static final int[] TIME_VALUES = new int[]{30, 60, 120, 300};
   private static final String[] TIME_LABELS = new String[]{"30s", "1 phút", "2 phút", "5 phút"};
   private static final double[] MIN_VALUES = new double[]{(double)0.0F, (double)10000.0F, (double)100000.0F, (double)1000000.0F};
   private static final String[] MIN_LABELS = new String[]{"Không", "10K", "100K", "1M"};
   private static final int HISTORY_TOP = 63;
   private static final int HISTORY_ROW_H = 22;
   private static final int HISTORY_ROWS = 6;
   private static final class_1799 LOGO;
   private static final class_1799[] TAB_ICONS;
   private static final class_1792[] THEME_DYES;
   private static int lastTab;
   private final AuctionConfig config = ConfigManager.getConfig();
   private class_1799 selectedPrize;
   private int currentTab;
   private int slideOffset;
   private long openMs;
   private long tabSwitchMs;
   private final SidebarTab[] tabs;
   private final List<List<class_339>> tabWidgets;
   private ModernButton closeBtn;
   private class_342 itemIdField;
   private class_342 countField;
   private class_342 timerField;
   private class_342 minBidField;
   private ChipGroup timeChips;
   private ChipGroup minChips;
   private ToggleRow cumulativeToggle;
   private ModernButton startBtn;
   private ModernButton cancelBtn;
   private int customPrefixW;
   private int countPrefixW;
   private ToggleRow confettiToggle;
   private ToggleRow fireworks2dToggle;
   private ToggleRow worldFireworksToggle;
   private ToggleRow shakeToggle;
   private ToggleRow revealToggle;
   private ToggleRow modelToggle;
   private ModernSlider densitySlider;
   private ModernButton testWinBtn;
   private ToggleRow soundToggle;
   private ModernSlider volumeSlider;
   private final List<ModernButton> soundButtons;
   private ColorSwatchRow swatchRow;
   private ModernSlider hudScaleSlider;
   private ModernSlider bgOpacitySlider;
   private ToggleRow glowToggle;
   private ModernButton clearHistoryBtn;
   private int historyScroll;
   private long clearArmedMs;
   private boolean isPanelDragging;
   private double dragOriginMouseX;
   private double dragOriginMouseY;
   private int dragOriginOffsetX;
   private int dragOriginOffsetY;
   private final List<class_2960> suggestedIds;
   private int suggestionIndex;
   private int suggestionScrollOffset;
   private String statusMessage;
   private int statusMessageColor;
   private String alertMessage;
   private int alertColor;
   private long alertMs;

   public AuctionSettingsScreen() {
      super(class_2561.method_43470("Cài đặt đấu giá"));
      this.currentTab = lastTab;
      this.slideOffset = 0;
      this.openMs = -1L;
      this.tabSwitchMs = -100000L;
      this.tabs = new SidebarTab[TAB_NAMES.length];
      this.tabWidgets = new ArrayList();
      this.customPrefixW = 22;
      this.countPrefixW = 5;
      this.soundButtons = new ArrayList();
      this.historyScroll = 0;
      this.clearArmedMs = -1L;
      this.isPanelDragging = false;
      this.dragOriginMouseX = (double)0.0F;
      this.dragOriginMouseY = (double)0.0F;
      this.dragOriginOffsetX = 0;
      this.dragOriginOffsetY = 0;
      this.suggestedIds = new ArrayList();
      this.suggestionIndex = 0;
      this.suggestionScrollOffset = 0;
      this.statusMessage = "";
      this.statusMessageColor = -7035976;
      this.alertMessage = "";
      this.alertColor = -44462;
      this.alertMs = -100000L;
      AuctionSession session = AuctionSession.getInstance();
      if (session.getPrizeStack() != null && !session.getPrizeStack().method_7960()) {
         this.selectedPrize = session.getPrizeStack().method_7972();
      } else {
         class_1792 defaultItem = class_1802.field_8833;
         if (this.config.defaultItemId != null && !this.config.defaultItemId.isEmpty()) {
            class_2960 savedId = class_2960.method_12829(this.config.defaultItemId);
            if (savedId != null && class_7923.field_41178.method_10250(savedId)) {
               defaultItem = (class_1792)class_7923.field_41178.method_63535(savedId);
            }
         }

         int defaultCount = Math.max(1, this.config.defaultItemCount);
         this.selectedPrize = new class_1799(defaultItem, defaultCount);
      }

   }

   public int getPanelX() {
      int baseX = (this.field_22789 - 330) / 2;
      int px = baseX + this.config.settingsOffsetX;
      return Math.max(0, Math.min(this.field_22789 - 330, px));
   }

   public int getPanelY() {
      int baseY = (this.field_22790 - 226) / 2;
      int py = baseY + this.config.settingsOffsetY;
      return Math.max(0, Math.min(this.field_22790 - 226, py));
   }

   private class_342 makeField(int innerWidth, int maxLength, String value, String name) {
      class_342 field = new class_342(this.field_22793, 0, 0, Math.max(10, innerWidth), 10, class_2561.method_43470(name));
      field.method_1858(false);
      field.method_1880(maxLength);
      field.method_1852(value);
      field.method_1868(-1906448);
      return field;
   }

   private <T extends class_339> T addTab(int tab, T widget) {
      ((List)this.tabWidgets.get(tab)).add(widget);
      return (T)(this.method_37063(widget));
   }

   private class_1799 themeDye() {
      int color = this.config.themeColor | -16777216;

      for(int i = 0; i < Theme.PRESETS.length && i < THEME_DYES.length; ++i) {
         if ((Theme.PRESETS[i] | -16777216) == color) {
            return new class_1799(THEME_DYES[i]);
         }
      }

      return new class_1799(class_1802.field_8296);
   }

   protected void method_25426() {
      String idText = this.itemIdField != null ? this.itemIdField.method_1882() : class_7923.field_41178.method_10221(this.selectedPrize.method_7909()).toString();
      String countText = this.countField != null ? this.countField.method_1882() : String.valueOf(this.selectedPrize.method_7947());
      String timerText = this.timerField != null ? this.timerField.method_1882() : String.valueOf(this.config.defaultTimerSeconds);
      String minText = this.minBidField != null ? this.minBidField.method_1882() : (this.config.minimumStartBid > (double)0.0F ? MoneyParser.formatMoney(this.config.minimumStartBid) : "0");
      this.customPrefixW = FontHelper.width(this.field_22793, "Khác:");
      this.countPrefixW = FontHelper.width(this.field_22793, "x");
      this.tabWidgets.clear();
      this.soundButtons.clear();

      for(int i = 0; i < TAB_NAMES.length; ++i) {
         this.tabWidgets.add(new ArrayList());
      }

      for(int i = 0; i < TAB_NAMES.length; ++i) {
         final int idx = i;
         this.tabs[idx] = (SidebarTab)this.method_37063(new SidebarTab(0, 0, 70, 20, TAB_NAMES[idx], () -> idx == 3 ? this.themeDye() : TAB_ICONS[idx], () -> this.currentTab == idx, () -> this.switchTab(idx)));
      }

      this.closeBtn = (ModernButton)this.method_37063(new ModernButton(0, 0, 70, 18, "Đóng", this::method_25419));
      this.itemIdField = (class_342)this.addTab(0, this.makeField(120, 64, idText, "ID"));
      this.itemIdField.method_1863(this::onItemTextChanged);
      this.countField = (class_342)this.addTab(0, this.makeField(26 - this.countPrefixW, 5, countText, "SL"));
      this.countField.method_1863((text) -> this.updateSelectedItem());
      this.timerField = (class_342)this.addTab(0, this.makeField(52 - this.customPrefixW, 6, timerText, "Thời gian"));
      this.minBidField = (class_342)this.addTab(0, this.makeField(52 - this.customPrefixW, 12, minText, "Min"));
      this.timeChips = (ChipGroup)this.addTab(0, new ChipGroup(0, 0, 38, 14, 4, TIME_LABELS, this::selectedTimeChip, (ix) -> this.timerField.method_1852(String.valueOf(TIME_VALUES[ix]))));
      this.minChips = (ChipGroup)this.addTab(0, new ChipGroup(0, 0, 38, 14, 4, MIN_LABELS, this::selectedMinChip, (ix) -> this.minBidField.method_1852(MIN_VALUES[ix] <= (double)0.0F ? "0" : MoneyParser.formatMoney(MIN_VALUES[ix]))));
      this.cumulativeToggle = (ToggleRow)this.addTab(0, new ToggleRow(0, 0, 232, 18, "Cộng dồn tiền nhiều lần chuyển", () -> this.config.cumulativeBids, (v) -> this.config.cumulativeBids = v));
      this.startBtn = (ModernButton)this.addTab(0, (new ModernButton(0, 0, 112, 20, "Bắt đầu", this::startAuction)).accent(-16725933));
      this.cancelBtn = (ModernButton)this.addTab(0, (new ModernButton(0, 0, 112, 20, "Hủy bỏ", this::cancelAuction)).accent(-44462));
      this.confettiToggle = (ToggleRow)this.addTab(1, new ToggleRow(0, 0, 232, 18, "Pháo giấy khi thắng", () -> this.config.enableConfetti, (v) -> this.config.enableConfetti = v));
      this.fireworks2dToggle = (ToggleRow)this.addTab(1, new ToggleRow(0, 0, 232, 18, "Pháo hoa 2D trên màn hình", () -> this.config.enableFireworks2D, (v) -> this.config.enableFireworks2D = v));
      this.worldFireworksToggle = (ToggleRow)this.addTab(1, new ToggleRow(0, 0, 232, 18, "Pháo hoa 3D trong thế giới", () -> this.config.enableWorldFireworks, (v) -> this.config.enableWorldFireworks = v));
      this.shakeToggle = (ToggleRow)this.addTab(1, new ToggleRow(0, 0, 232, 18, "Rung HUD khi có giá mới", () -> this.config.enableScreenShake, (v) -> this.config.enableScreenShake = v));
      this.revealToggle = (ToggleRow)this.addTab(1, new ToggleRow(0, 0, 232, 18, "Quay tên trước khi công bố", () -> this.config.enableWinnerReveal, (v) -> this.config.enableWinnerReveal = v));
      this.modelToggle = (ToggleRow)this.addTab(1, new ToggleRow(0, 0, 232, 18, "Nhân vật 3D người thắng", () -> this.config.enableWinnerModel, (v) -> this.config.enableWinnerModel = v));
      this.densitySlider = (ModernSlider)this.addTab(1, new ModernSlider(0, 0, 232, 24, "Mật độ hạt", (double)0.25F, (double)2.0F, 0.05, () -> (double)this.config.particleDensity, (v) -> this.config.particleDensity = (float)v, (v) -> Math.round(v * (double)100.0F) + "%"));
      this.testWinBtn = (ModernButton)this.addTab(1, (new ModernButton(0, 0, 232, 20, "Thử hiệu ứng chiến thắng", this::previewWinner)).accent(-10496));
      this.soundToggle = (ToggleRow)this.addTab(2, new ToggleRow(0, 0, 232, 18, "Bật âm thanh", () -> this.config.enableSounds, (v) -> this.config.enableSounds = v));
      this.volumeSlider = (ModernSlider)this.addTab(2, new ModernSlider(0, 0, 232, 24, "Âm lượng tổng", (double)0.0F, (double)1.0F, 0.05, () -> (double)this.config.masterVolume, (v) -> this.config.masterVolume = (float)v, (v) -> Math.round(v * (double)100.0F) + "%"));
      this.addSoundButton("Bắt đầu phiên", AuctionSounds::auctionStart);
      this.addSoundButton("Giá mới", () -> AuctionSounds.newTopBid(2));
      this.addSoundButton("Tích tắc", () -> AuctionSounds.countdownTick(3));
      this.addSoundButton("Pháo giấy", AuctionSounds::confettiPop);
      this.addSoundButton("Pháo hoa", AuctionSounds::fireworkPreview);
      this.addSoundButton("Chiến thắng", AuctionSounds::win);
      this.swatchRow = (ColorSwatchRow)this.addTab(3, new ColorSwatchRow(0, 0, Theme.PRESETS, Theme.PRESET_NAMES, () -> this.config.themeColor, (c) -> this.config.themeColor = c));
      this.hudScaleSlider = (ModernSlider)this.addTab(3, new ModernSlider(0, 0, 232, 24, "Tỷ lệ HUD", (double)0.75F, (double)1.5F, 0.05, () -> (double)this.config.hudScale, (v) -> this.config.hudScale = (float)v, (v) -> Math.round(v * (double)100.0F) + "%"));
      this.bgOpacitySlider = (ModernSlider)this.addTab(3, new ModernSlider(0, 0, 232, 24, "Độ đậm nền HUD", 0.4, (double)1.0F, 0.05, () -> (double)this.config.backgroundOpacity, (v) -> this.config.backgroundOpacity = (float)v, (v) -> Math.round(v * (double)100.0F) + "%"));
      this.glowToggle = (ToggleRow)this.addTab(3, new ToggleRow(0, 0, 232, 18, "Viền phát sáng \"thở\"", () -> this.config.enableGlowPulse, (v) -> this.config.enableGlowPulse = v));
      this.clearHistoryBtn = (ModernButton)this.addTab(4, (new ModernButton(0, 0, 80, 20, "Xóa lịch sử", this::clearHistory)).accent(-44462));
      this.applyTabVisibility();
      this.layoutWidgets();
      this.updateSelectedItem();
   }

   private void addSoundButton(String label, Runnable sound) {
      this.soundButtons.add((ModernButton)this.addTab(2, (new ModernButton(0, 0, 112, 20, label, sound)).silent()));
   }

   private int selectedTimeChip() {
      try {
         int v = Integer.parseInt(this.timerField.method_1882().trim());

         for(int i = 0; i < TIME_VALUES.length; ++i) {
            if (TIME_VALUES[i] == v) {
               return i;
            }
         }
      } catch (Exception var3) {
      }

      return -1;
   }

   private int selectedMinChip() {
      String text = this.minBidField.method_1882().trim();
      if (text.isEmpty()) {
         return 0;
      } else {
         double v = MoneyParser.parseAmount(text);

         for(int i = 0; i < MIN_VALUES.length; ++i) {
            if (Math.abs(MIN_VALUES[i] - v) < (double)0.5F) {
               return i;
            }
         }

         return -1;
      }
   }

   private void switchTab(int index) {
      if (index != this.currentTab) {
         this.currentTab = index;
         lastTab = index;
         this.tabSwitchMs = class_156.method_658();
         this.method_25395((class_364)null);
         this.applyTabVisibility();
      }
   }

   private void applyTabVisibility() {
      for(int t = 0; t < this.tabWidgets.size(); ++t) {
         for(class_339 w : this.tabWidgets.get(t)) {
            w.field_22764 = t == this.currentTab;
         }
      }

   }

   private static void place(class_339 widget, int x, int y) {
      widget.method_46421(x);
      widget.method_46419(y);
   }

   private static void placeField(class_342 field, int boxX, int boxY, int boxH, int prefixW) {
      field.method_46421(boxX + 4 + (prefixW > 0 ? prefixW + 2 : 0));
      field.method_46419(boxY + (boxH - 8) / 2 + 1);
   }

   private void layoutWidgets() {
      int px = this.getPanelX();
      int py = this.getPanelY();
      int cx = px + 88 + this.slideOffset;

      for(int i = 0; i < this.tabs.length; ++i) {
         place(this.tabs[i], px + 6, py + 28 + i * 22);
      }

      place(this.closeBtn, px + 6, py + 226 - 26);
      placeField(this.itemIdField, cx + 56, py + 27 + 21, 15, 0);
      placeField(this.countField, cx + 188, py + 27 + 21, 15, this.countPrefixW);
      place(this.timeChips, cx, py + 101);
      placeField(this.timerField, cx + 170, py + 101, 14, this.customPrefixW);
      place(this.minChips, cx, py + 131);
      placeField(this.minBidField, cx + 170, py + 131, 14, this.customPrefixW);
      place(this.cumulativeToggle, cx, py + 152);
      place(this.startBtn, cx, py + 226 - 28);
      place(this.cancelBtn, cx + 120, py + 226 - 28);
      place(this.confettiToggle, cx, py + 28);
      place(this.fireworks2dToggle, cx, py + 48);
      place(this.worldFireworksToggle, cx, py + 68);
      place(this.shakeToggle, cx, py + 88);
      place(this.revealToggle, cx, py + 108);
      place(this.modelToggle, cx, py + 128);
      place(this.densitySlider, cx, py + 152);
      place(this.testWinBtn, cx, py + 226 - 28);
      place(this.soundToggle, cx, py + 28);
      place(this.volumeSlider, cx, py + 52);

      for(int i = 0; i < this.soundButtons.size(); ++i) {
         place((class_339)this.soundButtons.get(i), cx + i % 2 * 120, py + 92 + i / 2 * 24);
      }

      place(this.swatchRow, cx + 1, py + 41);
      place(this.hudScaleSlider, cx, py + 68);
      place(this.bgOpacitySlider, cx, py + 98);
      place(this.glowToggle, cx, py + 130);
      place(this.clearHistoryBtn, cx, py + 226 - 28);
   }

   private void setAlert(String message, int color) {
      this.alertMessage = message;
      this.alertColor = color;
      this.alertMs = class_156.method_658();
   }

   private void startAuction() {
      int seconds;
      try {
         seconds = Integer.parseInt(this.timerField.method_1882().trim());
         if (seconds <= 0) {
            throw new NumberFormatException();
         }
      } catch (NumberFormatException var4) {
         this.setAlert("Số giây không hợp lệ!", -44462);
         return;
      }

      double minBid = MoneyParser.parseAmount(this.minBidField.method_1882().trim());
      this.updateSelectedItem();
      if (!this.hasValidPrize()) {
         this.setAlert("Hãy chọn vật phẩm hợp lệ!", -44462);
      } else {
         this.config.defaultTimerSeconds = seconds;
         this.config.minimumStartBid = minBid;
         this.config.defaultItemId = class_7923.field_41178.method_10221(this.selectedPrize.method_7909()).toString();
         this.config.defaultItemCount = this.selectedPrize.method_7947();
         ConfigManager.save();
         AuctionSession.getInstance().startAuction(seconds, this.selectedPrize, minBid);
         this.method_25419();
      }
   }

   private void cancelAuction() {
      AuctionSession.getInstance().cancelAuction();
      this.setAlert("Đã hủy phiên đấu giá.", -19712);
   }

   private void clearHistory() {
      long now = class_156.method_658();
      if (this.clearArmedMs > 0L && now - this.clearArmedMs < 3000L) {
         AuctionHistory.clear();
         this.historyScroll = 0;
         this.clearArmedMs = -1L;
         this.clearHistoryBtn.method_25355(class_2561.method_43470("Xóa lịch sử"));
      } else {
         this.clearArmedMs = now;
         this.clearHistoryBtn.method_25355(class_2561.method_43470("Bấm lần nữa"));
      }

   }

   private void previewWinner() {
      if (this.field_22787 != null) {
         this.updateSelectedItem();
         String name = this.field_22787.method_1548().method_1676();
         List<String> candidates = new ArrayList(List.of("Steve", "Alex", "Notch", "Herobrine", "Jeb_"));
         candidates.addAll(0, AuctionSession.getInstance().getCumulativeBids().keySet());
         ConfigManager.save();
         this.field_22787.method_1507(new AuctionWinnerScreen(name, (double)2500000.0F, this.selectedPrize, candidates, this));
      }
   }

   private boolean hasValidPrize() {
      return this.selectedPrize != null && !this.selectedPrize.method_7960() && !this.selectedPrize.method_31574(class_1802.field_8162);
   }

   private int getParsedCount() {
      if (this.countField == null) {
         return 1;
      } else {
         try {
            int c = Integer.parseInt(this.countField.method_1882().trim());
            return Math.max(1, Math.min(9999, c));
         } catch (Exception var2) {
            return 1;
         }
      }
   }

   private void onItemTextChanged(String query) {
      this.suggestedIds.clear();
      this.suggestionIndex = 0;
      this.suggestionScrollOffset = 0;
      if (query != null && !query.trim().isEmpty()) {
         String q = query.toLowerCase().trim();
         String searchQ = q.startsWith("minecraft:") ? q.substring(10) : q;
         List<class_2960> prefixMatches = new ArrayList();
         List<class_2960> containMatches = new ArrayList();

         for(class_2960 id : class_7923.field_41178.method_10235()) {
            class_1792 item = (class_1792)class_7923.field_41178.method_63535(id);
            if (item != class_1802.field_8162) {
               String path = id.method_12832().toLowerCase();
               String full = id.toString().toLowerCase();
               if (!path.startsWith(searchQ) && !full.startsWith(q)) {
                  if (path.contains(searchQ) || full.contains(q)) {
                     containMatches.add(id);
                  }
               } else {
                  prefixMatches.add(id);
               }

               if (prefixMatches.size() + containMatches.size() >= 30) {
                  break;
               }
            }
         }

         this.suggestedIds.addAll(prefixMatches);
         this.suggestedIds.addAll(containMatches);
         this.updateSelectedItem();
      } else {
         this.updateSelectedItem();
      }
   }

   private void updateSelectedItem() {
      if (this.itemIdField != null) {
         String raw = this.itemIdField.method_1882().trim();
         if (raw.isEmpty()) {
            this.statusMessage = "Nhập ID vật phẩm...";
            this.statusMessageColor = -7035976;
         } else {
            if (!raw.contains(":")) {
               raw = "minecraft:" + raw;
            }

            class_2960 id = class_2960.method_12829(raw);
            if (id != null && class_7923.field_41178.method_10250(id)) {
               class_1792 item = (class_1792)class_7923.field_41178.method_63535(id);
               if (item != class_1802.field_8162) {
                  this.selectedPrize = new class_1799(item, this.getParsedCount());
                  this.statusMessage = "Đã chọn vật phẩm";
                  this.statusMessageColor = -16718218;
                  return;
               }
            }

            this.statusMessage = "Không tìm thấy ID!";
            this.statusMessageColor = -44462;
         }
      }
   }

   public boolean method_25404(class_11908 keyInput) {
      if (keyInput.comp_4795() == 258 && this.currentTab == 0 && this.itemIdField != null && this.itemIdField.method_25370() && !this.suggestedIds.isEmpty()) {
         if (this.suggestionIndex >= this.suggestedIds.size()) {
            this.suggestionIndex = 0;
         }

         class_2960 chosen = (class_2960)this.suggestedIds.get(this.suggestionIndex);
         this.itemIdField.method_1852(chosen.toString());
         this.suggestionIndex = (this.suggestionIndex + 1) % this.suggestedIds.size();
         this.updateSelectedItem();
         return true;
      } else {
         return super.method_25404(keyInput);
      }
   }

   private boolean isSuggestionHovered(double mouseX, double mouseY, int sx, int sy) {
      if (this.currentTab == 0 && !this.suggestedIds.isEmpty() && this.itemIdField != null && this.itemIdField.method_25370()) {
         int maxH = Math.min(5, this.suggestedIds.size()) * 18;
         return mouseX >= (double)sx && mouseX <= (double)(sx + 128) && mouseY >= (double)sy && mouseY <= (double)(sy + maxH);
      } else {
         return false;
      }
   }

   private boolean isOverHistoryList(double mouseX, double mouseY) {
      int cx = this.getPanelX() + 88;
      int top = this.getPanelY() + 63;
      return this.currentTab == 4 && mouseX >= (double)cx && mouseX <= (double)(cx + 232) && mouseY >= (double)top && mouseY <= (double)(top + 132);
   }

   public boolean method_25402(class_11909 click, boolean bl) {
      double mouseX = click.comp_4798();
      double mouseY = click.comp_4799();
      int button = click.method_74245();
      int px = this.getPanelX();
      int py = this.getPanelY();
      int sx = px + 88 + 56;
      int sy = py + 64;
      if (button == 0 && this.isSuggestionHovered(mouseX, mouseY, sx, sy)) {
         int maxVisible = Math.min(5, this.suggestedIds.size());

         for(int i = 0; i < maxVisible; ++i) {
            int actualIndex = i + this.suggestionScrollOffset;
            if (actualIndex >= this.suggestedIds.size()) {
               break;
            }

            int rowY = sy + i * 18;
            if (mouseY >= (double)rowY && mouseY < (double)(rowY + 18)) {
               this.itemIdField.method_1852(((class_2960)this.suggestedIds.get(actualIndex)).toString());
               this.suggestedIds.clear();
               this.updateSelectedItem();
               AuctionSounds.click();
               return true;
            }
         }
      }

      if (button == 1 && mouseX >= (double)px && mouseX <= (double)(px + 330) && mouseY >= (double)py && mouseY <= (double)(py + 22)) {
         this.config.settingsOffsetX = 0;
         this.config.settingsOffsetY = 0;
         this.layoutWidgets();
         ConfigManager.save();
         return true;
      } else {
         boolean handled = super.method_25402(click, bl);
         if (handled) {
            return true;
         } else if (button == 0 && mouseX >= (double)px && mouseX <= (double)(px + 330) && mouseY >= (double)py && mouseY <= (double)(py + 226)) {
            this.isPanelDragging = true;
            this.dragOriginMouseX = mouseX;
            this.dragOriginMouseY = mouseY;
            this.dragOriginOffsetX = this.config.settingsOffsetX;
            this.dragOriginOffsetY = this.config.settingsOffsetY;
            return true;
         } else {
            return false;
         }
      }
   }

   public boolean method_25403(class_11909 click, double deltaX, double deltaY) {
      if (this.isPanelDragging && click.method_74245() == 0) {
         int dx = (int)(click.comp_4798() - this.dragOriginMouseX);
         int dy = (int)(click.comp_4799() - this.dragOriginMouseY);
         int baseX = (this.field_22789 - 330) / 2;
         int baseY = (this.field_22790 - 226) / 2;
         this.config.settingsOffsetX = Math.max(-baseX, Math.min(this.field_22789 - 330 - baseX, this.dragOriginOffsetX + dx));
         this.config.settingsOffsetY = Math.max(-baseY, Math.min(this.field_22790 - 226 - baseY, this.dragOriginOffsetY + dy));
         this.layoutWidgets();
         return true;
      } else {
         return super.method_25403(click, deltaX, deltaY);
      }
   }

   public boolean method_25406(class_11909 click) {
      if (this.isPanelDragging && click.method_74245() == 0) {
         this.isPanelDragging = false;
         ConfigManager.save();
         return true;
      } else {
         return super.method_25406(click);
      }
   }

   public boolean method_25401(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      int sx = this.getPanelX() + 88 + 56;
      int sy = this.getPanelY() + 64;
      if (this.isSuggestionHovered(mouseX, mouseY, sx, sy)) {
         if (verticalAmount > (double)0.0F) {
            this.suggestionScrollOffset = Math.max(0, this.suggestionScrollOffset - 1);
         } else if (verticalAmount < (double)0.0F) {
            int maxScroll = Math.max(0, this.suggestedIds.size() - 5);
            this.suggestionScrollOffset = Math.min(maxScroll, this.suggestionScrollOffset + 1);
         }

         return true;
      } else if (this.isOverHistoryList(mouseX, mouseY)) {
         int maxScroll = Math.max(0, AuctionHistory.count() - 6);
         if (verticalAmount > (double)0.0F) {
            this.historyScroll = Math.max(0, this.historyScroll - 1);
         } else if (verticalAmount < (double)0.0F) {
            this.historyScroll = Math.min(maxScroll, this.historyScroll + 1);
         }

         return true;
      } else {
         return super.method_25401(mouseX, mouseY, horizontalAmount, verticalAmount);
      }
   }

   public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
      long now = class_156.method_658();
      if (this.openMs < 0L) {
         this.openMs = now;
      }

      if (this.clearArmedMs > 0L && now - this.clearArmedMs >= 3000L) {
         this.clearArmedMs = -1L;
         this.clearHistoryBtn.method_25355(class_2561.method_43470("Xóa lịch sử"));
      }

      float tabP = Easing.outCubic((float)(now - this.tabSwitchMs) / 160.0F);
      this.slideOffset = Math.round((1.0F - tabP) * 8.0F);
      this.layoutWidgets();

      for(class_339 w : this.tabWidgets.get(this.currentTab)) {
         w.method_25350(tabP);
      }

      context.method_25294(0, 0, this.field_22789, this.field_22790, Integer.MIN_VALUE);
      int px = this.getPanelX();
      int py = this.getPanelY();
      int accent = Theme.accent();
      float pop = Easing.outBack((float)(now - this.openMs) / 320.0F);
      float scale = 0.88F + 0.12F * pop;
      float pcx = (float)px + 165.0F;
      float pcy = (float)py + 113.0F;
      Matrix3x2fStack m = context.method_51448();
      m.pushMatrix();
      m.translate(pcx, pcy);
      m.scale(scale, scale);
      m.translate(-pcx, -pcy);
      RenderUtils.drawGlassPanel(context, px, py, 330, 226, this.isPanelDragging ? Theme.accentBright() : accent, this.isPanelDragging ? 1.0F : Theme.pulse(now), 0.96F);
      context.method_51427(LOGO, px + 5, py + 3);
      FontHelper.drawShimmer(context, this.field_22793, "Cài đặt đấu giá", px + 24, py + 7, -19712, -2347, now, 2600);
      this.drawStatusPill(context, px, py, now);
      FontHelper.draw(context, this.field_22793, ":::", px + 330 - 18, py + 7, this.isPanelDragging ? Theme.accentBright() : -10193781);
      RenderUtils.drawFadeLine(context, px + 8, py + 21, 314, accent);
      context.method_25294(px + 78 + 2, py + 26, px + 78 + 3, py + 226 - 6, 352321535);
      int cx = px + 88 + this.slideOffset;
      switch (this.currentTab) {
         case 0:
            this.renderSessionTab(context, cx, py, now);
         case 1:
            break;
         case 2:
            FontHelper.draw(context, this.field_22793, "Nghe thử:", cx + 4, py + 80, -7035976);
            break;
         case 3:
            FontHelper.draw(context, this.field_22793, "Màu chủ đề", cx + 4, py + 28, -7035976);
            FontHelper.draw(context, this.field_22793, "Kéo HUD khi mở chat, chuột phải để về giữa.", cx + 4, py + 154, -10193781);
            break;
         default:
            this.renderHistoryTab(context, cx, py, mouseX, mouseY);
      }

      super.method_25394(context, mouseX, mouseY, delta);
      m.popMatrix();
      if (this.currentTab == 0) {
         this.renderSuggestions(context, mouseX, mouseY, px + 88 + 56, py + 64);
      }

   }

   private void drawStatusPill(class_332 context, int px, int py, long now) {
      AuctionSession session = AuctionSession.getInstance();
      boolean live = session.isRunning();
      String text;
      if (live) {
         int secs = (session.getRemainingTicks() + 19) / 20;
         text = "ĐANG CHẠY · " + secs / 60 + ":" + String.format("%02d", secs % 60);
      } else {
         text = "CHỜ PHIÊN";
      }

      float textScale = 0.8F;
      int tw = Math.round((float)FontHelper.width(this.field_22793, text) * textScale);
      int w = tw + 17;
      int h = 11;
      int x = px + 330 - 24 - w;
      int y = py + 5;
      int color = live ? -16718218 : -7035976;
      RenderUtils.fillRounded(context, x, y, w, h, Theme.withAlpha(color, live ? 0.12F : 0.08F));
      RenderUtils.drawRoundedBorder(context, x, y, w, h, Theme.withAlpha(color, live ? 0.55F : 0.3F));
      boolean blink = now / 500L % 2L == 0L;
      int dot = live ? (blink ? -16718218 : Theme.withAlpha(-16718218, 0.3F)) : -10193781;
      RenderUtils.fillPill(context, x + 5, y + 4, 4, 4, dot);
      FontHelper.drawScaled(context, this.field_22793, text, (float)(x + 12), (float)y + 2.5F, textScale, live ? -9834322 : -7035976, false);
   }

   private void drawInputBox(class_332 context, int x, int y, int w, int h, boolean focused, String prefix) {
      RenderUtils.fillRounded(context, x, y, w, h, -16446700);
      RenderUtils.drawRoundedBorder(context, x, y, w, h, focused ? Theme.accent() : -14800581);
      if (prefix != null) {
         FontHelper.draw(context, this.field_22793, prefix, x + 4, y + (h - 8) / 2, -10193781);
      }

   }

   private static int rarityColor(class_1799 stack) {
      Integer c = stack.method_7932().method_58413().method_532();
      return c == null ? -1 : -16777216 | c;
   }

   private static String rarityLabel(class_1814 rarity) {
      String var10000;
      switch (rarity) {
         case field_8907 -> var10000 = "KHÁ HIẾM";
         case field_8903 -> var10000 = "HIẾM";
         case field_8904 -> var10000 = "SỬ THI";
         default -> var10000 = "PHỔ THÔNG";
      }

      return var10000;
   }

   private void renderSessionTab(class_332 context, int cx, int py, long now) {
      boolean valid = this.hasValidPrize() && this.statusMessageColor == -16718218;
      int rc = valid ? rarityColor(this.selectedPrize) : -10193781;
      int cardY = py + 27;
      RenderUtils.fillRounded(context, cx, cardY, 232, 58, Theme.withAlpha(-1, 0.025F));
      int strips = 12;
      int tintW = 116;

      for(int i = 0; i < strips; ++i) {
         int x1 = cx + 1 + i * tintW / strips;
         int x2 = cx + 1 + (i + 1) * tintW / strips;
         context.method_25294(x1, cardY + 1, x2, cardY + 58 - 1, Theme.withAlpha(rc, 0.08F * (1.0F - (float)i / (float)strips)));
      }

      RenderUtils.drawRoundedBorder(context, cx, cardY, 232, 58, Theme.withAlpha(-1, 0.07F));
      int slotX = cx + 8;
      int slotY = cardY + 8;
      RenderUtils.drawShadow(context, slotX, slotY, 40, 40);
      context.method_25296(slotX + 1, slotY + 1, slotX + 39, slotY + 39, -15328473, -16118507);
      RenderUtils.drawRoundedBorder(context, slotX, slotY, 40, 40, Theme.withAlpha(rc, 0.6F));
      if (valid) {
         float bob = (float)Math.sin((double)now / (double)1600.0F * Math.PI * (double)2.0F) * 1.2F;
         Matrix3x2fStack m = context.method_51448();
         m.pushMatrix();
         m.translate((float)slotX + 20.0F, (float)slotY + 20.0F + RenderUtils.snapToPixel(bob));
         m.scale(2.0F, 2.0F);
         m.translate(-8.0F, -8.0F);
         context.method_51427(this.selectedPrize, 0, 0);
         context.method_51431(this.field_22793, this.selectedPrize, 0, 0);
         m.popMatrix();
      }

      int textX = cx + 56;
      String name = valid ? this.selectedPrize.method_7964().getString() : "Chưa chọn vật phẩm";
      String shown = FontHelper.trim(this.field_22793, name, 110);
      FontHelper.draw(context, this.field_22793, shown, textX, cardY + 6, valid ? rc : -10193781);
      if (valid) {
         String label = rarityLabel(this.selectedPrize.method_7932());
         float ls = 0.7F;
         int pillX = textX + FontHelper.width(this.field_22793, shown) + 5;
         int pillW = Math.round((float)FontHelper.width(this.field_22793, label) * ls) + 8;
         RenderUtils.fillRounded(context, pillX, cardY + 6, pillW, 9, Theme.withAlpha(rc, 0.1F));
         RenderUtils.drawRoundedBorder(context, pillX, cardY + 6, pillW, 9, Theme.withAlpha(rc, 0.5F));
         FontHelper.drawScaled(context, this.field_22793, label, (float)(pillX + 4), (float)(cardY + 8), ls, rc, false);
      }

      this.drawInputBox(context, cx + 56, cardY + 21, 128, 15, this.itemIdField.method_25370(), (String)null);
      this.drawInputBox(context, cx + 188, cardY + 21, 36, 15, this.countField.method_25370(), "x");
      String hintPrefix = "Tab để gợi ý · ";
      float hs = 0.85F;
      FontHelper.drawScaled(context, this.field_22793, hintPrefix, (float)textX, (float)(cardY + 42), hs, -10193781, false);
      String status;
      int statusColor;
      if (!this.alertMessage.isEmpty() && class_156.method_658() - this.alertMs < 3000L) {
         status = this.alertMessage;
         statusColor = this.alertColor;
      } else {
         status = this.statusMessage;
         statusColor = this.statusMessageColor;
      }

      FontHelper.drawScaled(context, this.field_22793, status, (float)textX + (float)FontHelper.width(this.field_22793, hintPrefix) * hs, (float)(cardY + 42), hs, statusColor, false);
      FontHelper.drawScaled(context, this.field_22793, "Thời gian", (float)(cx + 1), (float)(py + 101 - 10), hs, -10193781, false);
      this.drawInputBox(context, cx + 170, py + 101, 62, 14, this.timerField.method_25370(), "Khác:");
      FontHelper.drawScaled(context, this.field_22793, "Giá tối thiểu", (float)(cx + 1), (float)(py + 131 - 10), hs, -10193781, false);
      this.drawInputBox(context, cx + 170, py + 131, 62, 14, this.minBidField.method_25370(), "Khác:");
      FontHelper.drawScaled(context, this.field_22793, "Người chơi chuyển tiền cho bạn để đặt giá.", (float)(cx + 4), (float)(py + 178), hs, -10193781, false);
   }

   private void renderHistoryTab(class_332 context, int cx, int py, int mouseX, int mouseY) {
      String[] labels = new String[]{"Tổng phiên", "Tổng tiền thu", "Giá cao nhất"};
      String[] values = new String[]{String.valueOf(AuctionHistory.count()), "$" + MoneyParser.formatMoney(AuctionHistory.totalAmount()), "$" + MoneyParser.formatMoney(AuctionHistory.maxAmount())};
      int[] colors = new int[]{-1906448, -16718218, -10929};

      for(int i = 0; i < 3; ++i) {
         int x = cx + i * 79;
         int y = py + 27;
         RenderUtils.fillRounded(context, x, y, 74, 30, Theme.withAlpha(-1, 0.025F));
         RenderUtils.drawRoundedBorder(context, x, y, 74, 30, Theme.withAlpha(-1, 0.07F));
         FontHelper.drawScaled(context, this.field_22793, labels[i], (float)(x + 6), (float)(y + 4), 0.8F, -10193781, false);
         FontHelper.draw(context, this.field_22793, FontHelper.trim(this.field_22793, values[i], 64), x + 6, y + 16, colors[i]);
      }

      List<AuctionHistory.Entry> list = AuctionHistory.entries();
      int top = py + 63;
      if (list.isEmpty()) {
         FontHelper.drawCentered(context, this.field_22793, "Chưa có phiên nào được lưu.", cx + 116, top + 50, -10193781);
         FontHelper.drawCentered(context, this.field_22793, "Phiên có người thắng sẽ hiện ở đây.", cx + 116, top + 62, -10193781);
      } else {
         int maxScroll = Math.max(0, list.size() - 6);
         this.historyScroll = Math.max(0, Math.min(maxScroll, this.historyScroll));
         int listW = list.size() > 6 ? 228 : 232;

         for(int r = 0; r < 6; ++r) {
            int idx = this.historyScroll + r;
            if (idx >= list.size()) {
               break;
            }

            AuctionHistory.Entry e = (AuctionHistory.Entry)list.get(idx);
            int y = top + r * 22;
            boolean hovered = mouseX >= cx && mouseX < cx + listW && mouseY >= y && mouseY < y + 22 - 1;
            if (hovered) {
               RenderUtils.fillRounded(context, cx, y, listW, 21, Theme.withAlpha(-1, 0.045F));
            } else if (r % 2 == 0) {
               RenderUtils.fillRounded(context, cx, y, listW, 21, Theme.withAlpha(-1, 0.02F));
            }

            RenderUtils.fillRounded(context, cx + 2, y + 1, 18, 18, -16118507);
            RenderUtils.drawRoundedBorder(context, cx + 2, y + 1, 18, 18, -14800581);
            class_1799 stack = e.toStack();
            context.method_51427(stack, cx + 3, y + 2);
            String itemName = FontHelper.trim(this.field_22793, stack.method_7964().getString(), 110);
            FontHelper.draw(context, this.field_22793, itemName, cx + 25, y + 1, -920071);
            if (e.count > 1) {
               FontHelper.draw(context, this.field_22793, " x" + e.count, cx + 25 + FontHelper.width(this.field_22793, itemName), y + 1, -7035976);
            }

            int wx = cx + 25;
            class_8685 skin = PlayerSkins.find(e.winner);
            if (skin != null) {
               class_7532.method_52722(context, skin, wx, y + 12, 7);
               wx += 10;
            }

            FontHelper.drawScaled(context, this.field_22793, e.winner, (float)wx, (float)y + 11.5F, 0.85F, -7035976, false);
            String price = "$" + MoneyParser.formatMoney(e.amount);
            int right = cx + listW - 5;
            FontHelper.draw(context, this.field_22793, price, right - FontHelper.width(this.field_22793, price), y + 1, -16718218);
            String time = formatTime(e.time);
            float ts = 0.8F;
            float timeW = (float)FontHelper.width(this.field_22793, time) * ts;
            FontHelper.drawScaled(context, this.field_22793, time, (float)right - timeW, (float)y + 12.0F, ts, -10193781, false);
         }

         if (list.size() > 6) {
            int trackX = cx + 232 - 2;
            int trackH = 131;
            context.method_25294(trackX, top, trackX + 2, top + trackH, Theme.withAlpha(-1, 0.06F));
            int thumbH = Math.max(10, trackH * 6 / list.size());
            int thumbY = top + (trackH - thumbH) * this.historyScroll / Math.max(1, maxScroll);
            context.method_25294(trackX, thumbY, trackX + 2, thumbY + thumbH, Theme.withAlpha(Theme.accent(), 0.7F));
         }

         int var10000 = list.size();
         String footer = var10000 + " phiên đã lưu" + (list.size() > 6 ? " · cuộn để xem thêm" : "");
         float fs = 0.8F;
         float fw = (float)FontHelper.width(this.field_22793, footer) * fs;
         FontHelper.drawScaled(context, this.field_22793, footer, (float)(cx + 232 - 2) - fw, (float)(py + 226 - 21), fs, -10193781, false);
      }
   }

   private static String formatTime(long epochMs) {
      LocalDateTime t = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMs), ZoneId.systemDefault());
      return t.toLocalDate().equals(LocalDate.now()) ? t.format(DateTimeFormatter.ofPattern("HH:mm")) : t.format(DateTimeFormatter.ofPattern("dd/MM HH:mm"));
   }

   private void renderSuggestions(class_332 context, int mouseX, int mouseY, int sx, int sy) {
      if (this.itemIdField != null && this.itemIdField.method_25370() && !this.suggestedIds.isEmpty()) {
         context.method_71048();
         int sw = 128;
         int maxVisible = Math.min(5, this.suggestedIds.size());
         int totalH = maxVisible * 18;
         int accent = Theme.accent();
         RenderUtils.drawShadow(context, sx, sy, sw, totalH);
         context.method_25294(sx, sy, sx + sw, sy + totalH, -133492192);
         RenderUtils.drawRoundedBorder(context, sx - 1, sy - 1, sw + 2, totalH + 2, Theme.withAlpha(accent, 0.8F));

         for(int i = 0; i < maxVisible; ++i) {
            int actualIndex = i + this.suggestionScrollOffset;
            if (actualIndex >= this.suggestedIds.size()) {
               break;
            }

            class_2960 id = (class_2960)this.suggestedIds.get(actualIndex);
            class_1792 item = (class_1792)class_7923.field_41178.method_63535(id);
            int rowY = sy + i * 18;
            boolean hovered = mouseX >= sx && mouseX <= sx + sw && mouseY >= rowY && mouseY < rowY + 18;
            if (hovered) {
               context.method_25294(sx, rowY, sx + sw, rowY + 18, Theme.withAlpha(accent, 0.25F));
            }

            context.method_51427(new class_1799(item), sx + 2, rowY + 1);
            FontHelper.draw(context, this.field_22793, FontHelper.trim(this.field_22793, id.method_12832(), sw - 24), sx + 20, rowY + 5, -1906448);
         }

      }
   }

   public void method_25419() {
      ConfigManager.save();
      super.method_25419();
   }

   static {
      LOGO = new class_1799(class_1802.field_49814);
      TAB_ICONS = new class_1799[]{new class_1799(class_1802.field_8557), new class_1799(class_1802.field_8639), new class_1799(class_1802.field_8643), class_1799.field_8037, new class_1799(class_1802.field_8529)};
      THEME_DYES = new class_1792[]{class_1802.field_8632, class_1802.field_8296, class_1802.field_8330, class_1802.field_8131, class_1802.field_8492};
      lastTab = 0;
   }
}
