// package hospital.repository;

// import hospital.model.Doctor;

// public class DoctorRepository extends JsonRepository<Doctor, Integer> {

//     public DoctorRepository() {

//         super(
//                 "data/doctors.json",
//                 Doctor.class, // Specify the entity class for Doctor
//                 Doctor::getId // Specify the method reference to extract the ID from a Doctor object
//         );

//     }

// }
package hospital.repository;

import hospital.database.DatabaseConnection;
import hospital.interfaces.IRepository;
import hospital.model.Doctor;

import hospital.exceptions.DuplicateRecordException;
import hospital.exceptions.RecordNotFoundException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DoctorRepository implements IRepository<Doctor, Integer> {

    // CREATE: Add doctor
    @Override
    public void save(Doctor doctor) {

        String sql = """
                INSERT INTO doctors
                (id, name, age, phone, specialization, room_number)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, doctor.getId());
            ps.setString(2, doctor.getName());
            ps.setInt(3, doctor.getAge());
            ps.setString(4, doctor.getPhone());
            ps.setString(5, doctor.getSpecialization());
            ps.setString(6, doctor.getRoomNumber());

            ps.executeUpdate();

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {
                throw new DuplicateRecordException(
                        "Doctor ID already exists."
                );
            }

            throw new RuntimeException(
                    "Unable to save doctor.", e
            );
        }
    }


    // READ: Get all doctors
    @Override
    public List<Doctor> findAll() {

        List<Doctor> doctors = new ArrayList<>();

        String sql = "SELECT * FROM doctors";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Doctor doctor = new Doctor(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("phone"),
                        rs.getString("specialization"),
                        rs.getString("room_number")
                );

                doctors.add(doctor);
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to fetch doctors.", e
            );
        }

        return doctors;
    }


    // READ: Find doctor by ID
    @Override
    public Optional<Doctor> findById(Integer id) {

        String sql = "SELECT * FROM doctors WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Doctor doctor = new Doctor(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getInt("age"),
                            rs.getString("phone"),
                            rs.getString("specialization"),
                            rs.getString("room_number")
                    );

                    return Optional.of(doctor);
                }
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to find doctor.", e
            );
        }

        return Optional.empty();
    }


    // UPDATE: Update doctor
    @Override
    public void update(Integer id, Doctor doctor) {

        if (!id.equals(doctor.getId())) {
            throw new IllegalArgumentException(
                    "Doctor ID must match."
            );
        }

        String sql = """
                UPDATE doctors
                SET name = ?, age = ?, phone = ?,
                    specialization = ?, room_number = ?
                WHERE id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, doctor.getName());
            ps.setInt(2, doctor.getAge());
            ps.setString(3, doctor.getPhone());
            ps.setString(4, doctor.getSpecialization());
            ps.setString(5, doctor.getRoomNumber());
            ps.setInt(6, id);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new RecordNotFoundException(
                        "Doctor ID " + id + " was not found."
                );
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to update doctor.", e
            );
        }
    }


    // DELETE: Delete doctor
    @Override
    public void delete(Integer id) {

        String sql = "DELETE FROM doctors WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new RecordNotFoundException(
                        "Doctor ID " + id + " was not found."
                );
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to delete doctor.", e
            );
        }
    }
}