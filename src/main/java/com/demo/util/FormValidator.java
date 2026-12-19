package com.demo.util;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.*;
public final class FormValidator {
    private FormValidator(){}
    public static String param(HttpServletRequest request,String key){return Optional.ofNullable(request.getParameter(key)).orElse("").trim();}
    public static Map<String,Object> values(HttpServletRequest r,Fields.Field[] fields){
        Map<String,Object> out=new LinkedHashMap<>();
        for(Fields.Field f:fields){
            String val=param(r,f.name());
            if(f.type().equals("checkbox")){
                boolean yes=val.equals("1");if(f.required()&&!yes)throw new IllegalArgumentException(f.label()+" is required.");out.put(f.name(),yes);continue;
            }
            if(val.isEmpty()){if(f.required())throw new IllegalArgumentException(f.label()+" is required.");out.put(f.name(),null);continue;}
            if(val.length()>250)throw new IllegalArgumentException(f.label()+" is too long.");
            Object v=val;
            switch(f.type()){
                case "select"->{if(!Arrays.asList(f.options()).contains(val))throw new IllegalArgumentException("Invalid "+f.label());}
                case "date"->{LocalDate date; try {date=LocalDate.parse(val);}catch(java.time.format.DateTimeParseException e){throw new IllegalArgumentException("Enter a valid date.");}if(Set.of("dob","last_donation").contains(f.name())&&date.isAfter(LocalDate.now()))throw new IllegalArgumentException(f.label()+" cannot be in the future.");v=java.sql.Date.valueOf(date);}
                case "email"->{if(!val.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))throw new IllegalArgumentException("Invalid email.");}
                case "tel"->{if(!val.matches("[0-9+ ()-]{7,20}"))throw new IllegalArgumentException("Invalid phone number.");}
                case "number"->{int n=Integer.parseInt(val);if(n<0||(Set.of("units","donor_id","request_id").contains(f.name())&&n==0))throw new IllegalArgumentException(f.label()+" must be positive.");v=n;}
                case "decimal"->{java.math.BigDecimal n=new java.math.BigDecimal(val);if(n.signum()<=0)throw new IllegalArgumentException("Enter a positive weight.");v=n;}
            }
            if(f.name().equals("pin")&&!val.matches("[0-9]{6}"))throw new IllegalArgumentException("PIN code must have six digits.");
            out.put(f.name(),v);
        }
        return out;
    }
    public static String newPassword(HttpServletRequest r){
        String pw=param(r,"password");if(pw.length()<8||pw.length()>128)throw new IllegalArgumentException("Password must contain 8–128 characters.");
        if(!pw.equals(param(r,"confirm_password")))throw new IllegalArgumentException("Passwords do not match.");
        return Passwords.hash(pw);
    }
}
