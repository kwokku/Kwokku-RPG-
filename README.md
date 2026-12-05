# KwokkuRPG v2.7.1

Plugin RPG sinh tồn độc lập tối ưu cho Paper `1.21.1+` và địa hình `kwokkuTerra`.

## Tính năng trong v2.7.1 (Khôi phục đầy đủ v2.6.0 + Giữ nguyên nâng cấp v2.7.0)
- **Phó bản Leo 5 Tầng chuyên biệt (`kwokku_dungeon`)**:
  - Thế giới rỗng riêng (`VoidChunkGenerator`) với 5 `TierTheme` độc bản (Rừng Rậm, Hầm Mộ Tử Linh, Núi Lửa Hắc Diện Thạch, Đỉnh Tuyết, Ngai Vàng Vực Thẳm).
  - Bố cục chuẩn: Khu Đường Vào (`X=0..30`), Tường Hạt Năng Lượng chặn tại `X=30`, kích hoạt Boss tại `X=34`, Sàn Đấu Boss `50x50` (`X=32..82`) và Cổng Thăng Tầng tại `X=75` (hồi `+35% HP`, `+60% Mana` khi lên tầng).
  - Cơ chế Boss đầy đủ: **3 Trụ Tinh Thể Obsidian** (giảm 90% sát thương Boss Tầng 3 cho tới khi đập vỡ hết 3 trụ), **Bão Tuyết Frost Wyrm**, **bắn xích kéo xuống khi đứng cao**, **BossBar + đồng hồ 15:00**, **Bảng Xếp Hạng Sát Thương MVP (+1 Hạt Vàng)** và **Thưởng Chinh Phục Tháp 5/5**.
  - Bảo vệ phó bản 12 sự kiện (chặn phá/đặt block, xô nước/lava, lửa/nổ, tắt PvP, trả về an toàn khi chết/hồi sinh/thoát game).
  - Kết hợp `SkillEffectEngine` v2.7.0 (Boss scale 1.5x–1.8x, cánh hạt, vòng phép, 4 kỹ năng toán học & Phase 2 Tầng 5).
- **Quái tự nhiên RPG (`MobSpawnListener`)**: Cấp độ RPG, nhân máu và tự cập nhật thanh máu trên tên khi bị đánh/hồi máu.
- **6 Cung Nguyên Tố gốc & hiệu ứng tụ lực**: Bào Tử (`SPORE`), Lửa (`FIRE`), Băng (`ICE`), Mộc Linh (`NATURE`), Thổ Địa (`EARTH`), Cuồng Phong (`WIND`) kèm vòng xoáy tụ lực, vệt tên và 6 chiêu AOE (khối lá/đất rơi tạm an toàn & `WindCharge`).
- **4 Cổ Khí / Nhẫn Nội Tại (`RingRelicType`)**: Ngọc Bội Hộ Thân, Lông Vũ Thần Tốc, Nhẫn Hút Linh Hồn, Nhẫn Nguyên Tố hoạt động thực trong kho `/k nhan`.
- **Thức ăn RPG, Thịt Thối Đột Biến & 3 Kiếm Boss đặc biệt**: Bánh Mì/Bít Tết/Táo Vàng/Súp Nấm hồi Máu + Mana, Thịt Thối Đột Biến và 3 thanh kiếm Boss (Huyết Nguyệt, Thần Sát, Chúa Tể Vực Thẳm).
- **Shop 5 Danh Mục song ngữ, `/k lang` & `/k tpgate`**: Đầy đủ 5 cửa hàng, chuyển ngôn ngữ VI/EN linh hoạt và dịch chuyển an toàn tới gần Cánh Cổng (10s CD).
- **Lưu trữ `data/player_stats.yml` & tương thích ngược v2.6.0**: Tự di chuyển `players.yml` cũ và đọc song song mã PDC vật phẩm cũ từ v2.6.0.
