package org.example.ems.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.aspectj.bridge.IMessage;
import org.hibernate.validator.constraints.UniqueElements;
import org.jspecify.annotations.NonNull;

@Entity
@Table(name = "employee")
public class Employee {

    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    @NotNull
    @NotBlank(message = "Name cannot be blank")
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @Column(unique = true)
    @NonNull
    @Email
    @NotBlank(message = "Email-id already exists, try again with new")
    private String email;

    @NonNull
    @Column(unique = true)
    @NotBlank(message = "Phone number can't be blank")
    private String phone;

    @Column
    @NotNull()
    private Double salary;

    @NotNull()
    @Column
    private int age;

    @NotNull
    @Column
    @NotBlank(message = "Designation can't be blank")
    private String designation;

    @NotNull
    @Column
    @NotBlank(message = "Gender can't be blank")
    private String gender;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public @NonNull String getEmail() {
        return email;
    }

    public void setEmail(@NonNull String email) {
        this.email = email;
    }

    public @NonNull String getPhone() {
        return phone;
    }

    public void setPhone(@NonNull String phone) {
        this.phone = phone;
    }

    public @NonNull Double getSalary() {
        return salary;
    }

    public void setSalary(@NonNull Double salary) {
        this.salary = salary;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }
}