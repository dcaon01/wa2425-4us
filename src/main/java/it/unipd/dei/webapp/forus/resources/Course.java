package it.unipd.dei.webapp.forus.resources;

/**
 * Represents the data about a Course
 */
public class Course {

    /**
     * The ID of the course
     */
    private final String id;

    /**
     * The name of the course
     */
    private final String name;

    /**
     * The school to which the course belongs
     */
    private final String school;

    /**
     * Creates a new course
     *
     * @param id the ID of the course
     * @param name the name of the course
     * @param school the school to which the course belongs
     */
    public Course(final String id, final String name, final String school) {
        this.id = id;
        this.name = name;
        this.school = school;
    }

    /**
     * Gets the id of the course.
     *
     * @return the id of the course.
     */
    public String getId() {
        return id;
    }

    /**
     * Gets the name of the course.
     *
     * @return the name of the course.
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the school.
     *
     * @return the school.
     */
    public String getSchool() {
        return school;
    }
}
