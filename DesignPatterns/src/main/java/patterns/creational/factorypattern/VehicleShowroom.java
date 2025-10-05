package main.java.patterns.creational.factorypattern;

public class VehicleShowroom {
    public static void main(String[] args) {
        VehicleFactory v1 = new CarFactory();
        System.out.println(v1.createVehicle().tyreCount());

        VehicleFactory v2 = new BicycleFactory();
        System.out.println(v2.createVehicle().tyreCount());

        VehicleFactory v3 = new TruckFactory();
        System.out.println(v3.createVehicle().tyreCount());
    }
}
