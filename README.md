# KwokkuRPG v2.8.1 — Balanced Guild & Supply-Demand Market

Plugin RPG sinh tồn isekai độc lập tối ưu cho Paper `1.21.1+` và địa hình `kwokkuTerra`.

## Cải tiến mới trong v2.8.1
- **Kinh tế Cung – Cầu & Giá Gạch Ngang trong `/k shop` (phong cách KwokkuShop)**:
  - Hàng tiêu hao, lương thực và nguyên liệu tự động tăng giá khi nhiều người mua (tối đa `+50%`) và giảm giá khi ít người mua (tối đa `-25%`), hiển thị rõ giá gốc gạch ngang bên cạnh giá thực tế (`&7&m4 Hạt Bạc&r &e→ &65 Hạt Bạc`) và cộng dồn với giảm giá Hạng Hội (`1%–8%`).
  - Khi bán nhiều vật phẩm qua GUI Bán Đồ (`/k shop` sell), giá thu mua giảm dần theo lượng cung thị trường (tối đa `-40%`) để chặn farm vô hạn và tự hồi phục mỗi 15 phút (`data/market_supply.yml`).
- **Mở rộng 150+ Nhiệm Vụ Hội Mạo Hiểm Giả (Bổ sung 40 nhiệm vụ Newbie Hạng F–E)**:
  - Tổng cộng **154 nhiệm vụ** (148 ủy thác thế giới xoay tua + 6 Bài Thi Thăng Hạng), bổ sung dày đặc nhiệm vụ Hạng F–E cho tân binh server mới (chặt từng loại gỗ, đào cát/đất/sỏi, nấu ăn, chế tạo đuốc/khiên/giáp, thu hoạch củ cải, dọn quái quanh làng, giao nộp len/than/mía/thịt thối đột biến...).
  - **Thuật toán chống lặp bảng thông minh**: Khóa không bốc trùng nhiệm vụ của bảng lần trước và phân bổ đều các nhóm hoạt động trên bảng 12 tờ.
- **Cân bằng phần thưởng B–S & Chống nuốt nhầm đồ**:
  - Phân trọng số hiếm cho Rương Thưởng Hội và ủy thác bậc cao (đồ thường/nguyên liệu rèn 80%, đồ hiếm/Netherite/Totem/Kiếm Boss 20%).
  - Nhiệm vụ giao nộp chỉ nhận vật phẩm nguyên bản không có tên tùy chỉnh/NBT đặc biệt.
