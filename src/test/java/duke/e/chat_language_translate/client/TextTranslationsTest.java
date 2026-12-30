package duke.e.chat_language_translate.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import duke.e.chat_language_translate.client.TranslationService.RateLimitedException;
import duke.e.chat_language_translate.client.TranslationService.TranslationResult;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;

class TextTranslationsTest {
   private final List<List<String>> requests = new ArrayList<>();
   private final List<CompletableFuture<List<TranslationResult>>> answers = new ArrayList<>();
   private long now = 0;
   private final TextTranslations translations = new TextTranslations((texts, lang) -> {
      requests.add(texts);
      answers.add(new CompletableFuture<>());
      return answers.get(answers.size() - 1);
   }, () -> now);

   private List<String> get(String... texts) {
      return translations.get(List.of(texts), "fr");
   }

   private void answer(int request, TranslationResult... results) {
      answers.get(request).complete(List.of(results));
   }

   @Test
   void requestsTheMissingLinesTogetherAndOnlyOnce() {
      assertEquals(Arrays.asList(null, "", null), get("Sword", "", "Wood"));
      get("Sword", "Wood", "Sword");
      assertEquals(List.of(List.of("Sword", "Wood")), requests);

      answer(0, new TranslationResult("en", "Épée"), new TranslationResult("en", "Bois"));
      assertEquals(List.of("Bois", "Épée"), get("Wood", "Sword"));
      assertEquals(1, requests.size());

      get("Sword", "Iron");
      assertEquals(List.of("Iron"), requests.get(1));
   }

   @Test
   void keepsTheOriginalWhenThereIsNothingToTranslate() {
      get("Épée rare", "+++", "TNT");
      answer(0, new TranslationResult("fr", "Épée peu commune"), new TranslationResult("en", ""), new TranslationResult("en", "tnt"));
      assertEquals(List.of("Épée rare", "+++", "TNT"), get("Épée rare", "+++", "TNT"));
   }

   @Test
   void retriesAfterADelayThatDoubles() {
      for (long delay : new long[] {5_000, 10_000, 20_000}) {
         int sent = requests.size();
         get("Sword");
         assertEquals(sent + 1, requests.size());
         answers.get(sent).completeExceptionally(new IOException("no network"));
         now += delay - 1;
         get("Sword", "Wood");
         assertEquals(sent + 1, requests.size());
         now += 1;
      }
      get("Sword");
      answer(3, new TranslationResult("en", "Épée"));
      assertEquals(List.of("Épée"), get("Sword"));

      get("Wood");
      answers.get(4).completeExceptionally(new IOException("no network"));
      now += 5_000;
      get("Wood");
      assertEquals(6, requests.size());
   }

   @Test
   void waitsLongerAfterARateLimitAndCountsSimultaneousFailuresOnce() {
      get("Sword");
      get("Wood");
      get("Iron");
      answers.get(0).completeExceptionally(new RateLimitedException());
      answers.get(1).completeExceptionally(new IOException("no network"));
      answer(2, new TranslationResult("en", "Fer"));
      now += 59_999;
      get("Sword");
      assertEquals(3, requests.size());
      now += 1;
      get("Sword");
      assertEquals(4, requests.size());
      answers.get(3).completeExceptionally(new RateLimitedException());
      now += 119_999;
      get("Sword");
      assertEquals(4, requests.size());
   }
}
