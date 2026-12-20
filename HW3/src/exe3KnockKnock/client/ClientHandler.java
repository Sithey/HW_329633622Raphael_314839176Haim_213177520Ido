package exe3KnockKnock.client;

import exe3KnockKnock.protocol.ConversationProtocol;
import exe3KnockKnock.protocol.KnockKnockProtocol;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket clientSocket;
    private final ConversationProtocol protocol;
    public ClientHandler(Socket clientSocket, ConversationProtocol protocol){
        this.clientSocket = clientSocket;
        this.protocol = protocol;
    }


    @Override
    public void run() {

        try (Socket socket = clientSocket;
             BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)){

            String inputLine;
            out.println(protocol.processInput(null));

            while ((inputLine = in.readLine()) != null){
                if (protocol instanceof KnockKnockProtocol && inputLine.equals("q")){
                    break;
                }
                String response = protocol.processInput(inputLine);
                if (protocol.isFinished()){
                    out.println("END " + response);
                    break;
                }
                out.println(response);
            }
        }catch (IOException e){
            System.err.println("Error: " + e.getMessage());
        }

    }
}
