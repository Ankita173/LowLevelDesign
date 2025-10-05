package main.java.patterns.creational.factorypattern;

public class BicycleFactory extends VehicleFactory {
    public Vehicle createVehicle() {
        return new Bicycle();
    }
}
