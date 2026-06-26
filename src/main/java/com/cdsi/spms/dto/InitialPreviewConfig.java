package com.cdsi.spms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class InitialPreviewConfig {

	private String type;
	private String filetype;
	private String caption;
	private String downloadUrl;
	private String key;
}
