package duke.e.chat_language_translate.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Traduction via l'endpoint web public de Google Translate.
 *
 * <p>Les appels HTTP sont bloquants : ils tournent sur un pool dédié de threads
 * démons pour ne jamais saturer le {@code ForkJoinPool} commun utilisé par le
 * jeu. En cas d'échec, le futur se termine avec {@code null} et l'erreur est
 * journalisée (une fois par type d'erreur, pour ne pas inonder les logs).
 */
public final class TranslationService {
   private static final Logger LOGGER = LoggerFactory.getLogger("chat_language_translate");
   private static final String ENDPOINT = "https://translate.googleapis.com/translate_a/single";
   private static final String BATCH_ENDPOINT = "https://translate.googleapis.com/translate_a/t";
   private static final Duration TIMEOUT = Duration.ofSeconds(10);

   private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();

   private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(4, runnable -> {
      Thread thread = new Thread(runnable, "ChatTranslator-HTTP");
      thread.setDaemon(true);
      return thread;
   });

   private static volatile String lastLoggedError = "";

   private TranslationService() {
   }

   public static CompletableFuture<TranslationResult> translate(String text, String targetLang) {
      return CompletableFuture.supplyAsync(() -> translateBlocking(text, targetLang), EXECUTOR);
   }

   /**
    * Translates several texts in one request. The language of each one is detected separately.
    * The future fails if the request does, with a {@link RateLimitedException} for a rate limit.
    */
   public static CompletableFuture<List<TranslationResult>> translateAll(List<String> texts, String targetLang) {
      return CompletableFuture.supplyAsync(() -> translateAllBlocking(texts, targetLang), EXECUTOR);
   }

   private static List<TranslationResult> translateAllBlocking(List<String> texts, String targetLang) {
      String form = texts.stream().map(text -> "q=" + encode(text)).collect(Collectors.joining("&"));
      HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(BATCH_ENDPOINT + "?client=gtx&sl=auto&tl=" + encode(targetLang)))
            .timeout(TIMEOUT)
            .header("User-Agent", "Mozilla/5.0")
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(form))
            .build();
      try {
         HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
         if (response.statusCode() == 429) {
            throw new RateLimitedException();
         }
         if (response.statusCode() != 200) {
            throw new IOException("HTTP " + response.statusCode());
         }
         return parseAll(response.body(), texts.size());
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
         throw new CompletionException(e);
      } catch (IOException | RuntimeException e) {
         logOnce(e.toString(), null);
         throw new CompletionException(e);
      }
   }

   /** Parses the answer to a request for several texts (visible for the tests). */
   static List<TranslationResult> parseAll(String body, int expected) {
      List<TranslationResult> results = new ArrayList<>(expected);
      for (JsonElement item : JsonParser.parseString(body).getAsJsonArray()) {
         JsonArray pair = item.getAsJsonArray();
         results.add(new TranslationResult(pair.get(1).getAsString(), pair.get(0).getAsString().trim()));
      }
      if (results.size() != expected) {
         throw new IllegalStateException(results.size() + " translations received for " + expected + " texts");
      }
      return results;
   }

   private static TranslationResult translateBlocking(String text, String targetLang) {
      String url = ENDPOINT + "?client=gtx&sl=auto&tl=" + encode(targetLang) + "&dt=t&dt=ld&q=" + encode(text);
      HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .timeout(TIMEOUT)
            .header("User-Agent", "Mozilla/5.0")
            .GET()
            .build();
      try {
         HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
         if (response.statusCode() != 200) {
            logOnce("HTTP " + response.statusCode(), null);
            return null;
         }
         return parse(response.body());
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
         return null;
      } catch (IOException e) {
         logOnce("réseau: " + e.getClass().getSimpleName(), e);
         return null;
      } catch (RuntimeException e) {
         logOnce("réponse inattendue: " + e.getClass().getSimpleName(), e);
         return null;
      }
   }

   /** Analyse la réponse JSON de l'endpoint (visible pour les tests). */
   static TranslationResult parse(String body) {
      JsonArray root = JsonParser.parseString(body).getAsJsonArray();
      StringBuilder translated = new StringBuilder();
      JsonElement first = root.get(0);
      if (first != null && first.isJsonArray()) {
         for (JsonElement sentence : first.getAsJsonArray()) {
            if (sentence.isJsonArray() && !sentence.getAsJsonArray().isEmpty()) {
               JsonElement segment = sentence.getAsJsonArray().get(0);
               if (segment != null && segment.isJsonPrimitive()) {
                  translated.append(segment.getAsString());
               }
            }
         }
      }
      String detectedLang = "unknown";
      if (root.size() > 2 && root.get(2).isJsonPrimitive()) {
         detectedLang = root.get(2).getAsString();
      }
      return new TranslationResult(detectedLang, translated.toString().trim());
   }

   private static String encode(String value) {
      return URLEncoder.encode(value, StandardCharsets.UTF_8);
   }

   private static void logOnce(String key, Throwable error) {
      if (!key.equals(lastLoggedError)) {
         lastLoggedError = key;
         LOGGER.warn("[Ultimate Chat Translator] Traduction impossible ({})", key, error);
      }
   }

   /** The service asks to slow down (HTTP 429). */
   static final class RateLimitedException extends IOException {
      RateLimitedException() {
         super("HTTP 429");
      }
   }

   public record TranslationResult(String detectedLang, String translatedText) {
   }
}
