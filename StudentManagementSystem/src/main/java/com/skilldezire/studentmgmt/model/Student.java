package com.skilldezire.studentmgmt.model;

import java.util.Objects;

/**
 * Represents a student entity persisted in the {@code students} database table.
 */
public class Student {

    private int id;
    private String name;
    private int age;
    private String grade;
    private String email;
    private String phone;

    /**
     * Creates an empty {@code Student} instance.
     */
    public Student() {
    }

    /**
     * Creates a new {@code Student} without an assigned database ID.
     *
     * @param name  full name of the student
     * @param age   age in years
     * @param grade academic grade or score label
     * @param email unique email address
     * @param phone contact phone number
     */
    public Student(String name, int age, String grade, String email, String phone) {
        this.name = name;
        this.age = age;
        this.grade = grade;
        this.email = email;
        this.phone = phone;
    }

    /**
     * Creates a {@code Student} with all fields populated, including the database ID.
     *
     * @param id    unique student identifier
     * @param name  full name of the student
     * @param age   age in years
     * @param grade academic grade or score label
     * @param email unique email address
     * @param phone contact phone number
     */
    public Student(int id, String name, int age, String grade, String email, String phone) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.grade = grade;
        this.email = email;
        this.phone = phone;
    }

    /**
     * Returns the student's unique database ID.
     *
     * @return student ID
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the student's unique database ID.
     *
     * @param id student ID
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Returns the student's full name.
     *
     * @return student name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the student's full name.
     *
     * @param name student name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the student's age in years.
     *
     * @return student age
     */
    public int getAge() {
        return age;
    }

    /**
     * Sets the student's age in years.
     *
     * @param age student age
     */
    public void setAge(int age) {
        this.age = age;
    }

    /**
     * Returns the student's academic grade.
     *
     * @return student grade
     */
    public String getGrade() {
        return grade;
    }

    /**
     * Sets the student's academic grade.
     *
     * @param grade student grade
     */
    public void setGrade(String grade) {
        this.grade = grade;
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
     * Returns the student's contact phone number.
     *
     * @return student phone number
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Sets the student's contact phone number.
     *
     * @param phone student phone number
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Student)) {
            return false;
        }
        Student other = (Student) obj;
        return id == other.id
                && age == other.age
                && Objects.equals(name, other.name)
                && Objects.equals(grade, other.grade)
                && Objects.equals(email, other.email)
                && Objects.equals(phone, other.phone);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, age, grade, email, phone);
    }

    @Override
    public String toString() {
        return "Student{"
                + "id=" + id
                + ", name='" + name + '\''
                + ", age=" + age
                + ", grade='" + grade + '\''
                + ", email='" + email + '\''
                + ", phone='" + phone + '\''
                + '}';
    }
}
