package zeev.fraiman.bookgeograph;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class BookApiResponse {
    @SerializedName("results")
    private List<Book> results;

    public List<Book> getResults() {
        return results;
    }

    public void setResults(List<Book> results) {
        this.results = results;
    }
}