package duke.e.chat_language_translate.client;

import net.minecraft.block.entity.SignText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

// Per-instance caching keeps returning the same object so Minecraft's own text-layout cache inside it isn't defeated every frame.
public final class WorldTextTranslationCache {
   private static final TextTranslations TRANSLATIONS =
         new TextTranslations(TranslationService::translateAll, () -> System.nanoTime() / 1_000_000);

   private static final Map<SignText, SignText> SIGN_CACHE = new WeakHashMap<>();
   private static final Map<Text, Text> TITLE_CACHE = new WeakHashMap<>();
   private static final Map<List<Text>, List<Text>> TOOLTIP_CACHE = new WeakHashMap<>();

   private WorldTextTranslationCache() {
   }

   public static void reset() {
      TRANSLATIONS.reset();
      SIGN_CACHE.clear();
      TITLE_CACHE.clear();
      TOOLTIP_CACHE.clear();
   }

   public static SignText translateSignText(SignText signText, String targetLang) {
      SignText cached = SIGN_CACHE.get(signText);
      if (cached != null) {
         return cached;
      }

      Text[] original = signText.getMessages(false);
      Text[] resolved = original;
      boolean allResolved = true;

      List<String> lines = Arrays.stream(original).map(Text::getString).toList();
      List<String> translations = TRANSLATIONS.get(lines, targetLang);
      for (int i = 0; i < original.length; i++) {
         String raw = lines.get(i);
         String translated = translations.get(i);
         if (translated == null) {
            allResolved = false;
            continue;
         }

         if (!translated.equals(raw)) {
            if (resolved == original) {
               resolved = original.clone();
            }
            resolved[i] = Text.literal(translated).setStyle(original[i].getStyle());
         }
      }

      SignText updated = signText;
      if (resolved != original) {
         for (int i = 0; i < resolved.length; i++) {
            if (resolved[i] != original[i]) {
               updated = updated.withMessage(i, resolved[i]);
            }
         }
      }

      if (allResolved) {
         SIGN_CACHE.put(signText, updated);
      }
      return updated;
   }

   public static Text translateTitle(Text title, String targetLang) {
      Text cached = TITLE_CACHE.get(title);
      if (cached != null) {
         return cached;
      }

      String raw = title.getString();
      if (raw.isBlank()) {
         return title;
      }

      String translated = TRANSLATIONS.get(List.of(raw), targetLang).get(0);
      if (translated == null) {
         return title;
      }

      Text result = translated.equals(raw) ? title : Text.literal(translated).setStyle(title.getStyle());
      TITLE_CACHE.put(title, result);
      return result;
   }

   public static List<Text> translateTooltip(List<Text> tooltip, String targetLang) {
      List<Text> cached = TOOLTIP_CACHE.get(tooltip);
      if (cached != null) {
         return cached;
      }

      boolean changed = false;
      boolean allResolved = true;
      List<Text> result = new ArrayList<>(tooltip.size());

      List<String> lines = tooltip.stream().map(Text::getString).toList();
      List<String> translations = TRANSLATIONS.get(lines, targetLang);
      for (int i = 0; i < lines.size(); i++) {
         Text line = tooltip.get(i);
         String raw = lines.get(i);
         String translated = translations.get(i);
         if (translated == null) {
            allResolved = false;
            result.add(line);
            continue;
         }

         if (translated.equals(raw)) {
            result.add(line);
         } else {
            changed = true;
            result.add(Text.literal(translated).setStyle(line.getStyle()));
         }
      }

      List<Text> finalResult = changed ? result : tooltip;
      if (allResolved) {
         TOOLTIP_CACHE.put(tooltip, finalResult);
      }
      return finalResult;
   }
}
