package hospital.repository;

import hospital.model.Doctor;

public class DoctorRepository extends JsonRepository<Doctor, Integer> {

    public DoctorRepository() {

        super(
                "data/doctors.json",
                Doctor.class, // Specify the entity class for Doctor
                Doctor::getId // Specify the method reference to extract the ID from a Doctor object
        );

    }

}