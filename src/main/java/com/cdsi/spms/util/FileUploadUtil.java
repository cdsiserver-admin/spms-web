package com.cdsi.spms.util;

public class FileUploadUtil {

	public static String getFileLocation(String fileRootDir, String schoolId, String actorType) {
		
		StringBuffer fileNameStr = new StringBuffer();
		
		fileNameStr.append(fileRootDir);
		fileNameStr.append("\\"+schoolId);
		fileNameStr.append("\\"+actorType+"\\");
		
		return fileNameStr.toString();
	}
	
	public static String getFileLocation(String fileRootDir, String schoolId, String actorType, String actorId) {
		
		StringBuffer fileNameStr = new StringBuffer();
		
		fileNameStr.append(fileRootDir);
		fileNameStr.append("\\"+schoolId);
		fileNameStr.append("\\"+actorType);
		fileNameStr.append("\\"+actorId+"\\");
		
		return fileNameStr.toString();
	}
}
