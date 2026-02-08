package it.spaceschool.model;

import java.util.Objects;

/**
 * @param id            e.g. "ASTRO101"
 * @param name          e.g. "Astronomy 101"
 * @param level         e.g. "base", "adv"
 * @param durationHours e.g. 10
 */
public record Course(String id, String name, String level, int durationHours) {

    public Course {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Course id cannot be empty");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Course name cannot be empty");
        }
        if (level == null || level.isBlank()) {
            throw new IllegalArgumentException("Course level cannot be empty");
        }
        if (durationHours <= 0) {
            throw new IllegalArgumentException("Course duration must be > 0");
        }

    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course course)) return false;
        return id.equals(course.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
