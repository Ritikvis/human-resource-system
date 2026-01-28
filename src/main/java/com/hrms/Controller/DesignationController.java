package com.hrms.Controller;

import com.hrms.DTOS.DesignationRequestDto;
import com.hrms.DTOS.DesignationResponseDto;
import com.hrms.Exceptions.BadReqException;
import com.hrms.Service.DesignationService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


import org.springframework.security.access.prepost.PreAuthorize;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/designation")
public class DesignationController {

    @Autowired
    private DesignationService designationService;

    @PostMapping("/add")
    public ResponseEntity<DesignationResponseDto> addDesignation(@RequestBody DesignationRequestDto dto) {
        DesignationResponseDto response = designationService.addDesignation(dto);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/upload")
    @PreAuthorize("hasRole('ADMIN')")
    public List<DesignationResponseDto> uploadDesignationSheet(@RequestParam("file") MultipartFile file)
            throws IOException {

        if (file.isEmpty()) {
            throw new BadReqException("File is empty");
        }

        return designationService.saveDesignationsFromFile(file);
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public List<DesignationResponseDto> getAllDesignations(
            @RequestParam(defaultValue = "0") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String search) {

        return designationService.getAllDesignationsList(pageNumber, pageSize, search);
    }

}
