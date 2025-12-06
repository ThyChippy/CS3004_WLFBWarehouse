import java.net.*;
import java.io.*;

public class SharedActionState{
	
	private SharedActionState mySharedObj;
	private String myThreadName;
	private double myApples;
	private double myOranges;
	private boolean accessing=false; // true a thread has a lock, false otherwise
	private int threadsWaiting=0; // number of waiting writers
	
	//method to help extract number of apples or oranges from input
	private double extractNumber(String GivenInput) {
		try {
			int startInd = GivenInput.indexOf("(");
			int endInd = GivenInput.indexOf(")");
			if (startInd != -1 && endInd != -1  && endInd > startInd) {
				return Double.parseDouble(GivenInput.substring(startInd+1, endInd));
			}
		} catch (Exception e) {
			return -1;
		}
		return -1;
	}

// Constructor	
	
	SharedActionState(double Apples, double Oranges) {
		myApples = Apples;
		myOranges = Oranges;
	}

//Attempt to aquire a lock
	
	  public synchronized void acquireLock() throws InterruptedException{
	        Thread me = Thread.currentThread(); // get a ref to the current thread
	        System.out.println(me.getName()+" is attempting to acquire a lock!");	
	        ++threadsWaiting;
		    while (accessing) {  // while someone else is accessing or threadsWaiting > 0
		      System.out.println(me.getName()+" waiting to get a lock as someone else is accessing...");
		      //wait for the lock to be released - see releaseLock() below
		      wait();
		    }
		    // nobody has got a lock so get one
		    --threadsWaiting;
		    accessing = true;
		    System.out.println(me.getName()+" got a lock!"); 
		  }

		  // Releases a lock to when a thread is finished
		  
		  public synchronized void releaseLock() {
			  //release the lock and tell everyone
		      accessing = false;
		      notifyAll();
		      Thread me = Thread.currentThread(); // get a ref to the current thread
		      System.out.println(me.getName()+" released a lock!");
		  }
	
	
    /* The processInput method */

	public synchronized String processInput(String myThreadName, String theInput) {
    		System.out.println(myThreadName + " received "+ theInput);
    		String theOutput = null;
    		
    		//Client type booleans to help determine which thread interacting with
    		boolean isCustomerA = myThreadName.equals("ServerThreadCustomerA");
    		boolean isCustomerB = myThreadName.equals("ServerThreadCustomerB");
    		boolean isSupplier = myThreadName.equals("ServerThreadSupplier");
    		
    		//Help to get number and check proper input
    		String GivenInput = theInput.toLowerCase().trim();
    		

    		
    		// Check what the client said
    		
    		//Let clients check the stock (both customer and supplier)
    		if (GivenInput.contains("check stock")) {
    			//Show stock of apples and oranges
    			System.out.println(myThreadName + "checked stock");
    			theOutput = "Current stock | Apples : " + myApples + "   Oranges : " + myOranges;
    		}
    		
    		//SUPPLIER ONLY ACTIONS
    		else if (GivenInput.contains("add apples") && isSupplier) {
    			double num = extractNumber(GivenInput);
    			if (num >= 0) {
    				myApples = myApples + num;
    				theOutput = "Add apples completed. Current apples in stock now " + myApples;
    			} else {
    				theOutput = "Error encounter. Invalid number specified.";
    			}
    		}
    		else if (GivenInput.contains("add oranges") && isSupplier) {
        		double num = extractNumber(GivenInput);
        		if (num >= 0) {
        			myOranges = myOranges + num;
        			theOutput = "Add oranges completed. Current oranges in stock now " + myOranges;
        		} else {
        			theOutput = "Error encounter. Invalid number specified.";
        		}
    		}
    		
    		//CUSTOMER ONLY ACTIONS
    		else if (GivenInput.contains("buy apples") && (isCustomerA || isCustomerB)) {
    			double num = extractNumber(GivenInput);
    			if (num >= 0 && num <= myApples) {
    				myApples = myApples - num;
    				theOutput = String.format("Buy apples completed. ", myThreadName, " bought ", num, " apples.");
    			} else {
    				theOutput = "Error : Invalid number specified.";
    			}
    		}
    		else if (GivenInput.contains("buy oranges") && (isCustomerA || isCustomerB)) {
    			double num = extractNumber(GivenInput);
    			if (num >= 0 && num <= myOranges) {
    				myOranges = myOranges - num;
    				theOutput = String.format("Buy oranges completed. ", myThreadName, " bought ", num, " oranges.");
    			} else {
    				theOutput = "Error : Invalid number specified.";
    			}
    		}
    		
    		//UNKNOWN INPUTS 
    		else {
    			if (isSupplier) {
    				theOutput = "Error: Supplier can only use: check stock, add apples(number), add oranges(number)";
    			} else if (isCustomerA || isCustomerB) {
    				theOutput = "Error: Customer can only use: check stock, buy apples(number), buy oranges(number)";
    			} else {
    				theOutput = "Error: Unknown client type - " + myThreadName;
    			}
    		}
    		
     		//Return the output message to the ActionServer
    		System.out.println(theOutput);
    		return theOutput;
    	}	
}

