package com.demo.model;
import java.util.Map;
public final class DonorResponse extends Entity {
    public DonorResponse(Map<String,Object> fields){super(fields);}
    public long getDonorId(){return number("donor_id");}
    public String getResponse(){return text("response");}
}
