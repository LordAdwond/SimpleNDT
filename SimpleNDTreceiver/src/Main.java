import java.io.*;
import java.net.*;

public class Main {
    public static void main(String[] args) {
        int port=50;
        if(args.length != 1)
        {
            port = 50;
        }
        else
        {
            try
            {
                port = Integer.parseInt(args[0]);
            }
            catch (Exception e)
            {
                port = 50;
            }
        }

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Receiver is run on port " + port);
            while (true) {
                try (Socket socket = serverSocket.accept();
                     DataInputStream dis = new DataInputStream(socket.getInputStream());
                     DataOutputStream dos = new DataOutputStream(socket.getOutputStream()))
                {

                    // Отримуємо запит
                    String request = dis.readUTF();
                    if ("READY_TO_RECEIVE".equals(request)) {
                        dos.writeUTF("OK"); // Надсилаємо позитивний відгук

                        // Логіка прийому папки (наприклад, назва папки та файли)
                        String folderName = dis.readUTF();
                        receiveFolder(dis, folderName);
                        System.out.println("Папку " + folderName + " отримано.");
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void receiveFolder(DataInputStream dis, String destinationPath) throws IOException
    {
        // Створюємо об'єкт файлу на основі переданого шляху
        File baseDir = new File(destinationPath);

        // Створюємо папку, якщо вона ще не існує
        if (!baseDir.exists()) {
            baseDir.mkdirs();
        }

        int filesCount = dis.readInt();
        for (int i = 0; i < filesCount; i++) {
            String fileName = dis.readUTF();
            long fileSize = dis.readLong();

            // Зберігаємо файл за конкретним шляхом
            File fileToSave = new File(baseDir, fileName);

            try (FileOutputStream fos = new FileOutputStream(fileToSave)) {
                byte[] buffer = new byte[4096];
                int read;
                while (fileSize > 0 && (read = dis.read(buffer, 0, (int) Math.min(buffer.length, fileSize))) != -1) {
                    fos.write(buffer, 0, read);
                    fileSize -= read;
                }
            }
        }
    }
}