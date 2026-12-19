package com.demo.model;
import java.util.Map;
public final class Donor extends Entity {
    public Donor(Map<String,Object> fields){super(fields);}
    public String getFullName(){return text("full_name");}
    public String getUsername(){return text("username");}
    public String getPasswordHash(){return text("password_hash");}
    public String getBloodGroup(){return text("blood_group");}
    public String getCity(){return text("city");}
    public String getDistrict(){return text("district");}
    public boolean isAvailable(){return flag("available");}
    public boolean isEmergencyReady(){return flag("emergency");}
    public boolean isRegistered(){return flag("registered");}
    public boolean isActive(){return flag("active");}
}
