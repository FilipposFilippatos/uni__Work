public interface HRInterface extends java.rmi.Remote {
    //Returns the current available rooms for all room types
    public String list()
        throws java.rmi.RemoteException;

    //Tries to book rooms of a specific type for a client name
    public String book(String type, int number, String name)
        throws java.rmi.RemoteException;

    //Returns all clients that have reservations in the hotel
    public String guests()
        throws java.rmi.RemoteException;

    //Cancels rooms of a specific type for a client name
    public String cancel(String type, int number, String name)
        throws java.rmi.RemoteException;

    //Registers a client callback, so the server can notify it later
    public void registerForNotification(String type, ClientCallback client)
        throws java.rmi.RemoteException;
}
