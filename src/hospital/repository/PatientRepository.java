package hospital.repository;

import hospital.model.Patient;

public class PatientRepository extends JsonRepository<Patient, Integer> {

    public PatientRepository() {

        super(
                "data/patients.json",
                Patient.class, // Specify the entity class for Patient
                Patient::getId // Specify the method reference to extract the ID from a Patient object
        );

    }

}