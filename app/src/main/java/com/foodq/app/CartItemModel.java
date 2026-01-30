package com.foodq.app;

public class CartItemModel {

    private String docId;
    private String itemId;
    private String name;
    private double price;
    private long qty;
    private String category;
    private String cafe;

    public CartItemModel() {}

    // GETTERS
    public String getDocId() { return docId; }
    public String getItemId() { return itemId; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public long getQty() { return qty; }
    public String getCategory() { return category; }
    public String getCafe() { return cafe; }

    // ✅ drawable image mapping
    public int getImageResId() {
        if (itemId == null) return R.drawable.ic_launcher_background;

        switch (itemId) {
            case "F1": return R.drawable.nasi_lemak;
            case "F2": return R.drawable.ayam_gepuk;
            case "F5": return R.drawable.nasi_ayam;
            case "B1": return R.drawable.teh_tarik;
            case "B2": return R.drawable.milo_ais;
        }
        return R.drawable.ic_launcher_background;
    }

    // SETTERS
    public void setDocId(String docId) { this.docId = docId; }
    public void setItemId(String itemId) { this.itemId = itemId; }
    public void setName(String name) { this.name = name; }
    public void setPrice(double price) { this.price = price; }
    public void setQty(long qty) { this.qty = qty; }
    public void setCategory(String category) { this.category = category; }
    public void setCafe(String cafe) { this.cafe = cafe; }
}
