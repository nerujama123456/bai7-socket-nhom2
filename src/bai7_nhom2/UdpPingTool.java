
package bai7_nhom2;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.net.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * BT02 - Nhom 02: UDP Ping (tinh Min/Avg/Max RTT, Jitter, ti le mat goi, STUN IP:Port, xuat CSV)
 */
public class UdpPingTool {
    public static final int SERVER_PORT = 6021;
    private static final byte[] MAGIC_HEADER = "G021".getBytes(StandardCharsets.US_ASCII);
    private static final int TIMEOUT_MS = 1000;

    static class Sample {
        int seq;
        double rttMs;
        Sample(int seq, double rttMs) {
            this.seq = seq;
            this.rttMs = rttMs;
        }
    }

    public static void runUdpPing(String serverIp, int sentCount, String csvFile) {
        List<Sample> samples = new ArrayList<>();
        Set<Integer> receivedSeqs = new HashSet<>();
        String myPublicEndpoint = "Chua xac dinh";

        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(TIMEOUT_MS);
            InetAddress serverAddr = InetAddress.getByName(serverIp);
            byte[] recvBuf = new byte[1024];

            System.out.printf("%n=== BAT DAU UDP PING TOI %s:%d (%d goi) ===%n", serverIp, SERVER_PORT, sentCount);

            for (int seq = 1; seq <= sentCount; seq++) {
                ByteBuffer sendBuf = ByteBuffer.allocate(16);
                sendBuf.put(MAGIC_HEADER);
                sendBuf.putInt(seq);
                sendBuf.putLong(System.nanoTime());

                DatagramPacket packet = new DatagramPacket(sendBuf.array(), 16, serverAddr, SERVER_PORT);
                socket.send(packet);

                try {
                    while (true) {
                        DatagramPacket reply = new DatagramPacket(recvBuf, recvBuf.length);
                        socket.receive(reply);

                        int len = reply.getLength();
                        if (len < 16) continue;

                        ByteBuffer r = ByteBuffer.wrap(reply.getData(), 0, len);
                        byte[] header = new byte[4];
                        r.get(header);
                        if (!Arrays.equals(header, MAGIC_HEADER)) {
                            System.out.println("[LOAI BO] Nhan goi phan hoi sai dinh danh!");
                            continue;
                        }

                        int rSeq = r.getInt();
                        long sentAt = r.getLong();
                        if (rSeq != seq) continue;

                        double rttMs = (System.nanoTime() - sentAt) / 1_000_000.0;
                        receivedSeqs.add(rSeq);
                        samples.add(new Sample(rSeq, rttMs));

                        if (len > 16) {
                            myPublicEndpoint = new String(reply.getData(), 16, len - 16, StandardCharsets.UTF_8);
                        }
                        break;
                    }
                } catch (SocketTimeoutException e) {
                    // Goi bi mat hoac qua han TIMEOUT_MS
                }
            }

            double minRtt = Double.MAX_VALUE, maxRtt = 0, sumRtt = 0, sumJitter = 0;
            for (int i = 0; i < samples.size(); i++) {
                double rtt = samples.get(i).rttMs;
                if (rtt < minRtt) minRtt = rtt;
                if (rtt > maxRtt) maxRtt = rtt;
                sumRtt += rtt;
                if (i > 0) sumJitter += Math.abs(rtt - samples.get(i - 1).rttMs);
            }

            double avgRtt = samples.isEmpty() ? 0 : sumRtt / samples.size();
            double jitter = samples.size() > 1 ? sumJitter / (samples.size() - 1) : 0;
            double lossRate = 100.0 * (sentCount - receivedSeqs.size()) / sentCount;

            System.out.println("\n--- KET QUA UDP PING (NHOM 02) ---");
            System.out.println("Dia chi Public/NAT cua Client (STUN): " + myPublicEndpoint);
            System.out.printf("Da gui: %d | Da nhan: %d | Mat goi: %.2f%%%n", sentCount, receivedSeqs.size(), lossRate);
            if (!samples.isEmpty()) {
                System.out.printf("RTT (ms): Min = %.3f | Avg = %.3f | Max = %.3f%n", minRtt, avgRtt, maxRtt);
                System.out.printf("Jitter (ms): %.3f%n", jitter);
            }

            try (PrintWriter pw = new PrintWriter(new FileWriter(csvFile))) {
                pw.println("seq,rtt_ms");
                for (Sample s : samples) {
                    pw.printf(Locale.US, "%d,%.3f%n", s.seq, s.rttMs);
                }
            }
            System.out.println("Da xuat log do dac ra file: " + csvFile);

        } catch (Exception e) {
            System.err.println("[Client] Loi: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        runUdpPing("192.168.192.19", 100, "udp_nhom02_lan1.csv");
    }
}
