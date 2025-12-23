package Model;


public class Insurance {

    private int insuranceId;
    private String type ;
    private double costPerDay;

    public Insurance(){};

    public int getInsuranceId() {

        return insuranceId;
    }

    public void setInsuranceId(int insuranceId)
    {
        this.insuranceId = insuranceId;
    }
    public String gettype(){
        return type;
    }
    public void setType(String type){
        this.type=type;
    }


    public double getCostPerDay()
    {
        return costPerDay;
    }

    public void setCostPerDay(double costPerDay) {
        this.costPerDay = costPerDay;
    }



}
