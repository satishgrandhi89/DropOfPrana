package com.demo.util;
import java.time.*;
import java.util.*;
public final class View {
    private View(){}
    public static final String[] GROUPS={"A+","A-","B+","B-","AB+","AB-","O+","O-"};
    public static String s(Object o){return o==null?"":o.toString();}
    public static String h(Object o){return s(o).replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");}
    public static String label(String field){return switch(field){
        case "dob"->"Date of birth"; case "pin"->"PIN code"; case "contact_consent"->"Consent to share contact"; case "terms_consent"->"Accept terms"; case "donor_id"->"Donor ID"; case "request_id"->"Request ID (optional)"; default->Character.toUpperCase(field.charAt(0))+field.substring(1).replace('_',' ');};}
    public static boolean yes(Object o){return Boolean.TRUE.equals(o)||"1".equals(s(o))||"true".equalsIgnoreCase(s(o));}
    public static String age(Object date){try{return ""+Period.between(LocalDate.parse(s(date)),LocalDate.now()).getYears();}catch(Exception e){return "";}}
    public static String selected(Object a,Object b){return s(a).equals(s(b))?" selected":"";}
}
