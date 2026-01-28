package com.hrms.Service;

import com.hrms.DTOS.DesignationRequestDto;

import com.hrms.DTOS.DesignationResponseDto;
import com.hrms.Entity.Department;
import com.hrms.Entity.Designation;
import com.hrms.Exceptions.BadReqException;
import com.hrms.Repository.DepartmentRepository;
import com.hrms.Repository.DesignationRepository;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DesignationService {

    @Autowired
    private DesignationRepository designationRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    public DesignationResponseDto addDesignation(DesignationRequestDto dto) {
        Department dept = departmentRepository.findById(dto.getDeptId())
                .orElseThrow(() -> new RuntimeException("Department not found"));

        // Optional: check duplicate
        if (designationRepository.existsByDesignation(dto.getDesignation())) {
            throw new RuntimeException("Designation already exists");
        }

        Designation designation = Designation.builder()
                .designation(dto.getDesignation())
                .status(true)
                .createdAt(new Date())
                .updatedAt(new Date())
                .department(dept)
                .build();

        Designation saved = designationRepository.save(designation);

        return DesignationResponseDto.builder()
                .designationId(saved.getDesignationId())
                .designation(saved.getDesignation())
                .status(saved.getStatus())
                .createdAt(saved.getCreatedAt())
                .updatedAt(saved.getUpdatedAt())
                .build();
    }

    public List<DesignationResponseDto> saveDesignationsFromFile(MultipartFile file) throws IOException {

        if (!DesignationHelper.checkExcelFormat(file)) {
            throw new BadReqException("Please upload a valid Excel document");
        }

        List<Designation> designations = DesignationHelper.convertExcelToListProduct(file.getInputStream());

        List<Designation> savedList = designationRepository.saveAll(designations);

        // Convert entity to DTO
        return savedList.stream()
                .map(d -> DesignationResponseDto.builder()
                        .designationId(d.getDesignationId())
                        .designation(d.getDesignation())
                        .status(d.getStatus())
                        .createdAt(d.getCreatedAt())
                        .updatedAt(d.getUpdatedAt())
                        .build())
                .toList();
    }

    public List<DesignationResponseDto> getAllDesignationsList(int pageNo, int pageSize, String search) {

        List<Designation> allDesignations;
        if (search == null || search.isEmpty()) {
            allDesignations = designationRepository.findAll();
        } else {
            allDesignations = designationRepository.findByDesignationContainingIgnoreCase(search);
        }
        int start = pageNo * pageSize;
        int end = Math.min(start + pageSize, allDesignations.size());

        if (start > allDesignations.size()) {
            return List.of(); // empty list
        }

        List<Designation> pagedList = allDesignations.subList(start, end);

        return pagedList.stream()
                .map(d -> DesignationResponseDto.builder()
                        .designationId(d.getDesignationId())
                        .designation(d.getDesignation())
                        .status(d.getStatus())
                        .createdAt(d.getCreatedAt())
                        .updatedAt(d.getUpdatedAt())
                        .build())
                .collect(Collectors.toList());
    }

}