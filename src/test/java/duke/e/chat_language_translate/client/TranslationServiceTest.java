package duke.e.chat_language_translate.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
