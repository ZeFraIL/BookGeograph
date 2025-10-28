package zeev.fraiman.bookgeograph;

import java.util.List;

public class Book {
    private int id;
    private String title;
    private List<Author> authors;
    private String url; // Новое поле для URL
    private String localPath; // Новое поле для пути к локальному файлу

    @Deprecated
    private String text; // Устаревшее поле

    // Геттеры/сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public List<Author> getAuthors() { return authors; }
    public void setAuthors(List<Author> authors) { this.authors = authors; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getLocalPath() { return localPath; }
    public void setLocalPath(String localPath) { this.localPath = localPath; }

    @Deprecated
    public String getText() { return text; }
    @Deprecated
    public void setText(String text) { this.text = text; }

    public static class Author {
        private String name;
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }
}
