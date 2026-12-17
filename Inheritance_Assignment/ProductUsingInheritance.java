package com.inheritance.java;


class Product {
    int productId;
    double price;

    Product(int id, double price) {
        this.productId = id;
        this.price = price;
    }
}

class Electronics extends Product {

    Electronics(int id, double price) {
        super(id, price);
    }

    void display() {
        System.out.println("Electronics");
        System.out.println("Product ID: " + productId);
        System.out.println("Price: " + price);
    }
}

class Clothing extends Product {

    Clothing(int id, double price) {
        super(id, price);
    }

    void display() {
        System.out.println("Clothing");
        System.out.println("Product ID: " + productId);
        System.out.println("Price: " + price);
    }
}

class Books extends Product {

    Books(int id, double price) {
        super(id, price);
    }

    void display() {
        System.out.println("Books");
        System.out.println("Product ID: " + productId);
        System.out.println("Price: " + price);
    }
}

public class ProductUsingInheritance {
    public static void main(String[] args) {

        Electronics e = new Electronics(101, 25000);
        Clothing c = new Clothing(102, 1500);
        Books b = new Books(103, 500);

        e.display();
        System.out.println();

        c.display();
        System.out.println();

        b.display();
    }
}

