/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bai7_nhom2;

/**
 *
 * @author nhom2
 */
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;

public class PortScanner {
    private static final byte[] MAGIC_HEADER = "G021".getBytes(StandardCharsets.US_ASCII);

    static class ScanResult {
        int port;
        String status; // OPEN, CLOSED, FILTERED
        double handshakeMs;

        ScanResult(int port, String status, double handshakeMs) {
            this.port = port;
            this.status = status;
            this.handshakeMs = handshakeMs;
        }
    }

    // Quét 1 cổng duy nhất và đo thời gian bắt tay bằng System.nanoTime()
    public static ScanResult scanSinglePort(String host, int port, int timeoutMs) {
        long start = System.nanoTime();
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), timeoutMs);
            double elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
            return new ScanResult(port, "OPEN", elapsedMs);
        } catch (SocketTimeoutException e) {
            double elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
            return new ScanResult(port, "FILTERED", elapsedMs);
        } catch (ConnectException e) {
            double elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
            return new ScanResult(port, "CLOSED", elapsedMs);
        } catch (IOException e) {
            double elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
            return new ScanResult(port, "ERROR", elapsedMs);
        }
    }

    // 1. Quét tuần tự (Yêu cầu cơ bản)
    public static long scanSequential(String host, int startPort, int endPort, int timeoutMs) {
        long t0 = System.nanoTime();
        List<ScanResult> openPorts = new ArrayList<>();

        for (int port = startPort; port <= endPort; port++) {
            ScanResult res = scanSinglePort(host, port, timeoutMs);
            if ("OPEN".equals(res.status)) {
                openPorts.add(res);
            }
        }
        long totalMs = (System.nanoTime() - t0) / 1_000_000;
        printSummary("TUẦN TỰ", openPorts, totalMs);
        return totalMs;
    }

    // 2. Quét song song bằng ExecutorService (Yêu cầu nâng cao)
    public static long scanParallel(String host, int startPort, int endPort, int timeoutMs, int threadCount) {
        long t0 = System.nanoTime();
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<ScanResult>> futures = new ArrayList<>();

        for (int port = startPort; port <= endPort; port++) {
            final int p = port;
            futures.add(executor.submit(() -> scanSinglePort(host, p, timeoutMs)));
        }

        List<ScanResult> openPorts = new ArrayList<>();
        for (Future<ScanResult> f : futures) {
            try {
                ScanResult res = f.get();
                if ("OPEN".equals(res.status)) {
                    openPorts.add(res);
                }
            } catch (Exception ignored) {}
        }
        executor.shutdown();

        long totalMs = (System.nanoTime() - t0) / 1_000_000;
        printSummary("SONG SONG (" + threadCount + " luồng)", openPorts, totalMs);
        return totalMs;
    }

    // 3. Đo thời gian bắt tay TCP nhiều lần tới cổng 6020 và xuất CSV (phục vụ Bảng 2.1)
    public static void measureTcpHandshake(String host, int port, int count, String csvFile) {
        System.out.printf("%n=== ĐO THỜI GIAN BẮT TAY TCP TỚI %s:%d (%d lần) ===%n", host, port, count);
        List<Double> times = new ArrayList<>();

        try (PrintWriter pw = new PrintWriter(new FileWriter(csvFile))) {
            pw.println("seq,handshake_ms");
            for (int seq = 1; seq <= count; seq++) {
                long t0 = System.nanoTime();
                try (Socket socket = new Socket()) {
                    socket.connect(new InetSocketAddress(host, port), 3000);
                    double ms = (System.nanoTime() - t0) / 1_000_000.0;
                    times.add(ms);
                    pw.printf(Locale.US, "%d,%.3f%n", seq, ms);

                    // Gửi gói định danh G021 theo thiết kế giao thức
                    DataOutputStream out = new DataOutputStream(socket.getOutputStream());
                    out.write(MAGIC_HEADER);
                    out.writeByte(0x01);
                    out.writeInt(seq);
                    out.writeLong(t0);
                    out.flush();
                } catch (IOException e) {
                    System.err.println("Lần " + seq + " thất bại: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Lỗi ghi CSV: " + e.getMessage());
        }

        if (!times.isEmpty()) {
            double min = Collections.min(times);
            double max = Collections.max(times);
            double avg = times.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            System.out.printf("Thành công: %d/%d | Handshake (ms): Min = %.3f | Avg = %.3f | Max = %.3f%n",
                    times.size(), count, min, avg, max);
            System.out.println("Đã xuất log đo đạc ra file: " + csvFile);
        }
    }

    private static void printSummary(String mode, List<ScanResult> openPorts, long totalMs) {
        System.out.println("\n--- KẾT QUẢ QUÉT CỔNG " + mode + " ---");
        if (openPorts.isEmpty()) {
            System.out.println("Không tìm thấy cổng mở nào.");
        } else {
            for (ScanResult r : openPorts) {
                System.out.printf("  Cổng %-5d : %-8s (bắt tay: %.2f ms)%n", r.port, r.status, r.handshakeMs);
            }
        }
        System.out.println("Tổng thời gian quét: " + totalMs + " ms");
    }

    public static void main(String[] args) {
        String serverIp = "192.168.192.19"; // IP ZeroTier của Máy Server
        int startPort = 6015;
        int endPort = 6035;
        int timeoutMs = 300;

        long seqTime = scanSequential(serverIp, startPort, endPort, timeoutMs);
        long parTime = scanParallel(serverIp, startPort, endPort, timeoutMs, 20);
        System.out.printf("%n=> Tốc độ song song nhanh hơn tuần tự: %.2f lần%n",
                parTime > 0 ? (double) seqTime / parTime : 0);

        // Chạy đo bắt tay TCP 100 lần vào cổng 6020 để lấy số liệu cho Bảng 2.1
        measureTcpHandshake(serverIp, 6020, 100, "tcp_nhom02_lan1.csv");
    }
}