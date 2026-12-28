package com.sms.model;

/**
 * JavaBean representing a Student record.
 */
public class Student {
    private int studentId;
    private String fullName;
    private int age;
    private String gender;
    private String email;
    private String mobileNumber;
    private String course;
    private String address;
    private String username;
    private String password;

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = trim(fullName); }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = trim(email); }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = trim(mobileNumber); }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = trim(course); }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = trim(address); }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = trim(username); }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    private static String trim(String val) {
        return val == null ? null : val.trim();
    }
}
