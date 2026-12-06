package com.cunstructor.jajva;


class Employee {

    int employeeId;
    String employeeName;
    double salary;

    Employee(int id, String name, double sal) {
        employeeId = id;
        employeeName = name;
        salary = sal;
    }

    double calculateAnnualSalary() {
        return salary * 12;
    }

    void displayDetails() {
        System.out.println("Employee ID: " + employeeId);
        System.out.println("Employee Name: " + employeeName);
        System.out.println("Monthly Salary: " + salary);
        System.out.println("Annual Salary: " + calculateAnnualSalary());
    }

    public static void main(String[] args) {

        Employee obj1 = new Employee(101, "Arun", 25000);
        Employee obj2 = new Employee(102, "Divya", 35000);
        Employee obj3 = new Employee(103, "Kumar", 40000);

        obj1.displayDetails();
        obj2.displayDetails();
        obj3.displayDetails();
    }
}

