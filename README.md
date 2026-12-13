[README.md](https://github.com/user-attachments/files/36284892/README.md)
# BÀI 07 – SOCKET | NHÓM 02 – BT02 (MyNetTools)

## 1. Tham số của Nhóm 02
- **Cổng TCP:** `6020`
- **Cổng UDP:** `6021`
- **Mã định danh gói tin (4 byte đầu):** `G021`
- **Tỉ lệ mất gói giả lập:** `15%`
- **Mạng ZeroTier:** `Bai7-Socket` (Network ID: `af415e486f1d73f9`)

## 2. Cấu trúc mã nguồn
- `ServerMain.java`: Khởi chạy đồng thời cả `TcpPingServer` (6020) và `UdpEchoServer` (6021).
- `TcpPingServer.java`: Server TCP cổng `6020`, kiểm tra `G021`, phục vụ quét cổng và đo bắt tay TCP.
- `UdpEchoServer.java`: Server UDP cổng `6021`, kiểm tra `G021`, phản hồi gói tin kèm chuỗi `IP:Port` của Client (STUN).
- `MyNetToolsClient.java`: Chương trình Client chính có menu tích hợp đầy đủ các công cụ.
- `DnsTool.java`: Phân giải tên miền (tách IPv4/IPv6) và phân giải ngược IP.
- `PortScanner.java`: Quét cổng TCP tuần tự & song song (`ExecutorService`), đo thời gian bắt tay TCP xuất `.csv`.
- `UdpPingTool.java`: UDP Ping đo Min/Avg/Max RTT, Jitter, tỉ lệ mất gói, hiển thị địa chỉ Public/NAT và xuất `.csv`.

## 3. Hướng dẫn biên dịch & chạy (Java SE 11+)
Mở Terminal/CMD tại thư mục chứa mã nguồn:

```bash
javac *.java
```

### Trên Máy Server (`192.168.192.19`)
1. Mở Inbound Firewall cho cổng **TCP 6020** và **UDP 6021**.
2. Chạy lệnh:
```bash
java ServerMain
```

### Trên Máy Client (`192.168.192.55`)
Chạy lệnh:
```bash
java MyNetToolsClient
```
Chọn các chức năng từ `1` đến `5` theo menu (mặc định trỏ sẵn tới `192.168.192.19`, có thể đổi bằng mục `6`).

## 4. Cấu hình `clumsy` giả lập mất gói 15% (Yêu cầu 2)
Chạy `clumsy.exe` với quyền **Administrator** trên Máy Server:
- **Filter:** `tcp.DstPort == 6020 or tcp.SrcPort == 6020 or udp.DstPort == 6021 or udp.SrcPort == 6021`
- Tích chọn **Drop**, nhập **Chance** = `15` (%) -> bấm **Start**.
