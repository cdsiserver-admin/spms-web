package com.cdsi.spms.util;

public class CoreUtil {

	public static boolean isEmpty(String str) {
		if (str == null) {
			return true;
		} else {
			return str.isEmpty() ? true : false;
		}
	}
}
