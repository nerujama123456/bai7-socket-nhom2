import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * BT02 - Nhom 02: TCP Server (Cong 6020) phuc vu quet cong va do thoi gian bat tay TCP
 */
public class TcpPingServer implements Runnable {
    public static final int TCP_PORT = 6020;
    public static final byte[] MAGIC_HEADER = "G021".getBytes(StandardCharsets.US_ASCII);

    @Override
    public void run() {
        ExecutorService pool = Executors.newCachedThreadPool();
        System.out.println("[TCP Server] Dang lang nghe tai cong " + TCP_PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(TCP_PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                pool.execute(() -> handleClient(clientSocket));
            }
        } catch (IOException e) {
            System.err.println("[TCP Server] Loi: " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }

    private static void handleClient(Socket socket) {
        String clientAddr = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
        try (socket;
             DataInputStream in = new DataInputStream(socket.getInputStream());
             DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

            socket.setSoTimeout(3000);
            byte[] header = new byte[4];
            int bytesRead = in.read(header);

            // Client chi connect() de quet cong roi dong ngay
            if (bytesRead == -1) {
                return;
            }

            // Kiem tra 4 byte dinh danh G021
            if (bytesRead < 4 || !Arrays.equals(header, MAGIC_HEADER)) {
                System.out.printf("[%s] [TCP LOAI BO] Goi sai dinh danh tu %s%n", LocalTime.now(), clientAddr);
                return;
            }

            // Doc loai thong diep (1B), seq (4B), sentTime (8B) va phan hoi lai
            byte msgType = in.readByte();
            int seq = in.readInt();
            long sentTime = in.readLong();

            out.write(MAGIC_HEADER);
            out.writeByte(msgType);
            out.writeInt(seq);
            out.writeLong(sentTime);
            out.flush();

        } catch (IOException e) {
            // Bo qua khi client dong ket noi sau bat tay
        }
    }

    public static void main(String[] args) {
        new TcpPingServer().run();
    }
}
