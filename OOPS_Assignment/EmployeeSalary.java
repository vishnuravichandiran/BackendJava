package com.oops.java;


class EmployeeSalary {

    int employeeId;
    String employeeName;

    EmployeeSalary(int id, String name) {
        this.employeeId = id;
        this.employeeName = name;
    }

    void displayDetails() {
        System.out.println("Employee ID: " + employeeId);
        System.out.println("Employee Name: " + employeeName);
    }

    void responsibility() {
        System.out.println("General Employee Responsibility");
    }
}

class Developers extends EmployeeSalary {

   Developers(int id, String name) {
		super(id, name);
		
	}

    void responsibility() {
        System.out.println("Responsibility: Develop and maintain software");
    }
}

class Managers extends EmployeeSalary {

    Managers(int id, String name) {
        super(id, name);
    }

    void responsibility() {
        System.out.println("Responsibility: Manage team and projects");
    }
}

class Main {

    public static void main(String[] args) {

        Developers d = new Developers(101, "Arun");

        d.displayDetails();
        d.responsibility();

        System.out.println();

        Managers m = new Managers(102, "Divya");

        m.displayDetails();
        m.responsibility();
    }
}

