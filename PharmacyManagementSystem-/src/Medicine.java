public class Medicine {
    private String id;
    private String name;
    private String category;
    private double price;
    private int quantity;
    private String expiryDate;

    public Medicine(String id, String name, String category, double price, int quantity, String expiryDate) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getExpiryDate() { return expiryDate; }

    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setPrice(double price) { this.price = price; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

    public String toFileString() {
        return id + "|" + name + "|" + category + "|" + price + "|" + quantity + "|" + expiryDate;
    }

    public static Medicine fromFileString(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 6) return null;
        return new Medicine(
            parts[0].trim(),
            parts[1].trim(),
            parts[2].trim(),
            Double.parseDouble(parts[3].trim()),
            Integer.parseInt(parts[4].trim()),
            parts[5].trim()
        );
    }
}
