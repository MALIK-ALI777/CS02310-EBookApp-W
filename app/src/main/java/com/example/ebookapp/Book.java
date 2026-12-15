package com.example.ebookapp;

// Simple model class for one book.
public class Book {

    private int id;
    private String title;
    private String author;
    private String category;
    private int pages;
    private double rating;
    private String description;
    private String content;
    private String coverColor; // orange, blue, green, red or purple
    private String coverUrl;   // online cover image, loaded with Glide (Lab 4)
    private boolean favorite;

    public Book(int id, String title, String author, String category, int pages,
                double rating, String description, String content, String coverColor) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.pages = pages;
        this.rating = rating;
        this.description = description;
        this.content = content;
        this.coverColor = coverColor;
        this.favorite = false;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getPages() { return pages; }
    public void setPages(int pages) { this.pages = pages; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }

    public String getCoverColor() { return coverColor; }
    public void setCoverColor(String coverColor) { this.coverColor = coverColor; }

    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }

    // Turns the saved color name into a real color resource for the cover box.
    public int getCoverColorRes() {
        if (coverColor == null) return R.color.cover_blue;
        switch (coverColor) {
            case "orange": return R.color.cover_orange;
            case "green":  return R.color.cover_green;
            case "red":    return R.color.cover_red;
            case "purple": return R.color.cover_purple;
            default:       return R.color.cover_blue;
        }
    }
}
