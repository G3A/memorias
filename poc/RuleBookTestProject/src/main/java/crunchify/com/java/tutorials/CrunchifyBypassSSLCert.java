package crunchify.com.java.tutorials;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.security.cert.X509Certificate;
/**
 * @author Crunchify.com
 * Version: 2.1
 * How to bypass SSL certificate checking in Java?
 *
 */
public class CrunchifyBypassSSLCert {
    public static void main(String[] args) {
        //crunchifyDisableCertificateValidation();
        //crunchifyTestConnection("https://crunchify.com");
        crunchifyTestConnection("https://www.moviliza.com.co");
    }
    public static void crunchifyDisableCertificateValidation() {
        try {
            // SSLContext: Instances of this class represent a secure socket protocol implementation
            // which acts as a factory for secure socket factories or SSLEngines.
            // This class is initialized with an optional set of key and trust managers and source of secure random bytes.
            SSLContext crunchifySSLC = SSLContext.getInstance("TLS");
            TrustManager[] trustManagerArray = { new NullX509TrustManager() };
            crunchifySSLC.init(null, trustManagerArray, null);
            HttpsURLConnection.setDefaultSSLSocketFactory(crunchifySSLC.getSocketFactory());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private static class NullX509TrustManager implements X509TrustManager {
        public void checkClientTrusted(X509Certificate[] chain, String authType) {
            // do nothing
        }
        public void checkServerTrusted(X509Certificate[] chain, String authType) {
            // do nothing
        }
        public X509Certificate[] getAcceptedIssuers() {
            return new X509Certificate[0];
        }
    }
    public static void crunchifyTestConnection(String crunchifyURL) {
        try {
            URL crunchifySiteURL = new URL(crunchifyURL);
            // HttpsURLConnection extends HttpURLConnection with support for https-specific features.
            HttpsURLConnection connection = (HttpsURLConnection) crunchifySiteURL.openConnection();
            connection.connect();
            // Abstract class for X.509 certificates.
            // This provides a standard way to access all the attributes of an X.509 certificate.
            X509Certificate[] certs = (X509Certificate[]) connection.getServerCertificates();
            for (X509Certificate cert : certs) {
                System.out.println("Here is a Certificate: " + cert.toString());
            }
            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String inputLine;
            System.out.println("Crunchify Response Starts: ");
            while ((inputLine = in.readLine()) != null) {
                System.out.println(inputLine);
            }
            in.close();
            System.out.println("Crunchify Response Code: " + connection.getResponseCode());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}