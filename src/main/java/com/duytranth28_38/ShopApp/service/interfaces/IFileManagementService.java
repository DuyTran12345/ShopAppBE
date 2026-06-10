package com.duytranth28_38.ShopApp.service.interfaces;

import com.duytranth28_38.ShopApp.dto.response.file.FileData;
import com.duytranth28_38.ShopApp.dto.response.file.FileResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface IFileManagementService {
    FileResponse uploadFile(MultipartFile file ,Map<String, String> params) throws IOException;

    List<FileResponse> uploadMultipleFiles(MultipartFile[] files, List<Map<String, String>> metadata)
            throws IOException;

    FileData download(String fileName) throws IOException;

    void deleteFile(String id);

    void deleteAllFiles();

    void deleteFiles(String[] ids);
}
