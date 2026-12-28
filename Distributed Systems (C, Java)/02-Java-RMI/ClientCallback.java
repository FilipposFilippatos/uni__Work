public interface ClientCallback extends java.rmi.Remote {
    //This method is called by the server when a room becomes available.
    public void notifyMe(String message)
        throws java.rmi.RemoteException;
}
