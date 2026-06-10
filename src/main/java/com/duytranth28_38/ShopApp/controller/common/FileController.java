package com.duytranth28_38.ShopApp.controller.common;

import com.duytranth28_38.ShopApp.dto.response.ApiResponse;
import com.duytranth28_38.ShopApp.dto.response.file.FileResponse;
import com.duytranth28_38.ShopApp.service.interfaces.IFileManagementService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/file/media")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FileController {

    IFileManagementService fileManagementService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ApiResponse<FileResponse> uploadMedia(@RequestPart(value = "file") MultipartFile file,
                                          @RequestParam(required = false) Map<String, String> params) throws IOException {

        return ApiResponse.<FileResponse>builder()
                .data(fileManagementService.uploadFile(file,params))
                .build();
    }

    @PostMapping(value = "/upload-multiple", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ApiResponse<List<FileResponse>> uploadMultipleFiles(@RequestPart(value = "files") MultipartFile[] files,
                                                        @RequestPart(value = "metadata",required = false)
                                                        String metadataJson)
            throws IOException {
        List<Map<String, String>> metadata = null;
        if (metadataJson != null) {
            ObjectMapper mapper = new ObjectMapper();
            metadata = mapper.readValue(metadataJson, new TypeReference<>() {});
        }

        return ApiResponse.<List<FileResponse>>builder()
                .data(fileManagementService.uploadMultipleFiles(files, metadata))
                .build();
    }

    @GetMapping("/download/{fileName}")
    ResponseEntity<Resource> downloadMedia(@PathVariable("fileName") String fileName) throws IOException {
        var fileData = fileManagementService.download(fileName);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE,fileData.contentType())
                .body(fileData.resource());
    }

    @DeleteMapping("/delete/{id}")
    ResponseEntity<Void> deleteFile(@PathVariable("id") String id) {

        fileManagementService.deleteFile(id);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/deletes/{ids}")
    ResponseEntity<Void> deleteFiles(@PathVariable("ids") String[] ids) throws IOException {

        fileManagementService.deleteFiles(ids);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/deleteAllFiles")
    ResponseEntity<Void> deleteAllFiles() {

        fileManagementService.deleteAllFiles();

        return ResponseEntity.noContent().build();
    }
}
