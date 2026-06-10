package com.duytranth28_38.ShopApp.dto.response.file;

import org.springframework.core.io.Resource;

public record FileData(String contentType, Resource resource) {
}
