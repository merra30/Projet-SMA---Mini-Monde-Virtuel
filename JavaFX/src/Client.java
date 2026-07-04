import java.io.*;
import java.net.*;
public class Client {
    public static void main(String[] args) {
        try{
            Socket soc = new Socket("localhost", 12345);
            DataInputStream in = new DataInputStream(soc.getInputStream());
            DataOutputStream dout = new DataOutputStream(soc.getOutputStream());

// ---- Lecture binaire ----
            int numberFromServer = in.readInt(); // lit 4 octets
            System.out.println("Server sent (binary int): " + numberFromServer);

// ---- Envoi binaire ----
            int numberToSend = 5678;
            dout.writeInt(numberToSend); // envoie 4 octets
            dout.flush();

            soc.close();

        }
        catch(Exception e)
        {
            e.printStackTrace();
        }}}