import java.util.ArrayList;

public class HRImpl
    extends java.rmi.server.UnicastRemoteObject
    implements HRInterface {

    //Each array position represents one room. Empty string means available
    public String roomA[] = new String[60];  //single rooms - 90 Euro
    public String roomB[] = new String[50];  //double rooms - 120 Euro
    public String roomC[] = new String[40];  //twin rooms - 150 Euro
    public String roomD[] = new String[30];  //triple rooms - 180 Euro
    public String roomE[] = new String[20];  //quad rooms - 225 Euro

    //Separate notification lists, one for every room type
    private ArrayList<ClientCallback> notifyA;
    private ArrayList<ClientCallback> notifyB;
    private ArrayList<ClientCallback> notifyC;
    private ArrayList<ClientCallback> notifyD;
    private ArrayList<ClientCallback> notifyE;

    public HRImpl() throws java.rmi.RemoteException {
        super();

        //At first all rooms are free.
        for(int i=0; i<60; i++)
            roomA[i] = "";
        for(int i=0; i<50; i++)
            roomB[i] = "";
        for(int i=0; i<40; i++)
            roomC[i] = "";
        for(int i=0; i<30; i++)
            roomD[i] = "";
        for(int i=0; i<20; i++)
            roomE[i] = "";

        notifyA = new ArrayList<ClientCallback>();
        notifyB = new ArrayList<ClientCallback>();
        notifyC = new ArrayList<ClientCallback>();
        notifyD = new ArrayList<ClientCallback>();
        notifyE = new ArrayList<ClientCallback>();
    }

    public synchronized String list()
        throws java.rmi.RemoteException {

        System.out.println("List function called.\n");

        //Count only the empty positions of every room array
        String listString = "";
        listString += countFree(roomA) + " rooms type A - price: 90 Euro per night\n";
        listString += countFree(roomB) + " rooms type B - price: 120 Euro per night\n";
        listString += countFree(roomC) + " rooms type C - price: 150 Euro per night\n";
        listString += countFree(roomD) + " rooms type D - price: 180 Euro per night\n";
        listString += countFree(roomE) + " rooms type E - price: 225 Euro per night\n";

        return listString;
    }

    public synchronized String book(String type, int number, String name)
        throws java.rmi.RemoteException {

        System.out.println("Book function called.\n");

        //Checks before changing the hotel data
        if(name.equals(""))
            return "FAIL|Name cannot be empty.\n";
        if(number <= 0)
            return "FAIL|Number must be greater than zero.\n";
        if(!validType(type))
            return "FAIL|Type must be A, B, C, D or E.\n";

        String rooms[] = getRooms(type);
        int available = countFree(rooms);
        int price = getPrice(type);

        //If there are fewer rooms, the client will decide what to do
        if(available < number) {
            if(available == 0)
                return "FAIL|There are no available rooms type " + type +
                       ". Total cost: 0 Euro\n";
            return "PARTIAL|" + available + "|Only " + available +
                   " rooms type " + type + " are available. Cost for them: " +
                   (available * price) + " Euro\n";
        }

        //Reserve the first free rooms that are found
        int booked = 0;
        for(int i=0; i<rooms.length; i++) {
            if(booked == number)
                break;
            if(rooms[i].equals("")) {
                rooms[i] = name;
                booked++;
            }
        }

        return "OK|Reservation completed for " + name + ". Booked " +
               booked + " rooms type " + type + ". Total cost: " +
               (booked * price) + " Euro\n";
    }

    public synchronized String guests()
        throws java.rmi.RemoteException {

        System.out.println("Guests function called.\n");

        ArrayList<String> names = new ArrayList<String>();
        ArrayList<int[]> rooms = new ArrayList<int[]>();

        addGuestsFromRoom(roomA, names, rooms, 0);
        addGuestsFromRoom(roomB, names, rooms, 1);
        addGuestsFromRoom(roomC, names, rooms, 2);
        addGuestsFromRoom(roomD, names, rooms, 3);
        addGuestsFromRoom(roomE, names, rooms, 4);

        if(names.size() == 0)
            return "There are no reservations.\n";

        String guestsString = "";
        for(int i=0; i<names.size(); i++) {
            int arr[] = rooms.get(i);
            int totalcost = arr[0]*90 + arr[1]*120 + arr[2]*150 +
                            arr[3]*180 + arr[4]*225;

            guestsString += names.get(i) + " has booked: "
                + "A = " + arr[0]
                + ", B = " + arr[1]
                + ", C = " + arr[2]
                + ", D = " + arr[3]
                + ", E = " + arr[4]
                + " ... Total cost = " + totalcost + " Euro\n";
        }

        return guestsString;
    }

    public synchronized String cancel(String type, int number, String name)
        throws java.rmi.RemoteException {

        System.out.println("Cancel function called.\n");

        //check thaat the client really has enough rooms to cancel
        if(name.equals(""))
            return "Name cannot be empty.\n";
        if(number <= 0)
            return "Number must be greater than zero.\n";
        if(!validType(type))
            return "Type must be A, B, C, D or E.\n";

        String rooms[] = getRooms(type);
        int reserved = countName(rooms, name);

        if(reserved < number) {
            return "Cancellation failed. " + name + " has only " + reserved +
                   " rooms type " + type + " reserved.\n";
        }

        //Free the requested rooms
        int cancelled = 0;
        for(int i=0; i<rooms.length; i++) {
            if(cancelled == number)
                break;
            if(rooms[i].equals(name)) {
                rooms[i] = "";
                cancelled++;
            }
        }
        //After a cancellation notify clients waiting for this room type
        notifyClients(type, cancelled);

        String answer = "Cancelled " + cancelled + " rooms type " + type +
                        " for " + name + ".\n";
        answer += "Remaining reservations for " + name + ":\n";
        answer += reservationsOf(name);

        return answer;
    }

    public synchronized void registerForNotification(String type, ClientCallback client)
        throws java.rmi.RemoteException {

        if(!validType(type))
            return;

        //Add the callback object in the correct list
        ArrayList<ClientCallback> list = getNotifyList(type);
        if(!list.contains(client)) {
            list.add(client);
            System.out.println("Client registered for type " + type);
        }
    }

    //Counts how many rooms in this array are still free
    private int countFree(String rooms[]) {
        int empty = 0;
        for(int i=0; i<rooms.length; i++)
            if(rooms[i].equals(""))
                empty++;
        return empty;
    }

    //Counts how many rooms of this type belong to a specific client
    private int countName(String rooms[], String name) {
        int count = 0;
        for(int i=0; i<rooms.length; i++)
            if(rooms[i].equals(name))
                count++;
        return count;
    }

    //Accept only the five room types of the exercise
    private boolean validType(String type) {
        return type.equals("A") || type.equals("B") || type.equals("C") ||
               type.equals("D") || type.equals("E");
    }

    //Returns the correct array, depending on the room type
    private String[] getRooms(String type) {
        if(type.equals("A"))
            return roomA;
        else if(type.equals("B"))
            return roomB;
        else if(type.equals("C"))
            return roomC;
        else if(type.equals("D"))
            return roomD;
        else
            return roomE;
    }

    //Price per night for every room type
    private int getPrice(String type) {
        if(type.equals("A"))
            return 90;
        else if(type.equals("B"))
            return 120;
        else if(type.equals("C"))
            return 150;
        else if(type.equals("D"))
            return 180;
        else
            return 225;
    }

    //Returns the waiting list that belongs to this room type
    private ArrayList<ClientCallback> getNotifyList(String type) {
        if(type.equals("A"))
            return notifyA;
        else if(type.equals("B"))
            return notifyB;
        else if(type.equals("C"))
            return notifyC;
        else if(type.equals("D"))
            return notifyD;
        else
            return notifyE;
    }

    private void addGuestsFromRoom(String hotelRooms[], ArrayList<String> names,
                                   ArrayList<int[]> rooms, int roomType) {
        for(int i=0; i<hotelRooms.length; i++) {
            if(hotelRooms[i].equals(""))
                continue;

            //If we have already seen this name, update its counters
            if(names.contains(hotelRooms[i])) {
                int arr[] = rooms.get(names.indexOf(hotelRooms[i]));
                arr[roomType] += 1;
            }
            else {
                int arr[] = {0, 0, 0, 0, 0};
                names.add(hotelRooms[i]);
                rooms.add(arr);
                arr[roomType] += 1;
            }
        }
    }

    //Builds a small summary for one client's remaining reservations
    private String reservationsOf(String name) {
        int a = countName(roomA, name);
        int b = countName(roomB, name);
        int c = countName(roomC, name);
        int d = countName(roomD, name);
        int e = countName(roomE, name);
        int totalcost = a*90 + b*120 + c*150 + d*180 + e*225;

        if(a+b+c+d+e == 0)
            return "No remaining reservations.\n";

        return "A = " + a + ", B = " + b + ", C = " + c +
               ", D = " + d + ", E = " + e +
               " ... Total cost = " + totalcost + " Euro\n";
    }

    //Calls every registered client and If a client is not reachable removes it
    private void notifyClients(String type, int cancelled) {
        ArrayList<ClientCallback> list = getNotifyList(type);
        String message = cancelled + " rooms type " + type +
                         " have been cancelled. Available now: " +
                         countFree(getRooms(type)) + ".";

        for(int i=0; i<list.size(); i++) {
            try {
                ClientCallback client = list.get(i);
                client.notifyMe(message);
            }
            catch(Exception e) {
                list.remove(i);
                i--;
            }
        }
    }
}
