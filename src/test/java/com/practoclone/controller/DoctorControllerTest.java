package com.practoclone.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import com.practoclone.dto.DoctorUpdateRequest;
import com.practoclone.model.Doctor;
import com.practoclone.service.DoctorNotFoundException;
import com.practoclone.service.DoctorService;
import com.practoclone.service.ImageStorageService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.MultipartFile;

@WebMvcTest(DoctorController.class)
@Import({ApiExceptionHandler.class, ImageStorageService.class})
class DoctorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DoctorService doctorService;

    @Test
    void emptyDoctorListReturnsOkWithAnEmptyArray() throws Exception {
        when(doctorService.getAllDoctors()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/doctors"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void missingDoctorReturnsNotFound() throws Exception {
        when(doctorService.getDoctorById(123L)).thenThrow(new DoctorNotFoundException(123L));

        mockMvc.perform(get("/api/v1/doctor/123"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Doctor with ID 123 not found."));
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/delete/123"))
                .andExpect(status().isNoContent());

        verify(doctorService).deleteDoctorById(123L);
    }

    @Test
    void createIgnoresClientSuppliedImagePathAndId() throws Exception {
        Doctor created = new Doctor();
        created.setName("Dr. Example");
        when(doctorService.createDoctor(any(Doctor.class), isNull())).thenReturn(created);

        mockMvc.perform(post("/api/v1/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":99,\"name\":\"Dr. Example\",\"imagePath\":\"/etc/passwd\"}"))
                .andExpect(status().isCreated());

        ArgumentCaptor<Doctor> doctorCaptor = ArgumentCaptor.forClass(Doctor.class);
        verify(doctorService).createDoctor(doctorCaptor.capture(), isNull());
        assertEquals(0, doctorCaptor.getValue().getId());
        assertNull(doctorCaptor.getValue().getImagePath());
    }

    @Test
    void createAcceptsMultipartImage() throws Exception {
        Doctor created = new Doctor();
        created.setName("Dr. Example");
        when(doctorService.createDoctor(any(Doctor.class), any(MultipartFile.class))).thenReturn(created);
        MockMultipartFile doctorPart = new MockMultipartFile(
                "doctor", "doctor.json", MediaType.APPLICATION_JSON_VALUE,
                "{\"id\":99,\"name\":\"Dr. Example\",\"imagePath\":\"/etc/passwd\"}".getBytes());
        MockMultipartFile imagePart = new MockMultipartFile(
                "image", "doctor.png", MediaType.IMAGE_PNG_VALUE,
                new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A});

        mockMvc.perform(multipart("/api/v1/create").file(doctorPart).file(imagePart))
                .andExpect(status().isCreated());

        ArgumentCaptor<Doctor> doctorCaptor = ArgumentCaptor.forClass(Doctor.class);
        verify(doctorService).createDoctor(doctorCaptor.capture(), any(MultipartFile.class));
        assertEquals(0, doctorCaptor.getValue().getId());
        assertNull(doctorCaptor.getValue().getImagePath());
    }

    @Test
    void updateAcceptsExplicitZeroAndFalseValues() throws Exception {
        mockMvc.perform(put("/api/v1/update/42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"experience\":0,\"age\":0,\"mobileNo\":0,\"available\":false}"))
                .andExpect(status().isOk());

        ArgumentCaptor<DoctorUpdateRequest> updateCaptor = ArgumentCaptor.forClass(DoctorUpdateRequest.class);
        verify(doctorService).updateDoctor(
                eq(42L), updateCaptor.capture(), isNull());
        assertEquals(0, updateCaptor.getValue().getExperience());
        assertEquals(0L, updateCaptor.getValue().getMobileNo());
        assertEquals(Boolean.FALSE, updateCaptor.getValue().getAvailable());
    }

    @Test
    void updateAcceptsMultipartImage() throws Exception {
        MockMultipartFile doctorPart = new MockMultipartFile(
                "doctor", "doctor.json", MediaType.APPLICATION_JSON_VALUE, "{}".getBytes());
        MockMultipartFile imagePart = new MockMultipartFile(
                "image", "doctor.png", MediaType.IMAGE_PNG_VALUE, new byte[]{1});

        mockMvc.perform(multipart("/api/v1/update/42")
                        .file(doctorPart)
                        .file(imagePart)
                        .with(request -> {
                            request.setMethod("PUT");
                            return request;
                        }))
                .andExpect(status().isOk());

        verify(doctorService).updateDoctor(eq(42L), any(DoctorUpdateRequest.class), any(MultipartFile.class));
    }
}