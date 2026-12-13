import java.net.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.Arrays;

/**
 * BT02 - Nhom 02: UDP Echo Server (Cong 6021) + STUN (tra ve IP:Port cua Client)
 */
public class UdpEchoServer implements Runnable {
    public static final int UDP_PORT = 6021;
    public static final byte[] MAGIC_HEADER = "G021".getBytes(StandardCharsets.US_ASCII);

    @Override
    public void run() {
        System.out.println("[UDP Server] Dang lang nghe tai cong " + UDP_PORT + "...");
        try (DatagramSocket socket = new DatagramSocket(UDP_PORT)) {
            byte[] buffer = new byte[1024];

            while (true) {
                DatagramPacket request = new DatagramPacket(buffer, buffer.length);
                socket.receive(request);

                int len = request.getLength();
                byte[] data = Arrays.copyOf(request.getData(), len);

                // Kiem tra 4 byte dinh danh G021
                if (len < 16 || !Arrays.equals(Arrays.copyOfRange(data, 0, 4), MAGIC_HEADER)) {
                    System.out.printf("[%s] [UDP LOAI BO] Goi sai dinh danh tu %s:%d (len=%d)%n",
                            LocalTime.now(), request.getAddress().getHostAddress(), request.getPort(), len);
                    continue;
                }

                // Lay dia chi IP:Port ma server nhin thay (nguyen ly STUN)
                String clientEndpoint = request.getAddress().getHostAddress() + ":" + request.getPort();
                byte[] endpointBytes = clientEndpoint.getBytes(StandardCharsets.UTF_8);

                // Dong goi phan hoi: 16 byte goc (G021 + seq + sentTime) + chuoi IP:Port
                ByteBuffer respBuf = ByteBuffer.allocate(16 + endpointBytes.length);
                respBuf.put(data, 0, 16);
                respBuf.put(endpointBytes);

                byte[] respBytes = respBuf.array();
                DatagramPacket response = new DatagramPacket(
                        respBytes, respBytes.length, request.getAddress(), request.getPort()
                );
                socket.send(response);
            }
        } catch (Exception e) {
            System.err.println("[UDP Server] Loi: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        new UdpEchoServer().run();
    }
}
