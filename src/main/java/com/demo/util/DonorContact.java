package com.demo.util;

import java.util.Locale;

/** Shared canonical format for a donor's unique email and primary mobile number. */
public final class DonorContact {
    private DonorContact(){}
    public static String email(String input){
        String value=input.trim().toLowerCase(Locale.ROOT);
        if(value.length()>160||!value.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))
            throw new IllegalArgumentException("Enter a valid email address.");
        return value;
    }
    public static String mobile(String input){
        if(!input.trim().matches("\\+?[0-9 ()-]+"))
            throw new IllegalArgumentException("Enter a valid mobile number.");
        String digits=input.replaceAll("[^0-9]","");
        // Local and international spellings of the same Indian number.
        if(digits.length()==14&&digits.startsWith("0091"))digits=digits.substring(4);
        else if(digits.length()==12&&digits.startsWith("91"))digits=digits.substring(2);
        else if(digits.length()==11&&digits.startsWith("0"))digits=digits.substring(1);
        if(!digits.matches("[0-9]{7,15}"))
            throw new IllegalArgumentException("Enter a valid mobile number (7 to 15 digits).");
        return digits;
    }
}
