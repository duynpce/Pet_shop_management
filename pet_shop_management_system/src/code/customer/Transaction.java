package code.customer;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
public class Transaction implements Serializable{
    private int ID;
    private BigDecimal value;
    private Timestamp time;
    private int petID;
    private int customerID;

    public Transaction(){}
    public Transaction(int ID, BigDecimal value, Timestamp time){
        this.ID = ID;
        this.value = value;
        this.time = time;
    }

    
    public int getID(){ return ID; }
    public void setID(int ID){ this.ID = ID; }

    public BigDecimal getValue(){ return value; }
    public void setValue(BigDecimal value){ this.value = value; }

    public Timestamp getTime(){ return time; }
    public void setTime(Timestamp time){ this.time = time; }

    public int getPetID(){ return petID;}
    public void setPetID(int petID) { this.petID = petID; }

    public int getCustomerID(){ return customerID;}
    public void setCustomerID(int customerID) { this.customerID = customerID; }
    

    public void display(){
        System.out.println("transaction ID: " + ID);
        System.out.println("value: " + value);
        System.out.println("time: " + time);
        System.out.println("pet's ID: " + petID);
        System.out.println("custoemr's ID: " + customerID);
        System.out.println();
    }
    
     public void display(boolean notWithID){
        System.out.println("value: " + value);
        System.out.println("time: " + time);
        System.out.println("pet's ID: " + petID);
        System.out.println("custoemr's ID: " + customerID);
    }
}
