package bai7_nhom2;

/**
 *
 * @author nhom2 
 */
import java.util.Scanner;

/**
 * BT02 - Nhom 02: Menu chinh tich hop DnsTool, PortScanner va UdpPingTool
 */
public class MyNetToolsClient {
    private static String serverIp = "192.168.192.19"; // IP ZeroTier cua May Server

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n==========================================");
            System.out.println("   MYNETTOOLS - NHOM 02 (BT02 - G021)");
            System.out.println("   Server hien tai: " + serverIp);
            System.out.println("==========================================");
            System.out.println("1. Phan giai ten mien (IPv4/IPv6)");
            System.out.println("2. Phan giai nguoc IP -> Ten mien");
            System.out.println("3. Quet cong TCP (so sanh Tuan tu vs Song song)");
            System.out.println("4. Do thoi gian bat tay TCP (cong 6020, xuat CSV)");
            System.out.println("5. UDP Ping + STUN (cong 6021, xuat CSV)");
            System.out.println("6. Doi IP Server");
            System.out.println("0. Thoat");
            System.out.print("Chon chuc nang: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    System.out.print("Nhap ten mien (vd: google.com): ");
                    DnsTool.lookupDomain(sc.nextLine().trim());
                    break;
                case "2":
                    System.out.print("Nhap dia chi IP (vd: 8.8.8.8): ");
                    DnsTool.reverseLookup(sc.nextLine().trim());
                    break;
                case "3":
                    System.out.print("Cong bat dau (vd: 6015): ");
                    int startPort = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("Cong ket thuc (vd: 6035): ");
                    int endPort = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("Timeout moi cong (ms, vd: 300): ");
                    int timeout = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("So luong song song (vd: 20): ");
                    int threads = Integer.parseInt(sc.nextLine().trim());

                    long seqMs = PortScanner.scanSequential(serverIp, startPort, endPort, timeout);
                    long parMs = PortScanner.scanParallel(serverIp, startPort, endPort, timeout, threads);
                    System.out.printf("%n=> Song song nhanh hon tuan tu: %.2f lan%n",
                            parMs > 0 ? (double) seqMs / parMs : 0);
                    break;
                case "4":
                    System.out.print("So lan do bat tay TCP (vd: 100): ");
                    int tcpCount = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("Ten file CSV (vd: tcp_0pct_lan1.csv): ");
                    String tcpCsv = sc.nextLine().trim();
                    PortScanner.measureTcpHandshake(serverIp, 6020, tcpCount, tcpCsv);
                    break;
                case "5":
                    System.out.print("So goi UDP Ping (vd: 1000): ");
                    int udpCount = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("Ten file CSV (vd: udp_0pct_lan1.csv): ");
                    String udpCsv = sc.nextLine().trim();
                    UdpPingTool.runUdpPing(serverIp, udpCount, udpCsv);
                    break;
                case "6":
                    System.out.print("Nhap IP Server moi: ");
                    serverIp = sc.nextLine().trim();
                    System.out.println("Da cap nhat IP Server -> " + serverIp);
                    break;
                case "0":
                    System.out.println("Tam biet!");
                    return;
                default:
                    System.out.println("Lua chon khong hop le!");
            }
        }
    }
}
