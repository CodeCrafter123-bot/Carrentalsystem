package Model;

public class Feedback {

    private int feedbackId;
    private User user;
    private Car car;
    private int rating;
    private String comment;
    private String date;

    public Feedback(){};


    public int getFeedbackId() {

        return feedbackId;
    }

    public void setFeedbackId(int feedbackId) {

        this.feedbackId = feedbackId;
    }

    public User getUser() {

        return user;
    }

    public void setUser(User user)
    {
        this.user = user;
    }

    public Car getCar()
    {
        return car;
    }

    public void setCar(Car car)
    {
        this.car = car;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating)
    {
        this.rating = rating;
    }

    public String getComment()
    {
        return comment;
    }

    public void setComment(String comment)
    {
        this.comment = comment;
    }

    public String getDate()
    {
        return date;
    }

    public void setDate(String date) {

        this.date = date;
    }


    public void submitFeedback() {
        System.out.println("Feedback submitted by " + user.getFirstname() + " on " + car.getBrand());
    }
}
