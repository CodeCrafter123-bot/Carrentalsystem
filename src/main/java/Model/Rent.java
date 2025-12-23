package Model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class Rent {
    private int ID;
    private User user;
    private Car car;
    private LocalDateTime datetime;
    private int hours;
    private double total;
    private int status;
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-dd-MM HH:mm" );
    /*
     * status 0==> running
     *         1==> returned
     * */

    public Rent (){

        datetime=LocalDateTime.now();
    }
    public LocalDateTime getLocalDateTime(){

        return datetime;
    }
    public int getid()
    {
        return ID;
    }
    public long getdelayedhours(){
        long passedhours = ChronoUnit.HOURS.between(datetime, LocalDateTime.now());
        return passedhours-hours;
    }
    public void  setid(int ID) {
        this.ID=ID;

    }
    public String getstatustoString(){
        long passedhours = ChronoUnit.HOURS.between(datetime, LocalDateTime.now());

        String status = "";
        if(getStatus()!=1 && passedhours<getHours()){
            status="estimated";
        }else if(getStatus()!=1 && passedhours>getHours()){
            status = "delayed ";
        }else if (getStatus()==0){
            status =" returned ";
        }
        return status;
    }
    public User getUser()
    {
        return user;
    }

    public void setUser(User user)
    {
        this.user = user;
    }

    public Car getCar() {

        return car;
    }

    public void setCar(Car car)
    {
        this.car = car;
    }

    public String getDateTime(){

        return formatter.format(datetime);
    }


    public void setDatetime(String datetime) {
        try {

            if (datetime.contains(" ")) {
                this.datetime = LocalDateTime.parse(datetime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            } else {
                this.datetime = LocalDateTime.parse(datetime);
            }
        } catch (Exception e) {
            System.out.println(" Failed to parse datetime: " + datetime);
            this.datetime = null;
        }
    }

    public int getHours() {

        return hours;
    }

    public void setHours(int hours)
    {
        this.hours = hours;
    }

    public double getTotal() {

        return total;
    }

    public void setTotal(double total)
    {
        this.total = total;
    }

    public int getStatus() {

        return status;
    }

    public void setStatus(int status)
    {
        this.status = status;
    }



}
