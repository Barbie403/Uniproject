package it.spaceschool.dao;

public final class DAOFactory {

    public enum Mode { MEMORY, FILE_BINARY }

    // default mode (used for project delivery)
    public static final Mode MODE = Mode.FILE_BINARY;

    private DAOFactory() {
    }

    public static StudentDAO createStudentDAO() {
        return switch (MODE) {
            case FILE_BINARY -> new StudentDAOFileBinary();
            case MEMORY -> new StudentDAOMemory();
        };
    }

    public static CourseDAO createCourseDAO() {
        return new CourseDAOMemory();
    }
}