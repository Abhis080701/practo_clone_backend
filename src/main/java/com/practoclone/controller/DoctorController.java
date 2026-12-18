package com.practoclone.controller;

import java.io.IOException;
import java.util.List;

import com.practoclone.dto.DoctorUpdateRequest;
import com.practoclone.model.Doctor;
import com.practoclone.service.DoctorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping("/doctors")
    public ResponseEntity<List<Doctor>> getAllDoctors() {
        return ResponseEntity.ok(doctorService.getAllDoctors());
    }

    @GetMapping("/doctor/{id}")
    public ResponseEntity<Doctor> getDoctorById(@PathVariable Long id) {
        return ResponseEntity.ok(doctorService.getDoctorById(id));
    }

    @PostMapping(value = "/create", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> create(@RequestBody Doctor doctor) throws IOException {
        return createDoctor(doctor, null);
    }

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> createWithImage(
            @RequestPart("doctor") Doctor doctor,
            @RequestPart(value = "image", required = false) MultipartFile imageFile) throws IOException {
        return createDoctor(doctor, imageFile);
    }

    @PutMapping(value = "/update/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> updateDoctor(
            @PathVariable Long id,
            @RequestBody DoctorUpdateRequest updatedDoctor) throws IOException {
        return updateDoctor(id, updatedDoctor, null);
    }

    @PutMapping(value = "/update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> updateDoctorWithImage(
            @PathVariable Long id,
            @RequestPart("doctor") DoctorUpdateRequest updatedDoctor,
            @RequestPart(value = "image", required = false) MultipartFile imageFile) throws IOException {
        return updateDoctor(id, updatedDoctor, imageFile);
    }

    private ResponseEntity<String> updateDoctor(
            Long id,
            DoctorUpdateRequest updatedDoctor,
            MultipartFile imageFile) throws IOException {
        if (updatedDoctor == null) {
            return ResponseEntity.badRequest().body("Doctor update payload is required.");
        }
        doctorService.updateDoctor(id, updatedDoctor, imageFile);
        return ResponseEntity.ok("Doctor with ID " + id + " updated successfully.");
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteDoctor(@PathVariable Long id) {
        doctorService.deleteDoctorById(id);
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<String> createDoctor(Doctor doctor, MultipartFile imageFile) throws IOException {
        if (doctor == null) {
            return ResponseEntity.badRequest().body("Doctor payload is required.");
        }
        doctor.setId(0);
        doctor.setImagePath(null);
        Doctor createdDoctor = doctorService.createDoctor(doctor, imageFile);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdDoctor.getName() + " Doctor Created !");
    }
}
