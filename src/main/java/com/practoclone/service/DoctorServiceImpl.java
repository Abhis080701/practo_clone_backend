package com.practoclone.service;

import java.io.IOException;
import java.util.List;

import com.practoclone.dto.DoctorUpdateRequest;
import com.practoclone.model.Doctor;
import com.practoclone.repository.DoctorRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;
    private final ImageStorageService imageStorageService;

    public DoctorServiceImpl(DoctorRepository doctorRepository, ImageStorageService imageStorageService) {
        this.doctorRepository = doctorRepository;
        this.imageStorageService = imageStorageService;
    }

    @Override
    public Doctor createDoctor(Doctor doctor, MultipartFile imageFile) throws IOException {
        doctor.setId(0);
        doctor.setImagePath(imageStorageService.store(imageFile));
        return doctorRepository.save(doctor);
    }

    @Override
    public void deleteDoctorById(Long id) {
        Doctor doctor = getDoctorById(id);
        doctorRepository.delete(doctor);
    }

    @Override
    public Doctor updateDoctor(Long id, DoctorUpdateRequest updatedDoctor, MultipartFile imageFile) throws IOException {
        Doctor existingDoctor = getDoctorById(id);
        if (updatedDoctor.getName() != null) existingDoctor.setName(updatedDoctor.getName());
        if (updatedDoctor.getEmail() != null) existingDoctor.setEmail(updatedDoctor.getEmail());
        if (updatedDoctor.getSpecialization() != null) existingDoctor.setSpecialization(updatedDoctor.getSpecialization());
        if (updatedDoctor.getQualification() != null) existingDoctor.setQualification(updatedDoctor.getQualification());
        if (updatedDoctor.getExperience() != null) existingDoctor.setExperience(updatedDoctor.getExperience());
        if (updatedDoctor.getAge() != null) existingDoctor.setAge(updatedDoctor.getAge());
        if (updatedDoctor.getMobileNo() != null) existingDoctor.setMobileNo(updatedDoctor.getMobileNo());
        if (updatedDoctor.getAddress() != null) existingDoctor.setAddress(updatedDoctor.getAddress());
        if (updatedDoctor.getAvailable() != null) existingDoctor.setAvailable(updatedDoctor.getAvailable());
        if (imageFile != null && !imageFile.isEmpty()) {
            existingDoctor.setImagePath(imageStorageService.store(imageFile));
        }
        return doctorRepository.save(existingDoctor);
    }

    @Override
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    @Override
    public Doctor getDoctorById(Long id) {
        return doctorRepository.findById(id).orElseThrow(() -> new DoctorNotFoundException(id));
    }
}



