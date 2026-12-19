package com.demo.model;
import java.util.Map;
public final class BloodRequest extends Entity {
    public BloodRequest(Map<String,Object> fields){super(fields);}
    public String getBloodGroup(){return text("blood_group");}
    public long getUnits(){return number("units");}
    public String getStatus(){return text("status");}
    public String getHospital(){return text("hospital");}
}
