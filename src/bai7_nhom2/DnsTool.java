/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bai7_nhom2;

/**
 *
 * @author nhom2 
 */
import java.net.*;
import java.util.ArrayList;
import java.util.List;

public class DnsTool {

    public static void lookupDomain(String domain) {
        System.out.println("\n=== PHÂN GIẢI TÊN MIỀN: " + domain + " ===");
        try {
            InetAddress[] addresses = InetAddress.getAllByName(domain);
            List<String> ipv4List = new ArrayList<>();
            List<String> ipv6List = new ArrayList<>();

            for (InetAddress addr : addresses) {
                if (addr instanceof Inet4Address) {
                    ipv4List.add(addr.getHostAddress());
                } else if (addr instanceof Inet6Address) {
                    ipv6List.add(addr.getHostAddress());
                }
            }

            System.out.println("IPv4 (" + ipv4List.size() + "):");
            ipv4List.forEach(ip -> System.out.println("  - " + ip));

            System.out.println("IPv6 (" + ipv6List.size() + "):");
            ipv6List.forEach(ip -> System.out.println("  - " + ip));

        } catch (UnknownHostException e) {
            System.err.println("Không thể phân giải tên miền: " + domain);
        }
    }

    public static void reverseLookup(String ip) {
        System.out.println("\n=== PHÂN GIẢI NGƯỢC IP: " + ip + " ===");
        try {
            InetAddress addr = InetAddress.getByName(ip);
            String hostName = addr.getCanonicalHostName();
            if (hostName.equals(ip)) {
                System.out.println("Kết quả: Không tìm thấy bản ghi PTR (trả về chính IP: " + ip + ")");
            } else {
                System.out.println("Tên miền: " + hostName);
            }
        } catch (UnknownHostException e) {
            System.err.println("Địa chỉ IP không hợp lệ: " + ip);
        }
    }

    public static void main(String[] args) {
        lookupDomain("google.com");
        lookupDomain("hutech.edu.vn");
        reverseLookup("8.8.8.8");
    }
}