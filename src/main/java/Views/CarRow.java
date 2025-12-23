package Views;

import javafx.beans.property.*;
import javafx.scene.control.Button;

public class CarRow {

    private IntegerProperty id;
    private StringProperty brand;
    private StringProperty model;
    private StringProperty color;
    private IntegerProperty year;
    private DoubleProperty price;
    private ObjectProperty<Button> updateButton;

    public CarRow(int id, String brand, String model, String color, int year, double price, Button updateButton) {
        this.id = new SimpleIntegerProperty(id);
        this.brand = new SimpleStringProperty(brand);
        this.model = new SimpleStringProperty(model);
        this.color = new SimpleStringProperty(color);
        this.year = new SimpleIntegerProperty(year);
        this.price = new SimpleDoubleProperty(price);
        this.updateButton = new SimpleObjectProperty<>(updateButton);
    }

    public IntegerProperty idProperty() {
        return id;
    }
    public StringProperty brandProperty() {
        return brand;
    }
    public StringProperty modelProperty() {
        return model;
    }
    public StringProperty colorProperty() {
        return color;
    }
    public IntegerProperty yearProperty() {
        return year;
    }
    public DoubleProperty priceProperty() {
        return price;
    }
    public ObjectProperty<Button> updateButtonProperty() {
        return updateButton;
    }
}
