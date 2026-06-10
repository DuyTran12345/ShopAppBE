package com.duytranth28_38.ShopApp.service.impl;

import com.duytranth28_38.ShopApp.dto.FileInfoDTO;
import com.duytranth28_38.ShopApp.dto.request.file.FileUploadRequest;
import com.duytranth28_38.ShopApp.dto.response.file.FileData;
import com.duytranth28_38.ShopApp.dto.response.file.FileResponse;
import com.duytranth28_38.ShopApp.entity.FileManagementEntity;
import com.duytranth28_38.ShopApp.exception.AppException;
import com.duytranth28_38.ShopApp.exception.ErrorCode;
import com.duytranth28_38.ShopApp.mapper.FileManagementMapper;
import com.duytranth28_38.ShopApp.repository.file.FileManagementRepository;
import com.duytranth28_38.ShopApp.repository.file.FileRepository;
import com.duytranth28_38.ShopApp.service.interfaces.IFileManagementService;
import com.duytranth28_38.ShopApp.utils.SecurityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FileManagementServiceImpl implements IFileManagementService {

    FileRepository fileRepository;
    FileManagementRepository fileManagementRepository;
    FileManagementMapper fileManagementMapper;

    SecurityUtils securityUtils;

    @Override
    @Transactional
    public FileResponse uploadFile(MultipartFile file, Map<String, String> params) throws IOException {
        return processFileUpload(file,params);
    }

    @Override
    @Transactional
    public List<FileResponse> uploadMultipleFiles(MultipartFile[] files, List<Map<String, String>> metadata)
            throws IOException {
        List<FileResponse> responses = new ArrayList<>();
        for (int i = 0; i < files.length; i++) {
            Map<String, String> params = (metadata != null && i < metadata.size()) ? metadata.get(i) : new HashMap<>();

            responses.add(processFileUpload(files[i],params));
        }

        return responses;
    }

    @Override
    public FileData download(String fileName) throws IOException {
        var fileMgmt = fileManagementRepository.findById(fileName).orElseThrow(
                () -> new AppException(ErrorCode.FILE_NOT_FOUND));
        var resource = fileRepository.read(fileMgmt);
        return new FileData(fileMgmt.getContentType(),resource);
    }

    @Override
    @Transactional
    public void deleteFile(String id) {
        var fileEntity = fileManagementRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.FILE_NOT_FOUND));
        try {
            fileRepository.delete(fileEntity.getId());
        } catch (Exception e) {
            throw new AppException(ErrorCode.FILE_NOT_DELETE);
        }
        fileManagementRepository.delete(fileEntity);

    }

    @Override
    @Transactional
    public void deleteAllFiles() {
        List<FileManagementEntity> files = fileManagementRepository.findAll();
        if (files.isEmpty()) throw new AppException(ErrorCode.FILE_NOT_FOUND);
        fileRepository.deletedAllFiles();

        fileManagementRepository.deleteAll();
    }

    @Override
    @Transactional
    public void deleteFiles(String[] ids) {
        for (String id : ids) {
            var file = fileManagementRepository.findById(id)
                    .orElseThrow(() -> new AppException(ErrorCode.FILE_NOT_FOUND));
            fileRepository.delete(file.getId());
            fileManagementRepository.delete(file);
        }
    }

    private FileResponse processFileUpload(MultipartFile file, Map<String, String> params) throws IOException {

        FileUploadRequest request = FileUploadRequest.builder()
                .ownerId(params.get("ownerId"))
                .ownerType(params.get("ownerType"))
                .isPrimary(Boolean.valueOf(params.get("isPrimary")))
                .displayOrder(Integer.valueOf(params.get("displayOrder")))
                .altText(params.get("altText"))
                .file(file)
                .uploadAt(LocalDateTime.now())
                .uploadBy(Long.valueOf(securityUtils.getCurrentUserId()))
                .build();

        FileInfoDTO fileInfo = fileRepository.store(request);
        var fileMgmt = fileManagementMapper.toFileManagementEntity(fileInfo);
        fileManagementRepository.save(fileMgmt);

        return FileResponse.builder()
                .originalFilename(request.getFile().getOriginalFilename())
                .url(fileInfo.getUrl())
                .build();
    }
}
