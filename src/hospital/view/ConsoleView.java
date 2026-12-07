package hospital.view;

import hospital.controller.HospitalController;
import hospital.model.Doctor;
import hospital.model.Patient;

import java.util.List;
import java.util.Scanner;

/** Console user interface; it never accesses repositories directly. */
public class ConsoleView {
    private final HospitalController controller;
    private final Scanner input;

    public ConsoleView(HospitalController controller, Scanner input) {
        this.controller = controller;
        this.input = input;
    }

    public void start() {
        boolean running = true;
        while (running) {
            System.out.println("\n==== HOSPITAL MANAGEMENT SYSTEM ====");
            System.out.println("1. Patient Management\n2. Doctor Management\n0. Exit");
            int choice = readInt("Choose: ");
            try {
                switch (choice) {
                    case 1: patientMenu(); break;
                    case 2: doctorMenu(); break;
                    case 0: running = false; System.out.println("Thank you. Application closed."); break;
                    default: System.out.println("Please select 0, 1 or 2.");
                }
            } catch (RuntimeException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void patientMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n-- PATIENT MENU --");
            System.out.println("1. Add  2. View all  3. Search by ID  4. Update  5. Delete  0. Back");
            int choice = readInt("Choose: ");
            try {
                switch (choice) {
                    case 1: addPatient(); break;
                    case 2: showPatients(controller.getPatients()); break;
                    case 3: System.out.println(controller.getPatient(readInt("Patient ID: ")).summary()); break;
                    case 4: updatePatient(); break;
                    case 5: controller.deletePatient(readInt("Patient ID to delete: "));
                            System.out.println("Patient deleted."); break;
                    case 0: back = true; break;
                    default: System.out.println("Invalid menu choice.");
                }
            } catch (RuntimeException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void doctorMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n-- DOCTOR MENU --");
            System.out.println("1. Add  2. View all  3. Search by ID  4. Update  5. Delete  0. Back");
            int choice = readInt("Choose: ");
            try {
                switch (choice) {
                    case 1: addDoctor(); break;
                    case 2: showDoctors(controller.getDoctors()); break;
                    case 3: System.out.println(controller.getDoctor(readInt("Doctor ID: ")).summary()); break;
                    case 4: updateDoctor(); break;
                    case 5: controller.deleteDoctor(readInt("Doctor ID to delete: "));
                            System.out.println("Doctor deleted."); break;
                    case 0: back = true; break;
                    default: System.out.println("Invalid menu choice.");
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void addPatient() {
        int id = readInt("ID: ");
        String name = readText("Name: ");
        int age = readInt("Age: ");
        String phone = readText("10-digit phone: ");
        String ailment = readText("Ailment: ");
        String blood = readText("Blood group: ");
        controller.addPatient(new Patient(id, name, age, phone, ailment, blood));
        System.out.println("Patient added successfully.");
    }

    private void updatePatient() {
        int id = readInt("Existing patient ID: ");
        Patient old = controller.getPatient(id);
        System.out.println("Current: " + old.summary());
        String name = readText("New name: ");
        int age = readInt("New age: ");
        String phone = readText("New 10-digit phone: ");
        String ailment = readText("New ailment: ");
        String blood = readText("New blood group: ");
        controller.updatePatient(new Patient(id, name, age, phone, ailment, blood));
        System.out.println("Patient updated successfully.");
    }

    private void addDoctor() {
        int id = readInt("ID: ");
        String name = readText("Name: ");
        int age = readInt("Age: ");
        String phone = readText("10-digit phone: ");
        String specialization = readText("Specialization: ");
        String room = readText("Room: ");
        controller.addDoctor(new Doctor(id, name, age, phone, specialization, room));
        System.out.println("Doctor added successfully.");
    }

    private void updateDoctor() {
        int id = readInt("Existing doctor ID: ");
        Doctor old = controller.getDoctor(id);
        System.out.println("Current: " + old.summary());
        String name = readText("New name: ");
        int age = readInt("New age: ");
        String phone = readText("New 10-digit phone: ");
        String specialization = readText("New specialization: ");
        String room = readText("New room: ");
        controller.updateDoctor(new Doctor(id, name, age, phone, specialization, room));
        System.out.println("Doctor updated successfully.");
    }

    private void showPatients(List<Patient> list) {
        if (list.isEmpty()) { System.out.println("No patient records."); return; }
        list.forEach(p -> System.out.println(p.summary()));
    }

    private void showDoctors(List<Doctor> list) {
        if (list.isEmpty()) { System.out.println("No doctor records."); return; }
        list.forEach(d -> System.out.println(d.summary()));
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            try { return Integer.parseInt(value); }
            catch (NumberFormatException ex) { System.out.println("Enter a valid whole number."); }
        }
    }

    private String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be blank.");
        }
    }
}
