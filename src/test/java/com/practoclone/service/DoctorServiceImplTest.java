package com.practoclone.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import com.practoclone.dto.DoctorUpdateRequest;
import com.practoclone.model.Doctor;
import com.practoclone.repository.DoctorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class DoctorServiceImplTest {

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private ImageStorageService imageStorageService;

    @InjectMocks
    private DoctorServiceImpl doctorService;

    @Test
    void createsDoctorWithoutAnImage() throws Exception {
        Doctor doctor = new Doctor();
        doctor.setName("Dr. Example");
        when(imageStorageService.store(null)).thenReturn(null);
        when(doctorRepository.save(doctor)).thenReturn(doctor);

        Doctor created = doctorService.createDoctor(doctor, null);

        assertSame(doctor, created);
        verify(doctorRepository).save(doctor);
    }

    @Test
    void updateCanSetNumericValuesToZeroAndAvailabilityToFalse() throws Exception {
        Doctor existingDoctor = new Doctor();
        existingDoctor.setExperience(12);
        existingDoctor.setAge(45);
        existingDoctor.setMobileNo(1234567890L);
        existingDoctor.setAvailable(true);
        when(doctorRepository.findById(42L)).thenReturn(Optional.of(existingDoctor));
        when(doctorRepository.save(existingDoctor)).thenReturn(existingDoctor);

        DoctorUpdateRequest update = new DoctorUpdateRequest();
        update.setExperience(0);
        update.setAge(0);
        update.setMobileNo(0L);
        update.setAvailable(false);

        Doctor updatedDoctor = doctorService.updateDoctor(42L, update, null);

        assertEquals(0, updatedDoctor.getExperience());
        assertEquals(0, updatedDoctor.getAge());
        assertEquals(0L, updatedDoctor.getMobileNo());
        assertFalse(updatedDoctor.isAvailable());
    }

    @Test
    void updateCanReplaceImageWithUploadedFile() throws Exception {
        Doctor existingDoctor = new Doctor();
        existingDoctor.setImagePath("/images/old.png");
        MockMultipartFile imageFile = new MockMultipartFile("image", "doctor.png", "image/png", new byte[]{1});
        when(doctorRepository.findById(7L)).thenReturn(Optional.of(existingDoctor));
        when(imageStorageService.store(imageFile)).thenReturn("/images/new.png");
        when(doctorRepository.save(existingDoctor)).thenReturn(existingDoctor);

        DoctorUpdateRequest update = new DoctorUpdateRequest();
        Doctor updatedDoctor = doctorService.updateDoctor(7L, update, imageFile);

        assertEquals("/images/new.png", updatedDoctor.getImagePath());
    }
}