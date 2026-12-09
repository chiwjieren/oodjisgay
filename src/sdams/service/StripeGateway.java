package sdams.service;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import sdams.exception.PaymentGatewayException;
import sdams.exception.SdamsException;
import sdams.model.Booking;
import sdams.model.OnlinePayment;
import sdams.model.enums.PaymentMethod;
import sdams.model.interfaces.PaymentGateway;
import sdams.util.Constants;
import sdams.util.FileHandler;

/**
 * Takes payments with Stripe's test mode. No real money moves.
 * The test key is read from stripe-key.txt, which is never pushed to GitHub.
 *
 * @author Player C
 */
public class StripeGateway implements PaymentGateway { // OOP: interface; EXTRA: online payment with QR code

    private static final String STRIPE_URL = "https://api.stripe.com";
    private static final String STRIPE_VERSION = "2026-09-30.endive"; // fixed, so a Stripe update can't break the app
    private static final String PAGES_PATH = "/v1/checkout/sessions";
    private static final String KEY_FILE = "stripe-key.txt";
    private static final String TEST_KEY_START = "sk_test_";
    private static final String AFTER_PAYMENT_URL = "https://example.com/?payment=done-go-back-to-SDAMS";
    private static final String OUTER = "  "; // indent of the main values in Stripe's answer
    private static final String INNER = "    "; // indent of the values inside "error"
    private static final int SEN_PER_RINGGIT = 100;

    private final WebClient webClient = new WebClient(); // OOP: composition
    private final FileHandler keyFolder;
    private final String baseUrl;

    // OOP: constructor overloading + this(...)
    /** Uses the real Stripe address and the key file in the project folder. */
    public StripeGateway() {
        this(new FileHandler("."), STRIPE_URL);
    }

    /** Uses another key folder and address, e.g. for tests. */
    public StripeGateway(FileHandler keyFolder, String baseUrl) {
        this.keyFolder = keyFolder;
        this.baseUrl = baseUrl;
    }

    @Override
    public boolean isReady() throws SdamsException {
        return !readKey().isEmpty();
    }

    @Override
    public OnlinePayment createPage(Booking booking, String description, double amount, PaymentMethod method)
            throws SdamsException {
        long sen = Math.round(amount * SEN_PER_RINGGIT); // Stripe counts in sen: RM 50.00 is 5000
        String form = "mode=payment"
                + "&allowed_payment_method_types[0]=" + toStripeType(method)
                + "&line_items[0][quantity]=1"
                + "&line_items[0][price_data][currency]=myr"
                + "&line_items[0][price_data][unit_amount]=" + sen
                + "&line_items[0][price_data][product_data][name]=" + WebClient.encode(description)
                + "&client_reference_id=" + WebClient.encode(booking.getId())
                + "&success_url=" + WebClient.encode(AFTER_PAYMENT_URL);
        String answer = post(PAGES_PATH, form);
        return new OnlinePayment(readValue(answer, OUTER, "id"), readValue(answer, OUTER, "url"),
                booking, amount, method);
    }

    @Override
    public boolean isPaid(String pageId) throws SdamsException {
        String answer = send(request(PAGES_PATH + "/" + pageId).GET().build());
        return "paid".equals(readValue(answer, OUTER, "payment_status"));
    }

    @Override
    public void closePage(String pageId) throws SdamsException {
        post(PAGES_PATH + "/" + pageId + "/expire", "");
    }

    // Stripe's own names for our payment methods
    private String toStripeType(PaymentMethod method) throws PaymentGatewayException {
        switch (method) {
            case CARD:
                return "card";
            case ONLINE_BANKING:
                return "fpx";
            case E_WALLET:
                return "grabpay";
            default:
                throw new PaymentGatewayException(Constants.MSG_NOT_ONLINE);
        }
    }

    private String post(String path, String form) throws SdamsException {
        return send(request(path).header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form)).build());
    }

    private HttpRequest.Builder request(String path) throws SdamsException {
        return webClient.request(baseUrl + path).header("Authorization", "Bearer " + readKey())
                .header("Stripe-Version", STRIPE_VERSION);
    }

    private String send(HttpRequest request) throws PaymentGatewayException {
        HttpResponse<byte[]> response = webClient.send(request);
        String answer = new String(response.body(), StandardCharsets.UTF_8);
        if (response.statusCode() != WebClient.HTTP_OK) {
            throw new PaymentGatewayException(Constants.MSG_GATEWAY_REFUSED + readValue(answer, INNER, "message"));
        }
        return answer;
    }

    // Finds a line like "id": "cs_test_123". The indent makes sure a value inside another object isn't used
    private String readValue(String json, String indent, String name) throws PaymentGatewayException {
        Matcher matcher = Pattern.compile("(?m)^" + indent + "\"" + name + "\": \"(.*?)\",?$").matcher(json);
        if (!matcher.find()) {
            throw new PaymentGatewayException(Constants.MSG_GATEWAY_ANSWER);
        }
        return matcher.group(1);
    }

    // Returns the test key, or "" if there is none. A live key is refused, so real money can never move
    private String readKey() throws SdamsException {
        List<String> lines = keyFolder.readAllLines(KEY_FILE);
        if (lines.isEmpty() || lines.get(0).isBlank()) {
            return "";
        }
        String key = lines.get(0).trim();
        if (!key.startsWith(TEST_KEY_START)) {
            throw new PaymentGatewayException(Constants.MSG_TEST_KEY_ONLY);
        }
        return key;
    }
}
