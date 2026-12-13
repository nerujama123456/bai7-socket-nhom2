/**
 * BT02 - Nhom 02: Khoi chay dong thoi ca TcpPingServer (6020) va UdpEchoServer (6021)
 */
public class ServerMain {
    public static void main(String[] args) {
        System.out.println("=== KHOI DONG SERVER MYNETTOOLS - NHOM 02 ===");
        System.out.println("Ma dinh danh goi tin: G021 | TCP: 6020 | UDP: 6021");

        Thread tcpThread = new Thread(new TcpPingServer(), "TCP-Server-6020");
        Thread udpThread = new Thread(new UdpEchoServer(), "UDP-Server-6021");

        tcpThread.start();
        udpThread.start();
    }
}
