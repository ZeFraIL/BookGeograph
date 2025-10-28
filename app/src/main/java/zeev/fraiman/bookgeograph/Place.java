package zeev.fraiman.bookgeograph;

public class Place {
    private int bookId;
    private String name;
    private double lat, lng;
    private int mentions;

    // Empty constructor (may be useful for some frameworks)
    public Place() {}

    // <<<--- HERE'S THE FIX: Added the required constructor --- >>>
    public Place(int bookId, String name, double lat, double lng, int mentions) {
        this.bookId = bookId;
        this.name = name;
        this.lat = lat;
        this.lng = lng;
        this.mentions = mentions;
    }

    // Getters/setters
    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getLat() { return lat; }
    public void setLat(double lat) { this.lat = lat; }
    public double getLng() { return lng; }
    public void setLng(double lng) { this.lng = lng; }
    public int getMentions() { return mentions; }
    public void setMentions(int mentions) { this.mentions = mentions; }
}