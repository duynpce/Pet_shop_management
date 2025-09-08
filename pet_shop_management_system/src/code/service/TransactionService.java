package code.service;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;

import code.customer.Transaction;
import code.function.Utility;
import database.ConnectionConfig;

public class TransactionService {
    
 
    // public static void save(){
    //     try(ObjectOutputStream writeFile = new ObjectOutputStream(new FileOutputStream(transactionFile))){
    //         for (Transaction transaction : transactionMap.values()) {
    //          writeFile.writeObject(transaction);   
    //         }
    //     }catch(IOException error){
    //         error.printStackTrace();
    //     }
    // }

    // public static void load(){
    //     Transaction transaction = new Transaction();
    //    try(ObjectInputStream readFile = new ObjectInputStream(new FileInputStream(transactionFile))){
    //     try{
    //         while(true){
    //         transaction = (Transaction) readFile.readObject();
    //         transactionMap.put(transaction.getID(),transaction);
    //         }
    //     }catch(EOFException error){
    //         }
    //     }catch(IOException | ClassNotFoundException error){
    //         // error.printStackTrace();
    //    }
    //    IDcount = transactionMap.size();
    // }

    public static void make(){
        Transaction transaction = new Transaction();
        
        System.out.println("enter pet's ID");
        transaction.setPetID (PetService.find());
        if(transaction.getPetID()  == -1) return ;

        System.out.println("enter customer's ID");
        transaction.setCustomerID(CustomerService.find());
        if(transaction.getCustomerID() == -1 ) return;

        try(Connection con = ConnectionConfig.getConnection()){
            CallableStatement getPrice = con.prepareCall("{? = call get_price(?)}");
            getPrice.registerOutParameter(1, Types.DECIMAL);
            getPrice.setInt(2,transaction.getPetID());
            getPrice.execute();

            transaction.setValue(getPrice.getBigDecimal(1));
            transaction.setTime(new Timestamp(System.currentTimeMillis()));
            transaction.display(true);

            if(Utility.nextLineWithPromt("enter yes to comfirm , anthing else to cancel : ").toLowerCase().equals("yes")){
                PreparedStatement make  =
                con.prepareStatement("insert into transactions(transaction_value , transaction_time, pet_id, customer_id) values (? ,? ,?, ?)");
                make.setBigDecimal(1, transaction.getValue());
                make.setTimestamp(2, transaction.getTime());
                make.setInt(3, transaction.getPetID());
                make.setInt(4, transaction.getCustomerID());
                int rows = make.executeUpdate();
                System.out.println("change " + rows + "rows");
            }
            else {
                System.out.println("canceled");
                return;
            }
        }catch(SQLException error){
            error.printStackTrace();
            System.out.println("make transaction failed");
            return;
        }

    }

    
    public static int find(){
        Transaction transaction = new Transaction();
         try(Connection con = ConnectionConfig.getConnection()){
            transaction.setID(Utility.enterPositiveIntWithPromt("enter ID to find: "));
            PreparedStatement find = con.prepareStatement("select * from transactions where transaction_id = ?");
            find.setInt(1, transaction.getID());
            ResultSet transactionFound = find.executeQuery();

            if(transactionFound.next()){
                transaction.setID(transactionFound.getInt(1));
                transaction.setValue(transactionFound.getBigDecimal(2));
                transaction.setTime(transactionFound.getTimestamp(3));
                transaction.setPetID(transactionFound.getInt(4));
                transaction.setCustomerID(transactionFound.getInt(5));

                System.out.println("transaction's information");
                transaction.display();
            }   
            else {
                System.out.println("no transaction found");
                return -1;
            }
        }catch(SQLException error){
            error.printStackTrace();
            return -1;
        }
        return transaction.getID();

    }

     public static void remove(){
        int toRemoveID = find();
        if(toRemoveID != -1){
            if(Utility.nextLineWithPromt("enter yes to comfirm , anthing else to cancel : ").toLowerCase().equals("yes")){
                try(Connection con = ConnectionConfig.getConnection()){
                    PreparedStatement remove = con.prepareStatement("delete from transactions where transaction_id = ?");
                    remove.setInt(1, toRemoveID);
                    System.out.println("removed " + remove.executeUpdate() + " row");
                }catch(SQLException error){
                    error.printStackTrace();
                    System.err.println("remove failed");
                }
            }
            else {
                System.out.println("canceled");
            }
        }       
    }

    public static void change(){
        Transaction transaction = new Transaction();
        transaction.setID(find());
        if(transaction.getID() != -1){
            try(Connection con = ConnectionConfig.getConnection()){
                int Intgain = 0;
                String [] choice = {"value" ,"pet_id","customer_id"};
                System.out.println("what do want to change ");
                System.out.println("1 value, 2 pet's ID, 3 customer's ID");
                System.out.println("enter correspond number");
                Utility.makeChoice(1, 4);
                switch (Utility.choice) {
                    case 1:
                        transaction.setValue(Utility.enterPositiveBigDecimalWithPromt("please enter new value: "));
                        break;
                    case 2:
                        transaction.setPetID(Utility.enterPositiveIntWithPromt("please enter new pet's ID: "));
                        Intgain = transaction.getPetID(); 
                        break;
                    case 3: 
                        transaction.setCustomerID(Utility.enterPositiveIntWithPromt("please enter new customer's ID: ")); 
                        Intgain = transaction.getCustomerID();
                        break;
                }

                PreparedStatement change =
                con.prepareStatement("update transactions set transaction_" + choice[Utility.choice - 1] +  "= ? where transaction_id = ?");
                if(Utility.choice == 1 ){
                    change.setBigDecimal(1, transaction.getValue());
                }
                else {
                    change.setInt(1,Intgain);
                }
                change.setInt(2,transaction.getID());
                System.out.println("changed " + change.executeUpdate() +" rows");

            }catch( SQLException error){
                error.printStackTrace();
                System.out.println("change failed");
            }
        }
    }
}
