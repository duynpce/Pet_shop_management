package code.service;

// import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


import code.function.Utility;
import database.ConnectionConfig;
import code.customer.Customer;
import code.customer.Transaction;

// import java.io.EOFException;
// import java.io.File;
// import java.io.FileInputStream;
// import java.io.FileOutputStream;
// import java.io.IOException;
// import java.io.ObjectInputStream;
// import java.io.ObjectOutputStream;
// import java.util.HashMap;

// import code.customer.Customer;
// import code.function.Utility;

public class CustomerService  {
    // private static final String customerFile = "Customer.data";
    // protected static HashMap <Integer, Customer> customerMap = new HashMap<>();

    // public static void save(){
    //     try(ObjectOutputStream writeFile = new ObjectOutputStream(new FileOutputStream(customerFile))){
    //         for (Customer customer : customerMap.values()) {
    //          writeFile.writeObject(customer);   
    //         }
    //     }catch(IOException error){
    //         error.printStackTrace();
    //     }
    // }

    // public static void load(){
    //     Customer customer = new Customer();
    //    try(ObjectInputStream readFile = new ObjectInputStream(new FileInputStream(customerFile))){
    //     try{
    //         while(true){
    //         customer = (Customer) readFile.readObject();
    //         customerMap.put(customer.getID(),customer);
    //         }
    //     }catch(EOFException error){
    //         }
    //     }catch(IOException | ClassNotFoundException error){
    //         // error.printStackTrace();
    //    }
    // }

    public static void add(){
        Customer customer = new Customer();
      try(Connection con = ConnectionConfig.getConnection()){
        PreparedStatement add = 
        con.prepareStatement("insert into customers (customer_age,customer_name, customer_gender) values (?, ?, ?);");
        customer.setAge(Utility.enterPositiveIntWithPromt("please enter age: "));
        customer.setName(Utility.nextLineWithPromt("please enter name: "));
        customer.setGender(Utility.nextLineWithPromt("please enter gender: "));

        add.setInt(1 ,customer.getAge());
        add.setString(2,customer.getName());
        add.setString(3,customer.getGender());
        add.executeUpdate();
    }catch(SQLException error){
        error.printStackTrace();
        System.out.println("add failed");
        return;
    }
        System.out.println("add successfully");
    }

   public static int find(){
        Customer customer = new Customer();
        try(Connection con = ConnectionConfig.getConnection()){
            customer.setID(Utility.enterPositiveIntWithPromt("enter ID to find: "));
            PreparedStatement find = con.prepareStatement("select * from customers where customer_id = ?");
            find.setInt(1, customer.getID());
            ResultSet customerFound = find.executeQuery();

            if(customerFound.next()){
                customer.setAge(customerFound.getInt(2));
                customer.setName(customerFound.getString(3));
                customer.setGender(customerFound.getString(4));
                System.out.println("customer's information");
               customer.display();
            }   
            else {
                System.out.println("no customer found");
                return -1;
            }
        }catch(SQLException error){
            error.printStackTrace();
            return -1;
        }
        return customer.getID();

    }

    
    public static void remove(){
        int toRemoveID = find();
        if(toRemoveID != -1){
            if(Utility.nextLineWithPromt("enter yes to comfirm , anthing else to cancel : ").toLowerCase().equals("yes")){
                try(Connection con = ConnectionConfig.getConnection()){
                    PreparedStatement remove = con.prepareStatement("delete from customers where customer_id = ?");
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
        Customer customer = new Customer();
        customer.setID(find());
        if(customer.getID() != -1){
            try(Connection con = ConnectionConfig.getConnection()){
                String stringGain = new String();
                String [] choice = {"age","name","gender"};
                System.out.println("what do want to change ");
                System.out.println("1 age,  2 name, 3 gender");
                System.out.println("enter correspond number");
                Utility.makeChoice(1, 3);
                switch (Utility.choice) {
                    case 1:
                        customer.setAge(Utility.enterPositiveIntWithPromt("please enter new Age: "));
                        break;
                    case 2:
                        customer.setName(Utility.nextLineWithPromt("please enter new Name: "));
                        stringGain = customer.getName();
                        break;
                    case 3:
                        customer.setGender(Utility.nextLineWithPromt("please enter new Gender: ")); 
                        stringGain = customer.getGender();
                        break;
                }

                PreparedStatement change =
                con.prepareStatement("update customers set customer_" + choice[Utility.choice - 1] +  "= ? where customer_id = ?");
                if(Utility.choice == 1 ){
                    change.setInt(1, customer.getAge());
                }
                else {
                    change.setString(1, stringGain);
                }
                change.setInt(2,customer.getID());
                System.out.println("changed " + change.executeUpdate() +" rows");

            }catch( SQLException error){
                error.printStackTrace();
                System.out.println("change failed");
            }
        }
    }

    public static void viewAllProfile(){
        
        try(Connection con = ConnectionConfig.getConnection()){
            PreparedStatement getCustomerTable = con.prepareStatement("select * from customers;");
            ResultSet customerTable = getCustomerTable.executeQuery();
            Customer customer = new Customer();
            customer.setID(customerTable.getInt(1));
            customer.setAge(customerTable.getInt(2));
            customer.setName(customerTable.getString(3));
            customer.setGender(customerTable.getString(4));
            while(customerTable.next()){
                customer.display();
                
            }
        }catch(SQLException error){
            error.printStackTrace();
        }
    }

    public static void viewCustomerTransaction(){
        int customerID = find();

        if(customerID != -1){
        try(Connection con = ConnectionConfig.getConnection()){
            Transaction transaction = new Transaction();
            PreparedStatement viewTransactionHistory = con.prepareStatement("select * from transactions where customer_id = ?");
            viewTransactionHistory.setInt(1, customerID);
            ResultSet transactionHistoryTable = viewTransactionHistory.executeQuery();

            while(transactionHistoryTable.next()){
                transaction.setID(transactionHistoryTable.getInt(1));
                transaction.setValue(transactionHistoryTable.getBigDecimal(2));
                transaction.setTime(transactionHistoryTable.getTimestamp(3));
                transaction.setPetID(transactionHistoryTable.getInt(4));
                transaction.setCustomerID(transactionHistoryTable.getInt(5));

                transaction.display();
                
            }
        }catch(SQLException error){
            error.printStackTrace();
        }
    }
}
}
