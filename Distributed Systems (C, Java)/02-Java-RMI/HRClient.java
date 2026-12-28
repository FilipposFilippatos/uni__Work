import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.rmi.Naming;
import java.rmi.RemoteException;
import java.net.MalformedURLException;
import java.rmi.NotBoundException;
import java.rmi.server.UnicastRemoteObject;

public class HRClient extends UnicastRemoteObject implements ClientCallback {

    public HRClient() throws RemoteException {
        super();
    }

    //Callback method. The server calls this when a cancellation happens.
    public void notifyMe(String message)
        throws RemoteException {
        System.out.println();
        System.out.println("Notification from hotel:");
        System.out.println(message);
    }

    public static void main(String[] args) {
        try {
            // Check command line arguments and call the correct remote method.
            if((args.length == 2) && args[0].equals("list")) {
                HRInterface hotel = (HRInterface)Naming.lookup(getUrl(args[1]));
                System.out.println(hotel.list());
            }
            else if((args.length >= 5) && args[0].equals("book")) {
                HRInterface hotel = (HRInterface)Naming.lookup(getUrl(args[1]));
                String type = args[2].toUpperCase();
                int number = Integer.parseInt(args[3]);
                String name = getName(args, 4);

                String answer = hotel.book(type, number, name);
                handleBookAnswer(hotel, answer, type, name);
            }
            else if((args.length == 2) && args[0].equals("guests")) {
                HRInterface hotel = (HRInterface)Naming.lookup(getUrl(args[1]));
                System.out.println(hotel.guests());
            }
            else if((args.length >= 5) && args[0].equals("cancel")) {
                HRInterface hotel = (HRInterface)Naming.lookup(getUrl(args[1]));
                String type = args[2].toUpperCase();
                int number = Integer.parseInt(args[3]);
                String name = getName(args, 4);

                System.out.println(hotel.cancel(type, number, name));
            }
            else {
                printUsage();
            }
        }
        catch(MalformedURLException murle) {
            System.out.println();
            System.out.println("MalformedURLException");
            System.out.println(murle);
        }
        catch(RemoteException re) {
            System.out.println();
            System.out.println("RemoteException");
            System.out.println(re);
        }
        catch(NotBoundException nbe) {
            System.out.println();
            System.out.println("NotBoundException");
            System.out.println(nbe);
        }
        catch(NumberFormatException nfe) {
            System.out.println("Number must be an integer.");
        }
        catch(Exception e) {
            System.out.println("Exception in HRClient: " + e);
        }
    }

    //Builds the RMI url from a simple hostname like "localhost".
    private static String getUrl(String host) {
        if(host.startsWith("rmi://") || host.startsWith("//"))
            return host;
        return "//" + host + "/HotelReservation";
    }

    //Joins the last arguments, so names with spaces can also be used.
    private static String getName(String args[], int start) {
        String name = args[start];
        for(int i=start+1; i<args.length; i++)
            name += " " + args[i];
        return name;
    }

    private static void handleBookAnswer(HRInterface hotel, String answer,
                                         String type, String name)
        throws Exception {

        //The server puts a small prefix in the answer so the client knows what to do.
        if(answer.startsWith("OK|")) {
            System.out.println(answer.substring(3));
        }
        else if(answer.startsWith("PARTIAL|")) {
            String tmp[] = answer.split("\\|", 3);
            int available = Integer.parseInt(tmp[1]);
            System.out.println(tmp[2]);

            BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
            System.out.print("Do you want to book only these rooms? (yes/no): ");
            String reply = br.readLine();
            if(reply != null)
                reply = reply.trim();

            //If the user agrees, try again with the available number of rooms.
            if(reply != null && (reply.equalsIgnoreCase("yes") || reply.equalsIgnoreCase("y"))) {
                String secondAnswer = hotel.book(type, available, name);
                handleBookAnswer(hotel, secondAnswer, type, name);
            }
            else {
                askForNotification(hotel, type);
            }
        }
        else if(answer.startsWith("FAIL|")) {
            System.out.println(answer.substring(5));
            askForNotification(hotel, type);
        }
        else {
            System.out.println(answer);
        }
    }

    private static void askForNotification(HRInterface hotel, String type)
        throws Exception {

        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        System.out.print("Do you want to be notified for room type " + type + "? (yes/no): ");
        String reply = br.readLine();
        if(reply != null)
            reply = reply.trim();

        if(reply != null && (reply.equalsIgnoreCase("yes") || reply.equalsIgnoreCase("y"))) {
            ClientCallback client = new HRClient();
            hotel.registerForNotification(type, client);
            System.out.println("Registered for notification.");
            System.out.println("Press Enter to exit.");
            br.readLine();
            System.exit(0);
        }
    }

    private static void printUsage() {
        System.out.println("Usage:");
        System.out.println("java HRClient list <hostname>");
        System.out.println("java HRClient book <hostname> <type> <number> <name>");
        System.out.println("java HRClient guests <hostname>");
        System.out.println("java HRClient cancel <hostname> <type> <number> <name>");
    }
}
