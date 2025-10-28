package zeev.fraiman.bookgeograph;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

public class Formats {

    @SerializedName("text/plain")
    private String textPlain;

    @SerializedName("text/plain; charset=utf-8")
    private String textPlainUtf8;

    @SerializedName("text/plain; charset=us-ascii")
    private String textPlainAscii;

    @SerializedName("text/plain; charset=iso-8859-1")
    private String textPlainIso1;

    // Other possible formats that may come from the API
    @SerializedName("application/x-mobipocket-ebook")
    private String mobi;

    @SerializedName("application/epub+zip")
    private String epub;

    @SerializedName("application/rdf+xml")
    private String rdf;

    /**
     * Collects all potential URLs for plain text into one list.
     * This provides more flexibility for choosing the best URL.
     * @return A list of potential URLs.
     */
    public List<String> getPotentialPlainTextUrls() {
        List<String> urls = new ArrayList<>();
        // Add to the list only if they are not null and do not lead to ZIP archives
        if (textPlainUtf8 != null && !textPlainUtf8.endsWith(".zip")) {
            urls.add(textPlainUtf8);
        }
        if (textPlain != null && !textPlain.endsWith(".zip")) {
            urls.add(textPlain);
        }
        if (textPlainAscii != null && !textPlainAscii.endsWith(".zip")) {
            urls.add(textPlainAscii);
        }
        if (textPlainIso1 != null && !textPlainIso1.endsWith(".zip")) {
            urls.add(textPlainIso1);
        }
        return urls;
    }

    /**
     * Deprecated method, left for backward compatibility if used somewhere.
     * It is recommended to use getPotentialPlainTextUrls() and select the best URL.
     * @return URL as a string or null.
     */
    @Deprecated
    public String getTextPlainUrl() {
        List<String> urls = getPotentialPlainTextUrls();
        return urls.isEmpty() ? null : urls.get(0);
    }
}