package Model;

import java.time.LocalDate;

public class Payment {

    private int paymentID;
    private int rentalID;
    private int userID;
    private int carID;
    private String carName;
    private LocalDate paymentDate;
    private double totalAmount;
    private double amountPaid;
    private double remainingAmount;

    public Payment(int rentalID, int userID, int carID, String carName,
                   double totalAmount, double amountPaid) {
        this.rentalID = rentalID;
        this.userID = userID;
        this.carID = carID;
        this.carName = carName;
        this.paymentDate = LocalDate.now();
        this.totalAmount = totalAmount;
        this.amountPaid = amountPaid;
        this.remainingAmount = totalAmount - amountPaid;
    }

    // Getters
    public int getPaymentID() {
        return paymentID;
    }
    public int getRentalID() {
        return rentalID;
    }
    public int getUserID() {

        return userID;
    }
    public int getCarID()
    {
        return carID;
    }
    public String getCarName()
    {
        return carName;
    }
    public LocalDate getPaymentDate()
    {
        return paymentDate;
    }
    public double getTotalAmount()
    {
        return totalAmount;
    }
    public double getAmountPaid()
    {
        return amountPaid;
    }
    public double getRemainingAmount()
    {
        return remainingAmount;
    }


    public void setPaymentID(int paymentID) {
        this.paymentID = paymentID;
    }
}
