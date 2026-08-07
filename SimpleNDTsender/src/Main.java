import java.io.*;
import java.util.Arrays;
import java.util.List;
import java.net.*;

public class Main {
    public static void main(String[] args) throws IOException {
        if(args.length==2)
        {
            String receiverIP = args[0];
            String sendFrom = args[1];
            int port = 50;

            if(isIPAllowed(receiverIP))
            {
                sendFolder(receiverIP, port, sendFrom);
            }
            else
            {
                System.out.println("This ip is not allowed");
            }
        }
        else if(args.length==3)
        {
            String receiverIP = args[0];
            String sendFrom = args[1];
            int port = 50;

            try
            {
                port = Integer.parseInt(args[2]);
            }
            catch (Exception e)
            {
                port = 50;
            }

            if(isIPAllowed(receiverIP))
            {
                sendFolder(receiverIP, port, sendFrom);
            }
            else
            {
                System.out.println("This ip is not allowed");
            }
        }
        else
        {
            System.out.println("Not enough info for data transmission");
        }
    }

    private static boolean isIPAllowed(String givenIP) throws FileNotFoundException, IOException {
        String fileName = "./SimpleNDTsender/configs/allowed_ips.dat";
        FileReader config = new FileReader(fileName);
        List<String> ips = config.readAllLines();

        for(int i=0; i<ips.stream().count(); i++)
        {
            if(givenIP.equals(ips.get(i)))
            {
                return true;
            }
        }

        return false;
    }

    private static void sendFolder(String ip, int port, String folderPath)
    {
        File folder = new File(folderPath);
        if (!folder.exists() || !folder.isDirectory()) {
            System.out.println("Path is not found or it's not a folder.");
            return;
        }

        try (Socket socket = new Socket(ip, port);
             DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
             DataInputStream dis = new DataInputStream(socket.getInputStream()))
        {

            // Запит на можливість прийому
            dos.writeUTF("READY_TO_RECEIVE");
            if ("OK".equals(dis.readUTF())) {
                dos.writeUTF(folder.getName());
                File[] files = folder.listFiles();
                dos.writeInt(files.length);

                for (File file : files) {
                    dos.writeUTF(file.getName());
                    dos.writeLong(file.length());
                    try (FileInputStream fis = new FileInputStream(file)) {
                        byte[] buffer = new byte[4096];
                        int read;
                        while ((read = fis.read(buffer)) != -1) dos.write(buffer, 0, read);
                    }
                }
                System.out.println("Data are sent successfully.");
            }
        } catch (ConnectException e) {
            System.out.println("Computer with IP " + ip + " is not found or a port " + port + " is closed.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}