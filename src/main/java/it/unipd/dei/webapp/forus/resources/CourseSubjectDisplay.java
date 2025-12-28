package it.unipd.dei.webapp.forus.resources;

/**
 * Represents an enriched course-subject view used for display purposes.
 * Includes both IDs and human-readable names for the subject and course.
 */
public class CourseSubjectDisplay {

    /**
     * The unique identifier of the course subject
     */
    private final String id;

    /**
     * Whether the course subject is expired
     */
    private final boolean isExpired;

    /**
     * The year the course subject refers to
     */
    private final int year;

    /**
     * The semester the course subject refers to
     */
    private final boolean semester;

    /**
     * The subject name
     */
    private final String subject;

    /**
     * The course name
     */
    private final String course;

    /**
     * The human-readable name of the subject (e.g., "Software Engineering")
     */
    private final String subjectName;

    /**
     * The human-readable name of the course (e.g., "Computer Science")
     */
    private final String courseName;

    /**
     * Creates a new CourseSubjectDisplay instance with both ID and name fields.
     *
     * @param id the unique identifier of the course subject
     * @param isExpired whether the course subject is expired
     * @param year the year the course subject refers to
     * @param semester the semester (true = second, false = first)
     * @param subject the subject identifier
     * @param course the course identifier
     * @param subjectName the full name of the subject
     * @param courseName the full name of the course
     */
    public CourseSubjectDisplay(final String id, final boolean isExpired, final int year, final boolean semester,
            final String subject, final String course, final String subjectName, final String courseName) {
        this.id = id;
        this.isExpired = isExpired;
        this.year = year;
        this.semester = semester;
        this.subject = subject;
        this.course = course;
        this.subjectName = subjectName;
        this.courseName = courseName;
    }

    /**
     * Gets the unique identifier of the course-subject relation.
     *
     * @return the unique ID.
     */
    public final String getId() {
        return id;
    }

    /**
     * Checks whether the course-subject is expired.
     *
     * @return {@code true} if expired, {@code false} otherwise.
     */
    public final boolean isExpired() {
        return isExpired;
    }

    /**
     * Gets the academic year associated with the course-subject.
     *
     * @return the year value.
     */
    public final int getYear() {
        return year;
    }

    /**
     * Returns the semester indicator of the course subject.
     *
     * @return {@code true} if second semester, {@code false} if first
     */
    public final boolean getSemester() {
        return semester;
    }

    /**
     * Gets the identifier of the subject.
     *
     * @return the subject ID.
     */
    public final String getSubject() {
        return subject;
    }

    /**
     * Gets the identifier of the course.
     *
     * @return the course ID.
     */
    public final String getCourse() {
        return course;
    }

    /**
     * Gets the display name of the subject.
     *
     * @return the full name of the subject.
     */
    public final String getSubjectName() {
        return subjectName;
    }

    /**
     * Gets the display name of the course.
     *
     * @return the full name of the course.
     */
    public final String getCourseName() {
        return courseName;
    }
}
