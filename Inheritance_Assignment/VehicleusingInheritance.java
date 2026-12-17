package com.inheritance.java;


class Vehicle {
    void start() {
        System.out.println("Vehicle Started");
    }

    void stop() {
        System.out.println("Vehicle Stopped");
    }
}

class Car extends Vehicle {
    void displayType() {
        System.out.println("Vehicle Type: Car");
    }
}

class Bike extends Vehicle {
    void displayType() {
        System.out.println("Vehicle Type: Bike");
    }
}

public class VehicleusingInheritance {
    public static void main(String[] args) {
        Car c = new Car();

        c.displayType();
        c.start();
        c.stop();

        System.out.println();

        Bike b = new Bike();

        b.displayType();
        b.start();
        b.stop();
    }
}


