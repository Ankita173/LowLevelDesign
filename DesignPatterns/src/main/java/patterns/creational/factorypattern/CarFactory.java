package main.java.patterns.creational.factorypattern;

public class CarFactory extends VehicleFactory{
    public Vehicle createVehicle() {
        return new Car();
    }
}
