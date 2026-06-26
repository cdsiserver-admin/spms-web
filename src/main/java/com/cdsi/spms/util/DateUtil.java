package com.cdsi.spms.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class DateUtil {

	public static final String SYSTEM_DATE_TIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";
	public static final String DATE_FORMAT = "yyyy-MM-dd";
	public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
	public static final String TIME_FORMAT = "HH:mm:ss";
	
	public static String formatDate(LocalDateTime inputDateTime) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_FORMAT);
		return inputDateTime.format(formatter);
	}
	
	public static String formatDateTime(LocalDateTime inputDateTime) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);
		return inputDateTime.format(formatter);
	}
	
	public static String formatTime(LocalDateTime inputDateTime) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);
		return inputDateTime.format(formatter);
	}
	
	
	public static String getDateMinusMonths(int monthsToMinus, LocalDateTime pivotDateTime) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_FORMAT);
		LocalDateTime returnDate = pivotDateTime.minusMonths(monthsToMinus);
		return returnDate.format(formatter);
	}
	
	public static String getDatePlusMonths(int monthsToAdd, LocalDateTime pivotDateTime) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_FORMAT);
		LocalDateTime returnDate = pivotDateTime.plusMonths(monthsToAdd);
		return returnDate.format(formatter);
	}
	
	//methods below are the current date plus/minus specific days
	public static String getCurrentDateMinusMonths(int monthsToMinus) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_FORMAT);
		LocalDateTime returnDate = LocalDateTime.now().minusMonths(monthsToMinus);
		return returnDate.format(formatter);
	}
	
	public static String getCurrentDatePlusMonths(int monthsToAdd) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_FORMAT);
		LocalDateTime returnDate = LocalDateTime.now().plusMonths(monthsToAdd);
		return returnDate.format(formatter);
	}

	/**
	 *
	 * @param inputDateString @paramType String
	 * @param pivotDate @paramType LocalDateTime
	 * @return
	 */
	public static boolean isDateBefore(String inputDateString, LocalDate pivotDate){
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);
		return LocalDate.parse(inputDateString, formatter).isBefore(pivotDate);
	}

	/**
	 *
	 * @param inputDateTimeString @paramType String
	 * @param pivotDateTimeString @paramType String
	 * @return
	 */
	public static boolean isDateBefore(String inputDateTimeString, String pivotDateTimeString){
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);
		return LocalDateTime.parse(inputDateTimeString, formatter)
				.isBefore(LocalDateTime.parse(pivotDateTimeString, formatter));
	}

	/**
	 *
	 * @param inputDateTimeString @paramType String
	 * @param pivotDateTimeString @paramType String
	 * @return
	 */
	public static boolean isDateEqual(String inputDateTimeString, String pivotDateTimeString){
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);
		return LocalDateTime.parse(inputDateTimeString, formatter)
				.isEqual(LocalDateTime.parse(pivotDateTimeString, formatter));
	}

	/**
	 *
	 * @param inputDateTime @paramType String
	 * @return
	 */
	public static boolean isDatePast(String inputDateTime){
		return isDateBefore(inputDateTime, LocalDate.now());
	}

	/**
	 *
	 * @param inputDateTimeString @paramType String
	 * @param pivotDateTime @paramType LocalDateTime
	 * @return
	 */
	public static boolean isDateTimeBefore(String inputDateTimeString, LocalDateTime pivotDateTime){
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);
		return LocalDateTime.parse(inputDateTimeString, formatter).isBefore(pivotDateTime);
	}

	/**
	 *
	 * @param inputDateTime @paramType String
	 * @param pivotDateTime @paramType String
	 * @return
	 */
	public static boolean isDateTimeBefore(String inputDateTime, String pivotDateTime){
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);
		return LocalDateTime.parse(inputDateTime, formatter).isBefore(LocalDateTime.parse(pivotDateTime, formatter));
	}

	/**
	 *
	 * @param inputDateTime @paramType String
	 * @param pivotDateTime @paramType String
	 * @return
	 */
	public static boolean isDateTimeEqual(String inputDateTime, String pivotDateTime){
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);
		return LocalDateTime.parse(inputDateTime, formatter).isEqual(LocalDateTime.parse(pivotDateTime, formatter));
	}

	/**
	 *
	 * @param inputDateTime @paramType String
	 * @return
	 */
	public static boolean isDateTimePast(String inputDateTime){
		return isDateTimeBefore(inputDateTime, LocalDateTime.now());
	}

	/**
	 *
	 * @param inputStartDate @paramType String
	 * @return
	 */
	public static String toStartDateTimeString(String inputStartDate){
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_FORMAT);
		return formatDateTime( LocalDate.parse(inputStartDate, formatter).atTime(LocalTime.MIN) );
	}

	/**
	 *
	 * @param inputEndDate @paramType String
	 * @return
	 */
	public static String toEndDateTimeString(String inputEndDate){
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_FORMAT);
		return formatDateTime( LocalDate.parse(inputEndDate, formatter).atTime(LocalTime.MAX) );
	}

	/**
	 *
	 * @param inputDateTime @paramType String
	 * @return
	 */
	public static String toDateString(String inputDateTime){
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);
		return formatDate( LocalDateTime.parse(inputDateTime, formatter) );
	}

}
