package com.demo.model;
import java.util.Map;
public final class Donation extends Entity {
    public Donation(Map<String,Object> fields){super(fields);}
    public long getDonorId(){return number("donor_id");}
    public String getStatus(){return text("status");}
    public String getDonationDate(){return text("donation_date");}
}
