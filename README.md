# ⚔️ KwokkuRPG v2.7.0

Plugin **RPG sinh tồn độc lập** tối ưu cho **Paper / Purpur 1.21.1+** (tương thích 1.20.x – 26.x, Java 21–25), hỗ trợ song ngữ Việt / Anh (`/k lang`).

## ✨ Toàn bộ tính năng mới trong v2.7.0

### 1. Hệ thống Shop 5 Danh Mục & Lệnh Song Ngữ Động (Tương thích ZNPCs)
* **`/k shop`**: Mở Menu Tổng 27 ô gồm 5 biểu tượng Shop chuyên biệt kèm Quầy Đổi Tiền, Túi Tiền và Quầy Thu Mua:
  1. **Đồ Ăn** (`GOLDEN_APPLE`) ➔ `/k shop doan` (VI) / `/k shop food` (EN)
  2. **Vũ Khí & Giáp** (`DIAMOND_SWORD`) ➔ `/k shop vukhi` (VI) / `/k shop weapon` (EN)
  3. **Nhẫn & Cổ Khí** (`EMERALD`) ➔ `/k shop nhan` (VI) / `/k shop ring` (EN)
  4. **Thuốc & Nguyên Liệu** (`POTION`) ➔ `/k shop thuoc` (VI) / `/k shop potion` (EN)
  5. **Sách Phép & Kỹ Năng** (`ENCHANTED_BOOK`) ➔ `/k shop sach` (VI) / `/k shop book` (EN)
* **Ẩn/hiện lệnh động theo ngôn ngữ:** `TabCompleter` và `/k help` chỉ hiển thị từ khóa Tiếng Việt khi chọn `vi` và chỉ hiển thị từ khóa Tiếng Anh khi chọn `en`, đồng thời lệnh thực thi luôn nhận cả 2 bộ từ khóa để ZNPCs không bao giờ lỗi khi người chơi đổi ngôn ngữ.
* **GUI 54 ô từng Shop con + Trang 2 + Nút `[ ✖ ]`:** Mỗi danh mục có GUI 54 ô riêng, phân trang tự động sang Trang 2 (nếu vượt 21 vật phẩm) và nút Barrier đỏ ở **ô 49** quay về Menu Tổng `/k shop`.
* **Cân bằng giá Sách Phép & Sách Kỹ Năng Kiếm:** Toàn bộ 6 Sách Phép Cổ Đại + 6 Sách Kỹ Năng Kiếm đồng giá **10 Hạt Bạc / quyển** khi mua và **1 Hạt Đồng / quyển** khi bán tại Quầy Thu Mua.

### 2. Dịch Chuyển Nhanh Tới Gần Cánh Cổng (`/k tpgate`)
* Thông báo mở Cánh Cổng gửi kèm nút bấm tương tác Adventure API (`[ 🌀 BẤM VÀO ĐÂY ĐỂ DỊCH CHUYỂN TỚI GẦN CỔNG ]`).
* Dịch chuyển tới tọa độ mặt đất an toàn cách tâm Cánh Cổng **10 – 15 block** với hồi chiêu **10 giây**.

### 3. Lưu Dữ Liệu Độc Lập (`plugins/KwokkuRPG/data/player_stats.yml`)
* Lưu riêng Level, EXP, SkillPoints, 5 nhánh `/k skill`, ngôn ngữ, số ô Nhẫn và vật phẩm trong `/k nhan` — không mất dữ liệu khi cập nhật `.jar` hay xóa map; tự động migrate từ `players.yml` cũ.

### 4. `SkillEffectEngine.java` (Hiệu Ứng Boss & Sách Phép Không Cần MythicMobs)
* Tự phóng to Boss Cánh Cổng **1.5x – 1.8x** (`Attribute.GENERIC_SCALE`) kèm vòng tròn ma pháp, hào quang dung nham, đôi cánh băng tuyết và đôi cánh Ác Quỷ chuyển đỏ Pha 2 (lặp 4 ticks).
* 4 kỹ năng toán học hạt tích hợp Boss & Sách Phép: **Cầu Lửa Bay Đường Cong**, **Mưa Thiên Thạch**, **Tia Sét Giật Chuỗi**, **Cơn Lốc Xoáy Hút & Hất Tung**.
