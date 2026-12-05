package cmart.model;

public class Product {

    private String id;
    private String name;
    private String barcode;
    private String price;
    private String qty;
    private String supplierId;
    private String category;
    private String costPrice;
    private String expiryDate;
    private String packSize;
    private boolean taxable = true;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    public String getPrice() { return price; }
    public void setPrice(String price) { this.price = price; }
    public String getQty() { return qty; }
    public void setQty(String qty) { this.qty = qty; }
    public String getSupplierId() { return supplierId; }
    public void setSupplierId(String supplierId) { this.supplierId = supplierId; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getCostPrice() { return costPrice; }
    public void setCostPrice(String costPrice) { this.costPrice = costPrice; }
    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }
    public String getPackSize() { return packSize; }
    public void setPackSize(String packSize) { this.packSize = packSize; }
    public boolean isTaxable() { return taxable; }
    public void setTaxable(boolean taxable) { this.taxable = taxable; }
}
