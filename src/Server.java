import java.net.*;
import java.io.*;





public class Server {
  public static void main(String[] args) throws IOException {

	ServerSocket ActionServerSocket = null;
    boolean listening = true;
    String ActionServerName = "WarehouseServer";
    int ActionServerNumber = 4545;
    
    double Apples = 1000;
    double Oranges = 1000;

    //Create the shared object in the global scope...
    
    SharedActionState ourSharedActionStateObject = new SharedActionState(Apples, Oranges);
        
    // Make the server socket

    try {
      ActionServerSocket = new ServerSocket(ActionServerNumber);
    } catch (IOException e) {
      System.err.println("Could not start " + ActionServerName + " specified port.");
      System.exit(-1);
    }
    System.out.println(ActionServerName + " started");

    //Got to do this in the correct order with only four clients!  Can automate this...
    
    while (listening){
      new ActionServerThread(ActionServerSocket.accept(), "ServerThreadCustomerA", ourSharedActionStateObject).start();
      new ActionServerThread(ActionServerSocket.accept(), "ServerThreadCustomerB", ourSharedActionStateObject).start();
      new ActionServerThread(ActionServerSocket.accept(), "ServerThreadSupplier", ourSharedActionStateObject).start();
      System.out.println("New " + ActionServerName + " thread started.");
    }
    ActionServerSocket.close();
  }
}