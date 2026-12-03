# ⚔️ KwokkuRPG v2.1.1

Plugin **RPG sinh tồn độc lập** được tối ưu chuyên biệt cho server nhóm bạn bè sử dụng địa hình tự nhiên từ **kwokkuTerra** (tương thích Paper / Purpur / Spigot **1.20.x – 1.26.x**, yêu cầu **Java 21**).

---

## ✨ Tính năng nổi bật

### 1. Khởi đầu Tân Thủ & Kỹ năng Chiến đấu
* **`/tanthu`**: Nhận gói khởi đầu gồm **Bộ Giáp Tân Thủ** và **⚔ Kiếm Tân Thủ [+0]** (giới hạn 1 lần duy nhất theo UUID). Tự động hiển thị Title chào mừng cho người chơi mới.
* **Kỹ năng Kiếm Khí (Chuột Phải)**: Bấm **Chuột Phải** khi cầm kiếm RPG để phóng luồng kiếm khí dài 10 block theo hướng nhìn, gây sát thương phép lên quái vật trên đường đi.
* **Hệ thống Thể lực (Mana) & Lướt (Double Jump Dash)**:
  * Thanh Mana mặc định `100/100` tự hồi theo thời gian; chạy nhanh (`Sprinting`) tiêu hao Mana và gây hiệu ứng Mệt (`Slowness I`) khi cạn.
  * Bấm **Nhảy 2 lần liên tiếp** ở chế độ Survival để **Lướt nhanh** theo hướng nhìn (tiêu hao `20 Mana`, hồi chiêu `3 giây`).

### 2. Cấp độ (Max Lv.100), Bảng thông tin & Nâng chỉ số (`/skill`)
* **Cân bằng kinh nghiệm**: Quái thường ngoài tự nhiên rơi lượng EXP nhỏ (`0.1 – 0.3 EXP`); nguồn EXP chính tập trung ở **Sự kiện Cánh Cổng** (nhân tỉ lệ theo cấp độ Cánh Cổng và Boss).
* **Scoreboard bên phải màn hình**: Hiển thị 5 dòng mượt mà, không nhấp nháy (`THÔNG TIN PLAYER`): Cấp độ (`Lv.x/100`), Thanh tiến trình Kinh nghiệm (`[■■■□□] %`), Mana (`x/y`), Điểm kỹ năng và Đồng hồ đếm ngược Cánh Cổng.
* **`/skill`**: Mở giao diện 27 ô nâng cấp 4 nhánh chỉ số:
  1. **Thể Lực**: Tăng Máu tối đa (`+2 HP`/cấp).
  2. **Nội Lực**: Tăng Mana tối đa (`+15 Mana` & `+1.5 hồi Mana/s`/cấp).
  3. **Thần Tốc**: Giảm thời gian hồi chiêu kỹ năng (`-2%`/cấp).
  4. **Sức Mạnh & May Mắn**: Tăng sát thương (`+3%`/cấp) và tăng tỉ lệ rơi đồ hiếm (`+2%`/cấp).

### 3. Lò Rèn Cường Hóa có Rủi Ro & Bùa Bảo Hộ (`/nangcap`)
* Giao diện 27 ô cho phép đặt trực tiếp **Kiếm / Giáp RPG** và nguyên liệu (**Đá Cường Hóa Vũ Khí**, **Bùa Bảo Hộ Cường Hóa**).
* Cường hóa thành công sẽ tăng mạnh chỉ số, nâng bậc phù phép và tự động thăng phẩm chất (`Thường ➔ Hiếm ➔ Sử Thi ➔ Truyền Thuyết`).
* Có tỉ lệ thất bại gây **vỡ nát trang bị** tăng dần theo cấp (`+0➔+1`: 1%, `+1➔+2`: 5%, `+2➔+3`: 10%...), trừ khi đặt kèm **Bùa Bảo Hộ**. Phát thông báo toàn server khi lên `+5` trở lên hoặc làm vỡ trang bị.

### 4. Tiền tệ RPG & Cửa Hàng Mở Rộng 54 Ô (`/shop`)
* **3 đơn vị tiền tệ định danh PDC** (chống làm giả bằng đe): **Hạt Đồng**, **Hạt Bạc**, và **Vàng** (quy đổi 2 chiều: `10 Hạt Đồng ↔ 5 Hạt Bạc`, `5 Hạt Bạc ↔ 1 Vàng`).
* **Khu Thu Mua**: Thu mua trang bị RPG rơi từ quái/Boss theo phẩm chất và bán nhanh **20 Thịt Thối = 1 Hạt Đồng**.
* **Cửa Hàng Độc Quyền (54 ô)**: Bán các vật phẩm hỗ trợ và trang bị đặc biệt không rơi từ quái (*Bộ Giáp Hộ Mệnh*, *Giày Tốc Hành*, *Kiếm Lôi Điện*, *Kiếm Săn Boss*, *Nhẫn Hồi Mana*, *Bùa May Mắn*, *Bùa Bảo Hộ*, *Đá Cường Hóa*, *Bình Máu*, *Bình Hồi Mana*).

### 5. Quái Đột Biến & Sự Kiện Cánh Cổng Hư Không (30 phút)
* **Quái tự nhiên**: Hiển thị `[Lv.x] [Bậc] Tên ❤ Máu` với 4 bậc (**Yếu**, **Thường**, **Tinh Nhuệ**, **Hung Bạo**), rơi **Thịt Thối Đột Biến** và tỉ lệ nhỏ rơi đồ cấp thấp.
* **Cánh Cổng 30 phút & `/spawngate`**:
  * Bám chuẩn bề mặt địa hình `kwokkuTerra` (`getHighestBlockYAt + 1`), gửi thông báo **8 hướng la bàn + khoảng cách block** riêng tới từng người chơi.
  * Giới hạn phạm vi chiến đấu `18 block` quanh tâm cổng (tự dịch chuyển giật ngược quái/Boss nếu dụ ra xa).
  * Triệu hồi đợt Quái Tinh Nhuệ và **1–3 Boss Cuối** ngẫu nhiên cấp độ với kỹ năng **Hấp Lực kéo người chơi**, **Chấn Động hất tung**, **Cầu Lửa** và **Bom Độc**.

### 6. Hệ thống Nhiệm Vụ Ngày & Tuần (`/quest`)
* Giao diện 27 ô gồm **3 Nhiệm Vụ Ngày** (reset mỗi 24h) và **2 Nhiệm Vụ Tuần** (reset mỗi 7 ngày) kèm đồng hồ đếm ngược thời gian làm mới, thưởng EXP, Điểm Kỹ Năng và tiền tệ.

---

## 🎮 Danh sách Lệnh & Quyền hạn

| Lệnh | Mô tả | Quyền hạn | Mặc định |
| :--- | :--- | :--- | :--- |
| `/tanthu` | Nhận gói trang bị & vũ khí khởi đầu (1 lần) | `kwokkurpg.tanthu` | Tất cả |
| `/skill` | Mở bảng nâng cấp 4 nhánh chỉ số nhân vật | `kwokkurpg.skill` | Tất cả |
| `/nangcap` | Mở lò rèn cường hóa trang bị RPG | `kwokkurpg.nangcap` | Tất cả |
| `/shop` | Mở cửa hàng 54 ô, đổi tiền & bán đồ | `kwokkurpg.shop` | Tất cả |
| `/quest` | Mở bảng nhiệm vụ Ngày & Tuần | `kwokkurpg.quest` | Tất cả |
| `/spawngate` | Triệu hồi Cánh Cổng ngay trước mặt Admin | `kwokkurpg.admin` | OP |

---

## 📦 Cài đặt & Build từ mã nguồn

1. Tải tệp `KwokkuRPG-2.1.1.jar` từ mục **Releases** hoặc **Actions → Artifacts**.
2. Bỏ tệp `.jar` vào thư mục `plugins/` của server Paper / Purpur (Java 21).
3. Khởi động lại server để tự động sinh tệp cấu hình `plugins/KwokkuRPG/config.yml` và dữ liệu người chơi `players.yml`.
4. 
