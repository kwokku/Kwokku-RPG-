# KwokkuRPG v2.8.0 — Adventurer's Guild Edition

Plugin RPG sinh tồn isekai độc lập tối ưu cho Paper `1.21.1+` và địa hình `kwokkuTerra`.

## Tính năng mới nổi bật trong v2.8.0
- **Hội Mạo Hiểm Giả (`Adventurer's Guild`)**:
  - **7 Cấp bậc Mạo Hiểm Giả (F → S)**: F Tân binh, E Tập sự, D Chính thức, C Kỳ cựu, B Tinh anh, A Bậc thầy, S Huyền thoại — mỗi bậc mở khóa thêm ô nhận nhiệm vụ (2 → 5), giảm giá `/k shop` (3% → 15%), bảng ủy thác khó hơn và **Bài Thi Thăng Hạng** bắt buộc khi đủ Danh Vọng.
  - **Thẻ Mạo Hiểm Giả**: Đăng ký tại Quầy Tiếp Tân hoặc `/k guild register` để nhận Thẻ (chuột phải bất cứ đâu để xem hạng, danh vọng và tiến độ ủy thác).
  - **Hội Quán trong thế giới**: `/k guild spawn` dựng sẵn Hội Quán isekai kèm NPC Tiếp Tân và Bảng Ủy Thác; hoặc tự xây và gắn bằng `/k guild setreception`, `/k guild setboard`. Hỗ trợ công tắc `guild.require-visit-hall` trong `config.yml`.
  - **108 Ủy Thác Thế Giới + 6 Bài Thi Thăng Hạng (114 nhiệm vụ)**: Săn quái dã ngoại, thu thập giao nộp, khai thác khoáng sản, thám hiểm địa hình & biome, nông nghiệp/câu cá/chăn nuôi, lò rèn RPG, thực chiến kỹ năng và ủy thác Cánh Cổng.
  - **104 Phần Thưởng Riêng Biệt**: Tiền tệ, điểm kỹ năng, vũ khí/giáp RPG, 3 Pháp Trượng nguyên tố, 6 Cung nguyên tố, 3 Kiếm Boss, 8 trang bị đặc biệt 2.6.0, 4 Cổ Khí nội tại, sách phép/kiếm, sách phù phép hiếm, kho báu sinh tồn và 4 loại Rương Thưởng Hội (F/D/B/S).
  - **Ủy Thác Khẩn Cấp Ngoài World**: Tự động triệu hồi Thủ Lĩnh Dã Ngoại định kỳ trên Overworld kèm lệnh `/k guild tpbounty` (admin có thể gọi ngay bằng `/k guild emergency`).
- **Khôi phục trọn vẹn 100% di sản v2.6.0**:
  - Đủ **3 Pháp Trượng Nguyên Tố** (`Pháp Trượng Hỏa Ngục`, `Pháp Trượng Băng Tinh`, `Pháp Trượng Sinh Mệnh`) cộng % sát thương phép và hồi Mana.
  - Đủ **8 trang bị đặt tên riêng** (`Guardian Armor`, `Swift Boots`, `Thunder Sword`, `Mana Regen Ring`, `Fortune Talisman`, `Boss Slayer Sword`).
  - Giữ trọn vẹn Phó Bản Leo 5 Tầng `kwokku_dungeon`, 3 Trụ Tinh Thể, 6 Cung Nguyên Tố, 4 Cổ Khí nội tại, `SkillEffectEngine`, Shop 5 danh mục song ngữ và lưu trữ `data/player_stats.yml`.
