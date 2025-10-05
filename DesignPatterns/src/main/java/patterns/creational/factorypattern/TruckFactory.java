package main.java.patterns.creational.factorypattern;

public class TruckFactory extends VehicleFactory {
    public Vehicle createVehicle() {
        return new Truck();
    }
}
