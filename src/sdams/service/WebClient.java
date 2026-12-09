package sdams.service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import sdams.exception.PaymentGatewayException;
import sdams.util.Constants;

/**
 * Sends web requests with Java's built-in HttpClient.
 *
 * @author Player C
 */
public class WebClient {

    /** The web's code for "everything went well". */
    public static final int HTTP_OK = 200;
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();

    /** Starts a request with our time limit, so the app can't wait forever. */
    public HttpRequest.Builder request(String url) {
        return HttpRequest.newBuilder(URI.create(url)).timeout(TIMEOUT);
    }

    /** Sends the request and waits for the answer. */
    public HttpResponse<byte[]> send(HttpRequest request) throws PaymentGatewayException {
        try {
            return httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
        } catch (IOException e) {
            throw new PaymentGatewayException(Constants.MSG_NO_INTERNET);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // Java's rule: pass the interrupt on
            throw new PaymentGatewayException(Constants.MSG_NO_INTERNET);
        }
    }

    /** Makes text safe to send, e.g. a space becomes +. */
    public static String encode(String text) {
        return URLEncoder.encode(text, StandardCharsets.UTF_8);
    }
}
