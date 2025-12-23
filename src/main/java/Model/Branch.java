package Model;

public class Branch {

    private int branchId;
    private String name;
    private String address;
    private String city;

    public Branch(){};

    public int getBranchId() {
        return branchId;
    }

    public void setBranchId(int branchId)
    {
        this.branchId = branchId;
    }

    public String getName() {

        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getAddress()
    {
        return address;
    }

    public void setAddress(String address)
    {
        this.address = address;
    }

    public String getCity()
    {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }


    public void displayBranchInfo() {
        System.out.println("Branch ID: " + branchId + " | Name: " + name + " | City: " + city);
    }
}
