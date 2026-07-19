package model;

import java.math.BigDecimal;

public class Menu {
    private final long id;
    private final long categoryId;
    private final String name;
    private final String description;
    private final BigDecimal price;
    private final String imagePath;
    private final boolean available;

    public Menu(long id, long categoryId, String name, String description, BigDecimal price, String imagePath, boolean available) {
        this.id = id; this.categoryId = categoryId; this.name = name; this.description = description; this.price = price; this.imagePath = imagePath; this.available = available;
    }
    public long getId() { return id; }
    public long getCategoryId() { return categoryId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public String getImagePath() { return imagePath; }
    public boolean isAvailable() { return available; }
}
