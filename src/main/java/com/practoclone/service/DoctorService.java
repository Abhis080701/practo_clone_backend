package com.practoclone.service;

import java.io.IOException;
import java.util.List;

import com.practoclone.dto.DoctorUpdateRequest;
import org.springframework.web.multipart.MultipartFile;

import com.practoclone.model.Doctor;

public interface DoctorService {
	Doctor createDoctor(Doctor doctor, MultipartFile imageFile) throws IOException;

	List<Doctor> getAllDoctors();
	
	Doctor getDoctorById(Long id);

	void deleteDoctorById(Long id);

	Doctor updateDoctor(Long id, DoctorUpdateRequest updatedDoctor, MultipartFile imageFile) throws IOException;

}