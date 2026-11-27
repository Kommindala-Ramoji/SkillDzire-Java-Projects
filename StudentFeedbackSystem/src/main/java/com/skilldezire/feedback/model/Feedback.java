package com.skilldezire.feedback.model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Domain entity representing a single student feedback submission.
 */
public class Feedback implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String studentName;
    private String email;
    private String course;
    private String category;
    private int rating;
    private String comments;
    private Timestamp submittedAt;

    /**
     * Creates an empty {@link Feedback} instance.
     */
    public Feedback() {
    }

    /**
     * Creates a new {@link Feedback} submission prior to persistence.
     *
     * @param studentName name of the submitting student
     * @param email       contact email of the student
     * @param course      course or program title
     * @param category    feedback category
     * @param rating      numeric rating between 1 and 5
     * @param comments    detailed feedback comments
     */
    public Feedback(String studentName, String email, String course, String category, int rating, String comments) {
        this.studentName = studentName;
        this.email = email;
        this.course = course;
        this.category = category;
        this.rating = rating;
        this.comments = comments;
    }

    /**
     * Creates a fully populated {@link Feedback} entity retrieved from persistence.
     *
     * @param id          unique database identifier
     * @param studentName name of the submitting student
     * @param email       contact email of the student
     * @param course      course or program title
     * @param category    feedback category
     * @param rating      numeric rating between 1 and 5
     * @param comments    detailed feedback comments
     * @param submittedAt submission timestamp
     */
    public Feedback(int id, String studentName, String email, String course,
                    String category, int rating, String comments, Timestamp submittedAt) {
        this.id = id;
        this.studentName = studentName;
        this.email = email;
        this.course = course;
        this.category = category;
        this.rating = rating;
        this.comments = comments;
        this.submittedAt = submittedAt;
    }

    /**
     * Returns the unique identifier of this feedback entry.
     *
     * @return feedback ID
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the unique identifier of this feedback entry.
     *
     * @param id feedback ID
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Returns the student's full name.
     *
     * @return student name
     */
    public String getStudentName() {
        return studentName;
    }

    /**
     * Sets the student's full name.
     *
     * @param studentName student name
     */
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    /**
     * Returns the student's email address.
     *
     * @return student email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the student's email address.
     *
     * @param email student email
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Returns the evaluated course or program name.
     *
     * @return course name
     */
    public String getCourse() {
        return course;
    }

    /**
     * Sets the evaluated course or program name.
     *
     * @param course course name
     */
    public void setCourse(String course) {
        this.course = course;
    }

    /**
     * Returns the feedback category.
     *
     * @return category name
     */
    public String getCategory() {
        return category;
    }

    /**
     * Sets the feedback category.
     *
     * @param category category name
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Returns the star rating from 1 to 5.
     *
     * @return numeric rating
     */
    public int getRating() {
        return rating;
    }

    /**
     * Sets the star rating from 1 to 5.
     *
     * @param rating numeric rating
     */
    public void setRating(int rating) {
        this.rating = rating;
    }

    /**
     * Returns the detailed student comments.
     *
     * @return feedback comments
     */
    public String getComments() {
        return comments;
    }

    /**
     * Sets the detailed student comments.
     *
     * @param comments feedback comments
     */
    public void setComments(String comments) {
        this.comments = comments;
    }

    /**
     * Returns the timestamp when the feedback was recorded.
     *
     * @return submission timestamp
     */
    public Timestamp getSubmittedAt() {
        return submittedAt;
    }

    /**
     * Sets the timestamp when the feedback was recorded.
     *
     * @param submittedAt submission timestamp
     */
    public void setSubmittedAt(Timestamp submittedAt) {
        this.submittedAt = submittedAt;
    }

    @Override
    public String toString() {
        return "Feedback{" +
                "id=" + id +
                ", studentName='" + studentName + '\'' +
                ", email='" + email + '\'' +
                ", course='" + course + '\'' +
                ", category='" + category + '\'' +
                ", rating=" + rating +
                ", submittedAt=" + submittedAt +
                '}';
    }
}
