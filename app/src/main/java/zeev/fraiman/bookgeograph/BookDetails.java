package zeev.fraiman.bookgeograph;

import com.google.gson.annotations.SerializedName;
import java.util.Map;

public class BookDetails {
    // <<<--- АРХИТЕКТУРНОЕ ИСПРАВЛЕНИЕ --- >>>
    // Заменяем сложный класс Formats на простую и надежную Map,
    // чтобы гарантированно получить все доступные ссылки от сервера.
    @SerializedName("formats")
    private Map<String, String> formats;

    public Map<String, String> getFormats() {
        return formats;
    }

    public void setFormats(Map<String, String> formats) {
        this.formats = formats;
    }
}
