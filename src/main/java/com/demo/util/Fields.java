package com.demo.util;
import java.util.*;
public final class Fields {
    public record Field(String name,String label,String type,boolean required,String... options){}
    private static Field f(String n,String l,String t,boolean r,String... opts){return new Field(n,l,t,r,opts);}
    public static final Field[] DONOR={
      f("full_name","Full name","text",true),f("dob","Date of birth","date",true),f("gender","Gender","select",true,"Female","Male","Other","Prefer not to say"),
      f("blood_group","Blood group","select",true,View.GROUPS),f("mobile","Mobile number","tel",true),f("alternate_mobile","Alternate mobile (optional)","tel",false),f("email","Email address","email",true),
      f("address","House / street","text",true),f("city","City","text",true),f("district","District","text",true),f("state","State","text",true),f("pin","PIN code","text",true),
      f("weight","Weight (kg, optional)","decimal",false),f("previous_donation","Donated before?","checkbox",false),f("last_donation","Last donation date (if applicable)","date",false),
      f("available","Available for donation","checkbox",false),f("emergency","Willing to receive emergency requests","checkbox",false),
      f("contact_consent","I agree to share my contact with administrators for donation coordination","checkbox",false),
      f("terms_consent","I accept the demo terms and privacy notice","checkbox",true),
      f("username","Username","text",true)};
    // Account credentials are collected before login; profile details are collected afterwards.
    public static final Field[] ACCOUNT=Arrays.stream(DONOR)
        .filter(f->Set.of("username","email","mobile","terms_consent").contains(f.name())).toArray(Field[]::new);
    public static final Field[] DONOR_REGISTRATION=Arrays.stream(DONOR)
        .filter(f->!Set.of("username","email","mobile").contains(f.name())).toArray(Field[]::new);
    public static final Field[] REQUEST={
      f("requester_name","Requester name","text",true),f("contact","Contact number","tel",true),f("blood_group","Blood group","select",true,View.GROUPS),f("units","Units requested","number",true),
      f("hospital","Hospital name","text",true),f("city","City","text",true),f("district","District","text",true),f("state","State","text",true),f("pin","PIN code","text",true),
      f("needed_date","Required by","date",true),f("urgency","Priority","select",true,"Normal","Emergency"),f("contact_consent","Allow contact sharing with donors who accept this request","checkbox",false)};
    // A separate, explicit opt-in for displaying a mobile number to any visitor.
    public static final Field[] PUBLIC_REQUEST=extend(REQUEST,
      f("public_contact_consent","I consent to show my mobile number publicly on this open blood request for up to 7 days, even to visitors who are not logged in. (Optional)","checkbox",false));
    public static final Field[] DONATION={
      f("donor_id","Donor ID","number",true),f("request_id","Request ID (optional)","number",false),f("donation_date","Donation date","date",true),f("location","Donation location","text",true),f("units","Units","number",true),f("status","Status","select",true,"Pending","Completed","Cancelled")};
    public static Field[] fields(String table,boolean admin){
        return switch(table){
            case "donors"->admin?extend(DONOR,f("active","Active account","checkbox",false)):DONOR;
            case "blood_requests"->admin?extend(REQUEST,f("status","Status","select",true,"Open","Fulfilled","Closed")):REQUEST;
            case "donations"->DONATION;default->throw new IllegalArgumentException("Unknown section");};
    }
    private static Field[] extend(Field[] initial,Field... extra){Field[] result=Arrays.copyOf(initial,initial.length+extra.length);System.arraycopy(extra,0,result,initial.length,extra.length);return result;}
}
