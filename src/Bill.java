public class Bill {
    private String billId;
    private String customerId;
    private String month;
    private int units;
    private double amount;
    private boolean paid;

    public Bill(String billId, String customerId, String month, int units, double amount, boolean paid) {
        this.billId = billId;
        this.customerId = customerId;
        this.month = month;
        this.units = units;
        this.amount = amount;
        this.paid = paid;
    }

    public String getBillId() { return billId; }
    public String getCustomerId() { return customerId; }
    public String getMonth() { return month; }
    public int getUnits() { return units; }
    public double getAmount() { return amount; }
    public boolean isPaid() { return paid; }
}
