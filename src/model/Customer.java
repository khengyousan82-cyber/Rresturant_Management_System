package model;

public class Customer {
    private long id;
    private long userId;
    private String phone;
    private String address;
    private int rewardPoints;

    public Customer(long id, long userId, String phone, String address, int rewardPoints) {
        this.id = id; this.userId = userId; this.phone = phone; this.address = address; this.rewardPoints = rewardPoints;
    }
    public long getId() { return id; }
    public long getUserId() { return userId; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public int getRewardPoints() { return rewardPoints; }
}
