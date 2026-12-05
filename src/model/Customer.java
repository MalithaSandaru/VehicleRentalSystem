package model;

public class Customer {
    private String custId;
    private String name;
    private String nic;
    private String phone;
    private String email;

    public Customer(String custId, String name, String nic, String phone, String email) {
        this.custId = custId;
        this.name = name;
        this.nic = nic;
        this.phone = phone;
        this.email = email;
    }

    public String getCustId() { return custId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNic() { return nic; }
    public void setNic(String nic) { this.nic = nic; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return custId + " - " + name;
    }
}