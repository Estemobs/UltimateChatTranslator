package duke.e.chat_language_translate.client;

import duke.e.chat_language_translate.client.TranslationService.RateLimitedException;
import duke.e.chat_language_translate.client.TranslationService.TranslationResult;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.LongSupplier;

/**
 * Remembers the translations of short texts and requests the missing ones together.
 *
 * <p>Failures are not remembered: the texts are requested again once a delay has passed. The
 * delay is shared by all texts and doubles after each failure.
 */
final class TextTranslations {
   static final long FIRST_DELAY_MS = 5_000;
   static final long RATE_LIMIT_DELAY_MS = 60_000;
   static final long MAX_DELAY_MS = 600_000;

   private final Map<String, String> resolved = new ConcurrentHashMap<>();
   private final Set<String> pending = ConcurrentHashMap.newKeySet();
   private final BiFunction<List<String>, String, CompletableFuture<List<TranslationResult>>> translator;
   private final LongSupplier clock;

   private long delay = 0;
   private long nextRequestAt = Long.MIN_VALUE;

   TextTranslations(BiFunction<List<String>, String, CompletableFuture<List<TranslationResult>>> translator, LongSupplier clock) {
      this.translator = translator;
      this.clock = clock;
   }

   void reset() {
      resolved.clear();
      pending.clear();
   }

   /** Returns the translation of each text, in order, with null for those not known yet. */
   List<String> get(List<String> texts, String targetLang) {
      List<String> translations = new ArrayList<>(texts.size());
      Set<String> missing = new LinkedHashSet<>();
      for (String text : texts) {
         String translation = text.isBlank() ? text : resolved.get(key(text, targetLang));
         translations.add(translation);
         if (translation == null) {
            missing.add(text);
         }
      }
      if (!missing.isEmpty() && mayRequest()) {
         request(missing, targetLang);
      }
      return translations;
   }

   private void request(Set<String> missing, String targetLang) {
      List<String> texts = missing.stream().filter(text -> pending.add(key(text, targetLang))).toList();
      if (texts.isEmpty()) {
         return;
      }
      translator.apply(texts, targetLang).whenComplete((results, error) -> {
         if (error == null) {
            succeeded();
            for (int i = 0; i < texts.size(); i++) {
               resolved.put(key(texts.get(i), targetLang), choose(texts.get(i), results.get(i), targetLang));
            }
         } else {
            failed(error);
         }
         texts.forEach(text -> pending.remove(key(text, targetLang)));
      });
   }

   private static String choose(String text, TranslationResult result, String targetLang) {
      String translated = result.translatedText();
      boolean sameLanguage = baseLanguage(result.detectedLang()).equals(baseLanguage(targetLang));
      return sameLanguage || translated.isBlank() || translated.equalsIgnoreCase(text) ? text : translated;
   }

   private static String baseLanguage(String code) {
      return code.split("-")[0].toLowerCase().trim();
   }

   private static String key(String text, String targetLang) {
      return targetLang + "\0" + text;
   }

   private synchronized boolean mayRequest() {
      return clock.getAsLong() >= nextRequestAt;
   }

   private synchronized void succeeded() {
      // A request sent before a failure can end after it: the delay already set still applies
      if (mayRequest()) {
         delay = 0;
      }
   }

   private synchronized void failed(Throwable error) {
      Throwable cause = error instanceof CompletionException && error.getCause() != null ? error.getCause() : error;
      long shortest = cause instanceof RateLimitedException ? RATE_LIMIT_DELAY_MS : FIRST_DELAY_MS;
      // Requests sent together also fail together: that counts as one failure
      if (mayRequest()) {
         delay = Math.min(delay * 2, MAX_DELAY_MS);
      }
      delay = Math.max(delay, shortest);
      nextRequestAt = clock.getAsLong() + delay;
   }
}
