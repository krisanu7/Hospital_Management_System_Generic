// package hospital.repository;

// import hospital.model.Patient;

// public class PatientRepository extends JsonRepository<Patient, Integer> {

//     public PatientRepository() {

//         super(
//                 "data/patients.json",
//                 Patient.class, // Specify the entity class for Patient
//                 Patient::getId // Specify the method reference to extract the ID from a Patient object
//         );

//     }

// }
package hospital.repository;

import hospital.database.DatabaseConnection;
import hospital.interfaces.IRepository;
import hospital.model.Patient;

import hospital.exceptions.DuplicateRecordException;
import hospital.exceptions.RecordNotFoundException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PatientRepository implements IRepository<Patient, Integer> {

    // CREATE: Add patient
    @Override
    public void save(Patient patient) {

        String sql = """
                INSERT INTO patients
                (id, name, age, phone, ailment, blood_group)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, patient.getId());
            ps.setString(2, patient.getName());
            ps.setInt(3, patient.getAge());
            ps.setString(4, patient.getPhone());
            ps.setString(5, patient.getAilment());
            ps.setString(6, patient.getBloodGroup());

            ps.executeUpdate();

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {
                throw new DuplicateRecordException(
                        "Patient ID already exists."
                );
            }

            throw new RuntimeException(
                    "Unable to save patient.", e
            );
        }
    }


    // READ: Get all patients
    @Override
    public List<Patient> findAll() {

        List<Patient> patients = new ArrayList<>();

        String sql = "SELECT * FROM patients";
// prepare statement is a method that is used to execute SQL queries in a database. It is part of the JDBC (Java Database Connectivity) API and is used to create a precompiled SQL statement that can be executed multiple times with different parameters. The PreparedStatement interface provides methods for setting parameters, executing the query, and retrieving results. It helps prevent SQL injection attacks by automatically escaping special characters in user input.
        try (Connection con = DatabaseConnection.getConnection(); 
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Patient patient = new Patient(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("phone"),
                        rs.getString("ailment"),
                        rs.getString("blood_group")
                );

                patients.add(patient);
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to fetch patients.", e
            );
        }

        return patients;
    }


    // READ: Find patient by ID
    @Override
    public Optional<Patient> findById(Integer id) {

        String sql = "SELECT * FROM patients WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Patient patient = new Patient(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getInt("age"),
                            rs.getString("phone"),
                            rs.getString("ailment"),
                            rs.getString("blood_group")
                    );

                    return Optional.of(patient);
                }
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to find patient.", e
            );
        }

        return Optional.empty();
    }


    // UPDATE: Update patient
    @Override
    public void update(Integer id, Patient patient) {

        if (!id.equals(patient.getId())) {
            throw new IllegalArgumentException(
                    "Patient ID must match."
            );
        }

        String sql = """
                UPDATE patients
                SET name = ?, age = ?, phone = ?,
                    ailment = ?, blood_group = ?
                WHERE id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, patient.getName());
            ps.setInt(2, patient.getAge());
            ps.setString(3, patient.getPhone());
            ps.setString(4, patient.getAilment());
            ps.setString(5, patient.getBloodGroup());
            ps.setInt(6, id);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new RecordNotFoundException(
                        "Patient ID " + id + " was not found."
                );
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to update patient.", e
            );
        }
    }


    // DELETE: Delete patient
    @Override
    public void delete(Integer id) {

        String sql = "DELETE FROM patients WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new RecordNotFoundException(
                        "Patient ID " + id + " was not found."
                );
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to delete patient.", e
            );
        }
    }
}
