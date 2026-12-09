package sdams.service;

import java.net.http.HttpResponse;
import sdams.exception.PaymentGatewayException;
import sdams.util.Constants;

/**
 * Gets a QR code picture from a free website, because Java can't draw QR codes itself.
 *
 * @author Player C
 */
public class QrCodeService {

    private static final String QR_URL = "https://api.qrserver.com/v1/create-qr-code/?ecc=L&size=%dx%d&data=%s";

    private final WebClient webClient = new WebClient(); // OOP: composition

    /** Returns a square PNG picture of the QR code for this text. */
    public byte[] createQrCode(String text, int size) throws PaymentGatewayException {
        String url = String.format(QR_URL, size, size, WebClient.encode(text));
        HttpResponse<byte[]> response = webClient.send(webClient.request(url).GET().build());
        if (response.statusCode() != WebClient.HTTP_OK) {
            throw new PaymentGatewayException(Constants.MSG_NO_QR);
        }
        return response.body();
    }
}
