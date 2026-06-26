package com.cdsi.spms.dto;

import org.springframework.core.io.Resource;

import com.cdsi.spms.model.ImageFile;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ImageFileResource {

	private ImageFile imageFile;
	private Resource resource;
}
