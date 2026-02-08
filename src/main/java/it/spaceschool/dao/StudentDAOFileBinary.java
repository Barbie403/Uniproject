package it.spaceschool.dao;

import it.spaceschool.model.Student;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDAOFileBinary implements StudentDAO {

    // Persist data outside src/ to work correctly with Maven and IDE
    private static final Path FILE_PATH = Paths.get("data", "students.bin");

    private void ensureDataDir() {
        try {
            Files.createDirectories(FILE_PATH.getParent());
        } catch (IOException e) {
            throw new RuntimeException("Cannot create data directory", e);
        }
    }

    @Override
    public void save(Student s) {
        ensureDataDir();
        List<Student> all = findAll();
        all.add(s);
        write(all);
    }

    @Override
    public void update(Student s) {
        ensureDataDir();
        List<Student> all = findAll();
        all.removeIf(st -> st.getUsername().equals(s.getUsername()));
        all.add(s);
        write(all);
    }

    @Override
    public Optional<Student> findByUsername(String username) {
        return findAll().stream()
                .filter(s -> s.getUsername().equals(username))
                .findFirst();
    }

    @Override
    public Optional<Student> findByEmail(String email) {
        return findAll().stream()
                .filter(s -> s.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    @Override
    public List<Student> findAll() {
        ensureDataDir();
        if (!Files.exists(FILE_PATH)) {
            return new ArrayList<>();
        }

        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(FILE_PATH.toFile()))) {

            Object obj = ois.readObject();

            if (!(obj instanceof List<?> rawList)) {
                throw new RuntimeException("Invalid data format in students binary file");
            }

            List<Student> students = new ArrayList<>();
            for (Object item : rawList) {
                if (!(item instanceof Student student)) {
                    throw new RuntimeException("Invalid student entry in binary file");
                }
                students.add(student);
            }

            return students;

        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Error reading students binary file", e);
        }
    }

    private void write(List<Student> list) {
        ensureDataDir();
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(FILE_PATH.toFile()))) {
            oos.writeObject(list);
        } catch (IOException e) {
            throw new RuntimeException("Error writing students binary file", e);
        }
    }
}