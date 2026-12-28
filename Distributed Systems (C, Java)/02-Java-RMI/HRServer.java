import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;

public class HRServer {

    public HRServer() {
        try {
            //Create the remote object and bind it in the RMI registry
            HRInterface h = new HRImpl();
            Naming.rebind("//localhost/HotelReservation", h);
            System.out.println("HotelReservation bound in registry");
        }
        catch(Exception e) {
            System.out.println("Trouble: " + e);
        }
    }

    public static void main(String args[]) {
        System.out.println("RMI server started");

        try {
            //Start a registry on the default RMI port
            LocateRegistry.createRegistry(1099);
            System.out.println("java RMI registry created.");
        }
        catch(RemoteException e) {
            System.out.println("java RMI registry already exists.");
        }

        new HRServer();
    }
}
