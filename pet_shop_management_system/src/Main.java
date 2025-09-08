
import code.function.*;
// import code.service.CustomerService;
// import code.service.PetService;
// import code.service.TransactionService;
public class Main {
    public static void main(String[] args) throws Exception { /// throw all kind of exceptions 
        boolean running = true;
        while(running){
            Screen.managementScreen();
            switch (Utility.choice) {
                case 1:
                    Screen.inPetScreen();
                    break;
                case 2:
                    Screen.inCustomerScreen();
                    break;
                case 3:
                    Screen.inTransactionScreen();
                    break;
            }
            String stop = Utility.nextLineWithPromt("enter 1 to stop the program ");
            running =  !stop.equals("1") ;
        } 
    } 
}
