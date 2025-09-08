package code.service;

// import java.io.EOFException;
// import java.io.FileInputStream;
// import java.io.FileOutputStream;
// import java.io.IOException;
// import java.io.ObjectInputStream;
// import java.io.ObjectOutputStream;
// import java.io.File;
// import java.util.HashMap;
import java.sql.*;

import java.math.BigDecimal;

import code.function.Utility;
import code.models.Pet;
// import code.models.Dog;
// import code.models.Cat;
import database.ConnectionConfig;
public class PetService {

    // private static final String petFile = "Pet.data";
    // protected static HashMap <Integer, Pet> petMap = new HashMap<>();



    // public static void save(){
    //     try(ObjectOutputStream writeFile = new ObjectOutputStream(new FileOutputStream(petFile))){
    //         for (Pet pet : petMap.values()) {
    //          writeFile.writeObject(pet);   
    //         }
    //     }catch(IOException error){
    //         error.printStackTrace();
    //     }
    // }

    // public static void load(){
    //     Pet pet = new Pet();
    //    try(ObjectInputStream readFile = new ObjectInputStream(new FileInputStream(petFile))){
    //     try{
    //         while(true){
    //         pet = (Pet) readFile.readObject();
    //         petMap.put(pet.getID(),pet);
    //         }
    //     }catch(EOFException error){
    //         }
    //     }catch(IOException | ClassNotFoundException error){
    //         // error.printStackTrace();
    //    }
    // }
    
    public static void add() {        

        try(Connection con = ConnectionConfig.getConnection()){
        PreparedStatement add = 
        con.prepareStatement("insert into pets (pet_age, pet_price, pet_name, pet_gender, pet_specie) values (?, ?, ?, ?, ?);");
        int age = Utility.enterPositiveIntWithPromt("please enter age: ");
        BigDecimal price = Utility.enterPositiveBigDecimalWithPromt("please enter price: ");
        String name = Utility.nextLineWithPromt("please enter name: ");
        String gender = Utility.nextLineWithPromt("please enter gender: ");
        String specie = new String();

        System.out.println("what do you want to operate with ?");
        System.out.println("1 : Dogs");
        System.out.println("2 : Cats"); 
        System.out.println("3 : other animals");
        Utility.makeChoice(1, 3);
        
        boolean isOtherAnimal = Utility.choice == 3;
        boolean isDog = Utility.choice == 1;

        if(isOtherAnimal) {/// if choose create other animal --> set breed and specie 
            specie = Utility.nextLineWithPromt("please enter specie: ");
        }
        else if(isDog) {
            specie = "dog";
        }
        else {
            specie = "cat";
        }

        add.setInt(1 ,age);
        add.setBigDecimal(2 ,price);
        add.setString(3,name);
        add.setString(4,gender);
        add.setString(5, specie);
        add.executeUpdate();
    }catch(SQLException error){
        error.printStackTrace();
        System.out.println("add failed");
        return;
    }
        System.out.println("add successfully");
    }
    
    public static int find(){
        Pet pet = new Pet();
        pet.setID(Utility.enterPositiveIntWithPromt("enter ID to find: "));
        try(Connection con = ConnectionConfig.getConnection()){
            PreparedStatement find = con.prepareStatement("select * from pets where pet_id = ?");
            find.setInt(1, pet.getID());
            ResultSet petFound = find.executeQuery();
            if(petFound.next()){
                pet.setAge( petFound.getInt(2));
                pet.setPrice(petFound.getBigDecimal(3));
                pet.setName(petFound.getString(4));
                pet.setGender(petFound.getString(5));
                pet.setSpecie(petFound.getString(6));

                System.out.println("pet's information");
                pet.display();

            }   
            else {
                System.out.println("no pet found");
                return -1;
            }
        }catch(SQLException error){
            error.printStackTrace();
            return -1;
        }
        return pet.getID();

    }

    public static void remove(){
        int toRemoveID = find();
        if(toRemoveID != -1){
            if(Utility.nextLineWithPromt("enter yes to comfirm , anthing else to cancel : ").toLowerCase().equals("yes")){
                try(Connection con = ConnectionConfig.getConnection()){
                    PreparedStatement remove = con.prepareStatement("delete from pets where pet_id = ?");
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
        Pet pet = new Pet();
        pet.setID(find());
        if( pet.getID() != -1 ){
            try(Connection con = ConnectionConfig.getConnection()){
                String stringGain = new String();
                String [] choice = {"age","price","name","gender","specie"};
                System.out.println("what do want to change ");
                System.out.println("1 age, 2 price, 3 name, 4 gender, 5 specie");
                System.out.println("enter correspond number");
                Utility.makeChoice(1, 6);
                switch (Utility.choice) {
                    case 1:
                        pet.setAge(Utility.enterPositiveIntWithPromt("please enter new Age: "));
                        break;
                    case 2: 
                        pet.setPrice(Utility.enterPositiveBigDecimalWithPromt("please enter new Price: ")); 
                        break;
                    case 3:
                        pet.setName(Utility.nextLineWithPromt("please enter new Name: "));
                        stringGain = pet.getName();
                        break;
                    case 4:
                        pet.setGender(Utility.nextLineWithPromt("please enter new Gender: "));
                        stringGain = pet.getGender();
                        break;
                    case 5:
                        pet.setSpecie(Utility.nextLineWithPromt("please enter new Specie: "));
                        stringGain = pet.getSpecie();
                        break;
                }

                PreparedStatement change =
                con.prepareStatement("update pets set pet_" + choice[Utility.choice - 1] +  "= ? where pet_id = ?");
                if(Utility.choice == 1 ){
                    change.setInt(1, pet.getAge());
                }
                else if(Utility.choice == 2){
                    change.setBigDecimal(1, pet.getPrice());
                }
                else {
                    change.setString(1, stringGain);
                }
                change.setInt(2,pet.getID());
                System.out.println("changed " + change.executeUpdate() +" rows");

            }catch( SQLException error){
                error.printStackTrace();
                System.out.println("change failed");
            }
        }
    }

    public static void viewAll(){
        
        try(Connection con = ConnectionConfig.getConnection()){
            Pet pet = new Pet();
            PreparedStatement getPetTable = con.prepareStatement("select * from pets;");
            ResultSet petTable = getPetTable.executeQuery();
            pet.setID(petTable.getInt(1));
            pet.setAge(petTable.getInt(2));
            pet.setPrice(petTable.getBigDecimal(3));
            pet.setName(petTable.getString(4));
            pet.setGender(petTable.getString(5));
            pet.setSpecie(petTable.getString(6));

            while(petTable.next()){
                pet.display();    
            }
        }catch(SQLException error){
            error.printStackTrace();
        }
    }
}
