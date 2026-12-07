package hospital.repository;

import com.google.gson.Gson; // Importing Gson library for JSON serialization and deserialization
import com.google.gson.GsonBuilder;// Importing GsonBuilder for creating Gson instances with custom configurations
import com.google.gson.reflect.TypeToken;// Importing TypeToken for handling generic types during JSON deserialization

import hospital.interfaces.IRepository;
import hospital.exceptions.DuplicateRecordException;
import hospital.exceptions.RecordNotFoundException;

import java.io.Reader;// Importing Reader for reading character streams
import java.io.Writer;// Importing Writer for writing character streams
import java.io.IOException;// Importing IOException for handling input/output exceptions

import java.lang.reflect.Type;// Importing Type for representing generic types at runtime

import java.nio.file.Files;// Importing Files for file operations
import java.nio.file.Path;// Importing Path for representing file paths
import java.nio.file.Paths;// Importing Paths for creating Path instances

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class JsonRepository<T, ID> implements IRepository<T, ID> {

    private final Path filePath;

    private final Class<T> entityClass;

    private final Function<T, ID> idExtractor;

    private final Gson gson = new GsonBuilder() // Creating a Gson instance with custom settings
            .setPrettyPrinting() // Enabling pretty printing for JSON output
            .create();// Creating the Gson instance


    // Constructor
    public JsonRepository(
            String fileName,
            Class<T> entityClass,
            Function<T, ID> idExtractor) {

        this.filePath = Paths.get(fileName);

        this.entityClass = entityClass;

        this.idExtractor = idExtractor;

        initializeFile();
    }


    // Create folder and JSON file automatically
    private void initializeFile() {

        try {

            Path parent = filePath.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            if (!Files.exists(filePath)) {

                Files.writeString(filePath, "[]");

            }

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to initialize JSON file: " + filePath, e
            );
        }
    }


    // Read all records from JSON file
    private List<T> readData() {

        try (Reader reader = Files.newBufferedReader(filePath)) {// Using try-with-resources to automatically close the reader 

            Type listType = TypeToken // TypeToken is a class from the com.google.gson.reflect package that can be used to create a Type object from a generic type
                    .getParameterized(List.class, entityClass) // getParameterized is a static method of the TypeToken class that can be used to create a Type object for a parameterized type, such as List<T>. It takes two arguments: the raw type (List.class) and the type parameter (entityClass). It returns a Type object that represents the parameterized type List<T>.
                    .getType(); // getType is a method of the TypeToken class that can be used to retrieve the Type object that represents the generic type. It returns a Type object that can be used for JSON deserialization.

            List<T> data = gson.fromJson(reader, listType);

            return data == null ? new ArrayList<>() : data;

        } catch (IOException e) {

            throw new RuntimeException("Unable to read JSON file.", e);
        }
    }


    // Write all records into JSON file
    private void writeData(List<T> data) {

        try (Writer writer = Files.newBufferedWriter(filePath)) {

            gson.toJson(data, writer);

        } catch (IOException e) {

            throw new RuntimeException("Unable to write JSON file.", e);
        }
    }


    // Save a new record
    @Override
    public void save(T entity) {

        List<T> records = readData();

        ID id = idExtractor.apply(entity);

        for (T record : records) {

            if (id.equals(idExtractor.apply(record))) {

                throw new DuplicateRecordException(
                        "ID " + id + " already exists."
                );
            }
        }

        records.add(entity);

        writeData(records);
    }


    // Fetch all records
    @Override
    public List<T> findAll() {

        return readData();
    }


    // Search record by ID
    @Override
    public Optional<T> findById(ID id) {

        List<T> records = readData();

        return records.stream()
                .filter(record -> id.equals(idExtractor.apply(record)))
                .findFirst();
    }


    // Update an existing record
    @Override
    public void update(ID id, T entity) {

        List<T> records = readData();

        if (!id.equals(idExtractor.apply(entity))) {

            throw new IllegalArgumentException(
                    "Entity ID must match searched ID."
            );
        }

        for (int i = 0; i < records.size(); i++) {

            if (id.equals(idExtractor.apply(records.get(i)))) {

                records.set(i, entity);

                writeData(records);

                return;
            }
        }

        throw new RecordNotFoundException(
                "No record found with ID " + id + "."
        );
    }


    // Delete a record
    @Override
    public void delete(ID id) {

        List<T> records = readData();

        boolean removed = records.removeIf(
                record -> id.equals(idExtractor.apply(record))
        );

        if (!removed) {

            throw new RecordNotFoundException(
                    "No record found with ID " + id + "."
            );
        }

        writeData(records);
    }

}