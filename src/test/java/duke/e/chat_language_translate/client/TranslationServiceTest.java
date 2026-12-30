package duke.e.chat_language_translate.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class TranslationServiceTest {

   @Test
   void assembleLesSegmentsEtLaLangueDetectee() {
      String body = "[[[\"Bonjour \",\"Hello \",null,null,10],[\"le monde\",\"world\",null,null,10]],null,\"en\"]";
      TranslationService.TranslationResult result = TranslationService.parse(body);
      assertEquals("Bonjour le monde", result.translatedText());
      assertEquals("en", result.detectedLang());
   }

   @Test
   void ignoreLesSegmentsInattendus() {
      String body = "[[[\"Salut\",\"Hi\"],[null],[]],null]";
      TranslationService.TranslationResult result = TranslationService.parse(body);
      assertEquals("Salut", result.translatedText());
      assertEquals("unknown", result.detectedLang());
   }

   @Test
   void readsSeveralTranslationsInOrder() {
      var results = TranslationService.parseAll("[[\"Épée \",\"en\"],[\"Bois\",\"de\"]]", 2);
      assertEquals("Épée", results.get(0).translatedText());
      assertEquals("de", results.get(1).detectedLang());
   }

   @Test
   void refusesAnAnswerWithMissingTranslations() {
      assertThrows(IllegalStateException.class, () -> TranslationService.parseAll("[[\"Épée\",\"en\"]]", 2));
   }
}
