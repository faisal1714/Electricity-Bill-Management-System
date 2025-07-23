public class Customer {
    private String customerId;
    private String name;
    private String address;
    private String email;

    public Customer(String customerId, String name, String address, String email) {
        this.customerId = customerId;
        this.name = name;
        this.address = address;
        this.email = email;
    }

    public String getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getEmail() { return email; }
}
