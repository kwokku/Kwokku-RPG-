package com.kwokku.rpg.managers;

import com.kwokku.rpg.models.GuildQuest;
import com.kwokku.rpg.models.GuildQuestType;
import com.kwokku.rpg.models.GuildRank;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class GuildQuestCatalog {

    private final Map<String, GuildQuest> quests = new LinkedHashMap<>();
    private final List<GuildQuest> regularQuests = new ArrayList<>();

    public GuildQuestCatalog() {
        registerAllQuests();
    }

    private void add(String id, GuildRank rank, GuildQuestType type, String target, int amount,
                     String viName, String enName, String viDesc, String enDesc,
                     int fame, double exp, String rewardId, Material icon) {
        GuildQuest q = new GuildQuest(id, rank, type, target, amount, viName, enName, viDesc, enDesc, fame, exp, rewardId, icon, false);
        quests.put(id, q);
        regularQuests.add(q);
    }

    private void addPromo(String id, GuildRank rank, GuildQuestType type, String target, int amount,
                          String viName, String enName, String viDesc, String enDesc,
                          double exp, String rewardId, Material icon) {
        GuildQuest q = new GuildQuest(id, rank, type, target, amount, viName, enName, viDesc, enDesc, 0, exp, rewardId, icon, true);
        quests.put(id, q);
    }

    private void registerAllQuests() {
        // 1. WILD MONSTER SLAYING (28)
        add("q_kill_01", GuildRank.F, GuildQuestType.KILL_MOB, "ZOMBIE", 10, "Dọn Xác Sống Ngoại Ô", "Suburban Zombie Clear", "Tiêu diệt 10 Zombie quanh vùng ngoại ô.", "Slay 10 Zombies in the wild.", 20, 35, "rew_c_01", Material.ROTTEN_FLESH);
        add("q_kill_02", GuildRank.F, GuildQuestType.KILL_MOB, "SKELETON", 10, "Xạ Thủ Bộ Xương", "Bone Archers", "Tiêu diệt 10 Skeleton ngoài thế giới.", "Slay 10 Skeletons in the wild.", 20, 35, "rew_c_02", Material.BONE);
        add("q_kill_03", GuildRank.F, GuildQuestType.KILL_MOB, "SPIDER", 10, "Quét Sạch Ổ Nhện", "Spider Nest Sweep", "Tiêu diệt 10 Nhện trong đêm.", "Slay 10 Spiders at night.", 20, 35, "rew_m_01", Material.STRING);
        add("q_kill_04", GuildRank.F, GuildQuestType.KILL_MOB, "ANY_WILD", 15, "Tuần Tra Tân Binh", "Rookie Night Patrol", "Hạ gục 15 quái vật bất kỳ ngoài tự nhiên.", "Slay 15 wild monsters of any kind.", 25, 40, "rew_m_12", Material.IRON_SWORD);
        add("q_kill_05", GuildRank.E, GuildQuestType.KILL_MOB, "CREEPER", 8, "Gỡ Bom Di Động", "Defusing Creepers", "Tiêu diệt 8 Creeper trước khi chúng phát nổ.", "Slay 8 Creepers before they ruin the roads.", 30, 50, "rew_c_05", Material.GUNPOWDER);
        add("q_kill_06", GuildRank.E, GuildQuestType.KILL_MOB, "DROWNED", 10, "Ác Mộng Bờ Sông", "Riverbank Drowned", "Tiêu diệt 10 Drowned dưới sông hoặc biển.", "Slay 10 Drowned in rivers or oceans.", 30, 50, "rew_m_02", Material.TRIDENT);
        add("q_kill_07", GuildRank.E, GuildQuestType.KILL_MOB, "HUSK", 10, "Xác Ướp Sa Mạc", "Desert Husks", "Tiêu diệt 10 Husk ngoài vùng sa mạc.", "Slay 10 Husks across desert sands.", 32, 55, "rew_g_02", Material.SAND);
        add("q_kill_08", GuildRank.E, GuildQuestType.KILL_MOB, "STRAY", 10, "Bóng Ma Băng Giá", "Frozen Strays", "Tiêu diệt 10 Stray tại vùng tuyết lạnh.", "Slay 10 Strays in snowy plains.", 32, 55, "rew_m_04", Material.SNOWBALL);
        add("q_kill_09", GuildRank.E, GuildQuestType.KILL_MOB, "SLIME", 12, "Diệt Slime Đầm Lầy", "Swamp Slime Cleanup", "Hạ 12 Slime phá hoại mùa màng.", "Slay 12 Slimes roaming swamps or caves.", 28, 45, "rew_c_06", Material.SLIME_BALL);
        add("q_kill_10", GuildRank.D, GuildQuestType.KILL_MOB, "CAVE_SPIDER", 12, "Hầm Mỏ Nhện Độc", "Venomous Mineshaft", "Tiêu diệt 12 Nhện Hang trong hầm mỏ sâu.", "Slay 12 Cave Spiders deep underground.", 40, 70, "rew_g_12", Material.SPIDER_EYE);
        add("q_kill_11", GuildRank.D, GuildQuestType.KILL_MOB, "PHANTOM", 6, "Thợ Săn Bầu Trời Đêm", "Night Sky Phantoms", "Bắn hạ 6 Phantom lượn trên bầu trời đêm.", "Slay 6 Phantoms stalking the night sky.", 42, 75, "rew_g_21", Material.PHANTOM_MEMBRANE);
        add("q_kill_12", GuildRank.D, GuildQuestType.KILL_MOB, "WITCH", 5, "Truy Nã Phù Thủy", "Witch Bounty", "Tiêu diệt 5 Phù Thủy chuyên pha độc dược.", "Slay 5 Witches brewing dark potions.", 45, 80, "rew_r_17", Material.GLASS_BOTTLE);
        add("q_kill_13", GuildRank.D, GuildQuestType.KILL_MOB, "PILLAGER", 12, "Đẩy Lùi Kẻ Cướp", "Repel the Pillagers", "Tiêu diệt 12 Pillager quấy rối dân làng.", "Slay 12 Pillagers threatening villages.", 45, 80, "rew_g_18", Material.CROSSBOW);
        add("q_kill_14", GuildRank.D, GuildQuestType.KILL_MOB, "ENDERMAN", 8, "Kẻ Nhìn Trộm Hư Không", "Void Watchers", "Hạ gục 8 Enderman ngoài thế giới.", "Slay 8 Endermen in any dimension.", 48, 85, "rew_t_05", Material.ENDER_PEARL);
        add("q_kill_15", GuildRank.D, GuildQuestType.KILL_MOB, "BOGGED", 10, "Xương Độc Đầm Lầy", "Swamp Bogged", "Tiêu diệt 10 Bogged vùng đầm lầy.", "Slay 10 Bogged skeletons.", 42, 75, "rew_m_13", Material.ARROW);
        add("q_kill_16", GuildRank.C, GuildQuestType.KILL_MOB, "BLAZE", 10, "Dập Lửa Pháo Đài", "Fortress Blazes", "Hạ gục 10 Blaze trong Pháo Đài Nether.", "Slay 10 Blazes in a Nether Fortress.", 60, 110, "rew_g_13", Material.BLAZE_ROD);
        add("q_kill_17", GuildRank.C, GuildQuestType.KILL_MOB, "WITHER_SKELETON", 10, "Kỵ Sĩ Khô Héo", "Withered Knights", "Tiêu diệt 10 Wither Skeleton tại Nether.", "Slay 10 Wither Skeletons in the Nether.", 65, 120, "rew_g_22", Material.COAL);
        add("q_kill_18", GuildRank.C, GuildQuestType.KILL_MOB, "MAGMA_CUBE", 12, "Thạch Dung Nham", "Magma Swarm", "Hạ gục 12 Magma Cube ở địa ngục.", "Slay 12 Magma Cubes in the Nether.", 55, 100, "rew_c_09", Material.MAGMA_CREAM);
        add("q_kill_19", GuildRank.C, GuildQuestType.KILL_MOB, "PIGLIN", 14, "Cướp Vàng Địa Ngục", "Nether Bandits", "Tiêu diệt 14 Piglin hiếu chiến.", "Slay 14 Piglins in the Nether.", 55, 100, "rew_c_10", Material.GOLD_INGOT);
        add("q_kill_20", GuildRank.C, GuildQuestType.KILL_MOB, "GHAST", 5, "Tiếng Khóc Hỏa Ngục", "Crying Sky Fiends", "Bắn hạ 5 Ghast bay trên biển dung nham.", "Slay 5 Ghasts drifting over lava seas.", 65, 125, "rew_g_10", Material.GHAST_TEAR);
        add("q_kill_21", GuildRank.C, GuildQuestType.KILL_MOB, "VINDICATOR", 8, "Rìu Sắt Điên Cuồng", "Vindicator Raid", "Tiêu diệt 8 Vindicator hung hãn.", "Slay 8 Vindicators.", 60, 115, "rew_g_19", Material.IRON_AXE);
        add("q_kill_22", GuildRank.C, GuildQuestType.KILL_MOB, "HOGLIN", 10, "Săn Lợn Rừng Địa Ngục", "Crimson Boar Hunt", "Săn 10 Hoglin tại Rừng Đỏ Thẫm.", "Hunt 10 Hoglins in Crimson Forests.", 55, 105, "rew_m_11", Material.PORKCHOP);
        add("q_kill_23", GuildRank.B, GuildQuestType.KILL_MOB, "PIGLIN_BRUTE", 6, "Phá Đồn Bastion", "Bastion Breakers", "Tiêu diệt 6 Piglin Brute bảo vệ kho báu.", "Slay 6 Piglin Brutes guarding Bastions.", 85, 160, "rew_g_11", Material.GOLDEN_AXE);
        add("q_kill_24", GuildRank.B, GuildQuestType.KILL_MOB, "GUARDIAN", 10, "Chinh Phục Đền Biển", "Ocean Temple Purge", "Hạ gục 10 Guardian dưới đáy đại dương.", "Slay 10 Guardians at an Ocean Monument.", 80, 150, "rew_r_08", Material.PRISMARINE_SHARD);
        add("q_kill_25", GuildRank.B, GuildQuestType.KILL_MOB, "BREEZE", 6, "Bắt Gió Phòng Thử Thách", "Trial Wind Spirits", "Hạ 6 Breeze trong Trial Chambers.", "Slay 6 Breezes in Trial Chambers.", 85, 165, "rew_g_17", Material.BREEZE_ROD);
        add("q_kill_26", GuildRank.B, GuildQuestType.KILL_MOB, "EVOKER", 4, "Trừ Khử Triệu Hồi Sư", "Dark Evoker Purge", "Hạ gục 4 Evoker cầm Totem.", "Slay 4 Evokers.", 90, 175, "rew_t_12", Material.TOTEM_OF_UNDYING);
        add("q_kill_27", GuildRank.A, GuildQuestType.KILL_MOB, "RAVAGER", 3, "Quái Thú Húc Thành", "Siege Beast Slayer", "Hạ gục 3 Ravager khổng lồ.", "Slay 3 colossal Ravagers.", 115, 220, "rew_g_25", Material.SADDLE);
        add("q_kill_28", GuildRank.A, GuildQuestType.KILL_MOB, "ANY_WILD", 60, "Đại Thanh Trừng Thế Giới", "Grand World Purge", "Tiêu diệt 60 quái vật bất kỳ trên toàn thế giới.", "Slay 60 wild monsters anywhere in the world.", 110, 210, "rew_c_19", Material.NETHERITE_SWORD);

        // 2. ITEM GATHERING & DELIVERY (22)
        add("q_del_01", GuildRank.F, GuildQuestType.DELIVER_ITEM, "ROTTEN_FLESH", 24, "Thu Mua Thịt Thối", "Rotten Flesh Supply", "Giao nộp 24 Thịt Thối (thường hoặc đột biến) cho Hội.", "Deliver 24 Rotten Flesh to the Guild.", 18, 30, "rew_c_03", Material.ROTTEN_FLESH);
        add("q_del_02", GuildRank.F, GuildQuestType.DELIVER_ITEM, "BONE", 20, "Nguyên Liệu Bột Xương", "Bone Fertilizer Order", "Giao nộp 20 Xương cho nhà nông của Hội.", "Deliver 20 Bones for Guild farms.", 18, 30, "rew_m_08", Material.BONE);
        add("q_del_03", GuildRank.F, GuildQuestType.DELIVER_ITEM, "STRING", 20, "Tơ Nhện May Giáp", "Armor Silk Thread", "Giao nộp 20 Tơ Nhện cho thợ may Hội.", "Deliver 20 String to the Guild tailor.", 18, 30, "rew_c_04", Material.STRING);
        add("q_del_04", GuildRank.F, GuildQuestType.DELIVER_ITEM, "WHEAT", 32, "Lương Thực Tiếp Tế", "Ration Wheat Supply", "Giao nộp 32 Lúa Mì tiếp tế bếp ăn Hội.", "Deliver 32 Wheat to the Guild kitchen.", 20, 35, "rew_t_03", Material.WHEAT);
        add("q_del_05", GuildRank.F, GuildQuestType.DELIVER_ITEM, "FEATHER", 16, "Lông Vũ Làm Tên", "Arrow Fletching Order", "Giao nộp 16 Lông Vũ cho xưởng cung tên.", "Deliver 16 Feathers for arrow crafting.", 18, 30, "rew_c_02", Material.FEATHER);
        add("q_del_06", GuildRank.E, GuildQuestType.DELIVER_ITEM, "LEATHER", 16, "Da Thuộc Bọc Sách", "Bookbinding Leather", "Giao nộp 16 Da Bò cho thư viện Hội.", "Deliver 16 Leather to the Guild archive.", 28, 45, "rew_r_01", Material.LEATHER);
        add("q_del_07", GuildRank.E, GuildQuestType.DELIVER_ITEM, "GUNPOWDER", 16, "Thuốc Súng Phòng Thủ", "Defense Gunpowder", "Giao nộp 16 Thuốc Súng cho đội vệ binh.", "Deliver 16 Gunpowder to town guards.", 30, 50, "rew_t_09", Material.GUNPOWDER);
        add("q_del_08", GuildRank.E, GuildQuestType.DELIVER_ITEM, "SPIDER_EYE", 12, "Dược Liệu Mắt Nhện", "Alchemist Spider Eyes", "Giao nộp 12 Mắt Nhện cho phòng giả kim.", "Deliver 12 Spider Eyes to Guild alchemists.", 30, 50, "rew_m_03", Material.SPIDER_EYE);
        add("q_del_09", GuildRank.E, GuildQuestType.DELIVER_ITEM, "IRON_INGOT", 24, "Tiếp Tế Phôi Sắt", "Blacksmith Iron Order", "Giao nộp 24 Phôi Sắt cho lò rèn Hội.", "Deliver 24 Iron Ingots to the Guild forge.", 32, 55, "rew_c_15", Material.IRON_INGOT);
        add("q_del_10", GuildRank.E, GuildQuestType.DELIVER_ITEM, "HONEYCOMB", 12, "Sáp Ong Tinh Khiết", "Pure Honeycomb", "Giao nộp 12 Tổ Sáp Ong cho thợ chế nến.", "Deliver 12 Honeycombs to the Guild.", 30, 50, "rew_m_09", Material.HONEYCOMB);
        add("q_del_11", GuildRank.D, GuildQuestType.DELIVER_ITEM, "GLOW_INK_SAC", 10, "Mực Phát Sáng Ký Ức", "Luminous Ink Order", "Giao nộp 10 Túi Mực Phát Sáng cho người vẽ bản đồ.", "Deliver 10 Glow Ink Sacs for Guild maps.", 38, 65, "rew_c_07", Material.GLOW_INK_SAC);
        add("q_del_12", GuildRank.D, GuildQuestType.DELIVER_ITEM, "SLIME_BALL", 16, "Nhựa Slime Kết Dính", "Adhesive Slime Supply", "Giao nộp 16 Bóng Slime cho kỹ sư công trình.", "Deliver 16 Slimeballs to Guild engineers.", 38, 65, "rew_r_05", Material.SLIME_BALL);
        add("q_del_13", GuildRank.D, GuildQuestType.DELIVER_ITEM, "GOLD_INGOT", 20, "Dự Trữ Vàng Hội", "Guild Gold Reserve", "Giao nộp 20 Phôi Vàng cho ngân khố Hội.", "Deliver 20 Gold Ingots to the treasury.", 42, 75, "rew_c_08", Material.GOLD_INGOT);
        add("q_del_14", GuildRank.D, GuildQuestType.DELIVER_ITEM, "AMETHYST_SHARD", 24, "Tinh Thể Ma Pháp", "Arcane Crystal Supply", "Giao nộp 24 Mảnh Thạch Anh Tím cho tháp pháp sư.", "Deliver 24 Amethyst Shards to the mage tower.", 42, 75, "rew_r_02", Material.AMETHYST_SHARD);
        add("q_del_15", GuildRank.D, GuildQuestType.DELIVER_ITEM, "ENDER_PEARL", 10, "Thu Thập Ngọc Ender", "Ender Pearl Research", "Giao nộp 10 Ngọc Ender cho viện nghiên cứu cổng.", "Deliver 10 Ender Pearls for portal research.", 48, 85, "rew_r_16", Material.ENDER_PEARL);
        add("q_del_16", GuildRank.C, GuildQuestType.DELIVER_ITEM, "BLAZE_ROD", 12, "Lõi Lửa Lò Rèn", "Forge Blaze Cores", "Giao nộp 12 Que Quỷ Lửa giữ lửa lò rèn.", "Deliver 12 Blaze Rods to fuel the grand forge.", 60, 110, "rew_m_05", Material.BLAZE_ROD);
        add("q_del_17", GuildRank.C, GuildQuestType.DELIVER_ITEM, "PHANTOM_MEMBRANE", 8, "Màng Cánh Bóng Đêm", "Night Wing Membranes", "Giao nộp 8 Màng Phantom để sửa cánh bay.", "Deliver 8 Phantom Membranes to the Guild.", 58, 105, "rew_r_09", Material.PHANTOM_MEMBRANE);
        add("q_del_18", GuildRank.C, GuildQuestType.DELIVER_ITEM, "MAGMA_CREAM", 12, "Kem Dung Nham Kháng Lửa", "Fireproof Magma Cream", "Giao nộp 12 Kem Magma cho phòng thuốc.", "Deliver 12 Magma Cream to Guild apothecaries.", 55, 100, "rew_r_14", Material.MAGMA_CREAM);
        add("q_del_19", GuildRank.C, GuildQuestType.DELIVER_ITEM, "EMERALD", 16, "Quỹ Thương Hội", "Merchant Guild Fund", "Giao nộp 16 Ngọc Lục Bảo phát triển thương hội.", "Deliver 16 Emeralds to expand Guild trade.", 62, 115, "rew_c_17", Material.EMERALD);
        add("q_del_20", GuildRank.B, GuildQuestType.DELIVER_ITEM, "GHAST_TEAR", 4, "Nước Mắt Quỷ Lệ", "Tears of the Nether", "Giao nộp 4 Nước Mắt Ghast chế thuốc hồi sinh.", "Deliver 4 Ghast Tears for master elixirs.", 82, 155, "rew_r_10", Material.GHAST_TEAR);
        add("q_del_21", GuildRank.B, GuildQuestType.DELIVER_ITEM, "PRISMARINE_SHARD", 24, "Mảnh Thạch Biển Sâu", "Abyssal Prismarine", "Giao nộp 24 Mảnh Prismarine từ đền biển.", "Deliver 24 Prismarine Shards from ocean ruins.", 80, 150, "rew_m_07", Material.PRISMARINE_SHARD);
        add("q_del_22", GuildRank.A, GuildQuestType.DELIVER_ITEM, "DIAMOND", 12, "Cống Phẩm Kim Cương", "Master Diamond Tribute", "Giao nộp 12 Kim Cương cho kho báu Hội.", "Deliver 12 Diamonds to the Master Vault.", 105, 200, "rew_r_11", Material.DIAMOND);

        // 3. ORE & MINING (15)
        add("q_mine_01", GuildRank.F, GuildQuestType.MINE_BLOCK, "COAL_ORE", 24, "Thợ Mỏ Than Đá", "Coal Miner", "Khai thác 24 quặng Than đá hoặc Than đá sâu.", "Mine 24 Coal or Deepslate Coal Ore.", 20, 35, "rew_t_01", Material.COAL);
        add("q_mine_02", GuildRank.F, GuildQuestType.MINE_BLOCK, "COPPER_ORE", 24, "Mỏ Đồng Khởi Đầu", "Copper Vein", "Khai thác 24 quặng Đồng.", "Mine 24 Copper Ore.", 20, 35, "rew_c_03", Material.RAW_COPPER);
        add("q_mine_03", GuildRank.F, GuildQuestType.MINE_BLOCK, "STONE", 64, "Mở Đường Hầm Mỏ", "Tunnel Excavation", "Đào 64 khối Đá hoặc Đá Sâu (Deepslate).", "Mine 64 Stone or Deepslate blocks.", 18, 30, "rew_g_01", Material.IRON_PICKAXE);
        add("q_mine_04", GuildRank.E, GuildQuestType.MINE_BLOCK, "IRON_ORE", 24, "Tìm Mạch Sắt Lớn", "Iron Vein Expedition", "Khai thác 24 quặng Sắt.", "Mine 24 Iron Ore.", 30, 50, "rew_g_06", Material.RAW_IRON);
        add("q_mine_05", GuildRank.E, GuildQuestType.MINE_BLOCK, "GOLD_ORE", 16, "Cơn Sốt Vàng", "Gold Rush", "Khai thác 16 quặng Vàng dưới lòng đất.", "Mine 16 Gold Ore underground.", 34, 58, "rew_t_02", Material.RAW_GOLD);
        add("q_mine_06", GuildRank.E, GuildQuestType.MINE_BLOCK, "REDSTONE_ORE", 20, "Năng Lượng Đá Đỏ", "Redstone Energy", "Khai thác 20 quặng Redstone.", "Mine 20 Redstone Ore.", 32, 55, "rew_t_06", Material.REDSTONE);
        add("q_mine_07", GuildRank.D, GuildQuestType.MINE_BLOCK, "LAPIS_ORE", 16, "Ngọc Xanh Phù Phép", "Enchanting Lapis", "Khai thác 16 quặng Lapis Lazuli.", "Mine 16 Lapis Lazuli Ore.", 40, 70, "rew_r_18", Material.LAPIS_LAZULI);
        add("q_mine_08", GuildRank.D, GuildQuestType.MINE_BLOCK, "AMETHYST", 16, "Thợ Săn Tinh Thể Tím", "Geode Harvester", "Khai thác 16 Cụm Thạch Anh Tím trong hang Geode.", "Mine 16 Amethyst Clusters in geodes.", 42, 75, "rew_t_11", Material.AMETHYST_SHARD);
        add("q_mine_09", GuildRank.D, GuildQuestType.MINE_BLOCK, "DIAMOND_ORE", 8, "Truy Tìm Kim Cương", "Diamond Prospector", "Khai thác 8 quặng Kim Cương ở tầng sâu.", "Mine 8 Diamond Ore deep underground.", 50, 95, "rew_t_07", Material.DIAMOND);
        add("q_mine_10", GuildRank.C, GuildQuestType.MINE_BLOCK, "EMERALD_ORE", 4, "Kho Báu Đỉnh Núi", "Mountain Emeralds", "Tìm và khai thác 4 quặng Lục Bảo trên núi cao.", "Find and mine 4 Emerald Ore in mountains.", 65, 120, "rew_t_19", Material.EMERALD);
        add("q_mine_11", GuildRank.C, GuildQuestType.MINE_BLOCK, "NETHER_QUARTZ_ORE", 32, "Thạch Anh Địa Ngục", "Nether Quartz Run", "Khai thác 32 quặng Thạch Anh tại Nether.", "Mine 32 Nether Quartz Ore.", 55, 100, "rew_t_18", Material.QUARTZ);
        add("q_mine_12", GuildRank.C, GuildQuestType.MINE_BLOCK, "NETHER_GOLD_ORE", 28, "Vàng Hỏa Ngục", "Hellfire Gold", "Khai thác 28 quặng Vàng Nether.", "Mine 28 Nether Gold Ore.", 55, 100, "rew_c_10", Material.GOLD_NUGGET);
        add("q_mine_13", GuildRank.C, GuildQuestType.MINE_BLOCK, "OBSIDIAN", 14, "Đẽo Đá Hắc Diện", "Obsidian Quarry", "Khai thác 14 khối Hắc Diện Thạch (Obsidian).", "Mine 14 Obsidian blocks.", 60, 115, "rew_g_20", Material.OBSIDIAN);
        add("q_mine_14", GuildRank.B, GuildQuestType.MINE_BLOCK, "DIAMOND_ORE", 16, "Đại Mạch Kim Cương", "Deep Diamond Master", "Khai thác 16 quặng Kim Cương.", "Mine 16 Diamond Ore.", 85, 165, "rew_t_20", Material.DIAMOND_PICKAXE);
        add("q_mine_15", GuildRank.A, GuildQuestType.MINE_BLOCK, "ANCIENT_DEBRIS", 4, "Di Vật Cổ Đại Nether", "Ancient Debris Hunt", "Khai thác 4 khối Mảnh Cổ Đại (Ancient Debris).", "Mine 4 Ancient Debris in the Nether.", 125, 250, "rew_t_16", Material.ANCIENT_DEBRIS);

        // 4. WORLD EXPLORATION & BIOMES (12)
        add("q_exp_01", GuildRank.F, GuildQuestType.EXPLORE_DISTANCE, "WALK", 500, "Chuyến Đi Đầu Tiên", "First Steps Abroad", "Khám phá và di chuyển 500 block trên thế giới.", "Travel 500 blocks exploring the world.", 20, 35, "rew_m_08", Material.COMPASS);
        add("q_exp_02", GuildRank.E, GuildQuestType.EXPLORE_DISTANCE, "WALK", 1500, "Kẻ Lữ Hành Tự Do", "Wandering Adventurer", "Di chuyển 1.500 block băng qua các vùng đất.", "Travel 1,500 blocks across the realm.", 32, 55, "rew_c_06", Material.LEATHER_BOOTS);
        add("q_exp_03", GuildRank.D, GuildQuestType.EXPLORE_DISTANCE, "WATER", 400, "Hải Trình Vượt Biển", "Sea Voyage", "Bơi hoặc chèo thuyền vượt 400 block trên mặt nước.", "Swim or sail 400 blocks across water.", 42, 75, "rew_t_15", Material.OAK_BOAT);
        add("q_exp_04", GuildRank.C, GuildQuestType.EXPLORE_DISTANCE, "WALK", 3500, "Vạn Dặm Phiêu Lưu", "Grand Expedition", "Di chuyển tổng cộng 3.500 block khám phá địa hình.", "Travel 3,500 blocks charting the world.", 60, 115, "rew_g_15", Material.MAP);
        add("q_exp_05", GuildRank.F, GuildQuestType.VISIT_BIOME, "FOREST", 1, "Khảo Sát Rừng Sâu", "Forest Scout", "Đặt chân tới vùng sinh cảnh Rừng (Forest / Birch / Dark Forest).", "Visit any Forest biome.", 18, 30, "rew_c_02", Material.OAK_SAPLING);
        add("q_exp_06", GuildRank.E, GuildQuestType.VISIT_BIOME, "DESERT", 1, "Khảo Sát Sa Mạc", "Desert Pathfinder", "Đặt chân tới Sa Mạc hoặc Hoang Mạc (Desert / Badlands).", "Visit a Desert or Badlands biome.", 28, 45, "rew_m_01", Material.CACTUS);
        add("q_exp_07", GuildRank.E, GuildQuestType.VISIT_BIOME, "SNOW", 1, "Chinh Phục Vùng Tuyết", "Frostland Scout", "Đặt chân tới vùng Tuyết hoặc Đỉnh Băng.", "Visit a Snowy or Frozen biome.", 30, 50, "rew_m_02", Material.SNOW_BLOCK);
        add("q_exp_08", GuildRank.E, GuildQuestType.VISIT_BIOME, "SWAMP", 1, "Thám Hiểm Đầm Lầy", "Swamp Surveyor", "Đặt chân tới vùng Đầm Lầy (Swamp / Mangrove).", "Visit a Swamp or Mangrove Swamp biome.", 30, 50, "rew_t_04", Material.LILY_PAD);
        add("q_exp_09", GuildRank.D, GuildQuestType.VISIT_BIOME, "JUNGLE", 1, "Rừng Rậm Nhiệt Đới", "Jungle Explorer", "Tìm và đặt chân tới Rừng Rậm Nhiệt Đới (Jungle).", "Discover and step into a Jungle biome.", 42, 75, "rew_r_12", Material.JUNGLE_SAPLING);
        add("q_exp_10", GuildRank.D, GuildQuestType.VISIT_BIOME, "OCEAN", 1, "Vươn Khơi Đại Dương", "Open Ocean Charting", "Tiến ra giữa vùng Đại Dương (Ocean).", "Venture out into an Ocean biome.", 38, 65, "rew_m_10", Material.HEART_OF_THE_SEA);
        add("q_exp_11", GuildRank.C, GuildQuestType.VISIT_BIOME, "NETHER", 1, "Tiến Vào Địa Ngục", "Into the Nether", "Bước chân vào chiều không gian Nether.", "Enter the Nether dimension.", 55, 100, "rew_t_08", Material.NETHERRACK);
        add("q_exp_12", GuildRank.B, GuildQuestType.VISIT_BIOME, "END", 1, "Tận Cùng Thế Giới", "Edge of the End", "Đặt chân tới chiều không gian The End.", "Step into The End dimension.", 85, 165, "rew_t_14", Material.END_STONE);

        // 5. FARMING, WOOD, FISHING & RANCHING (12)
        add("q_farm_01", GuildRank.F, GuildQuestType.HARVEST_CROP, "WHEAT", 24, "Mùa Gặt Lúa Mì", "Golden Wheat Harvest", "Thu hoạch 24 bụi Lúa Mì ngoài nông trại.", "Harvest 24 Wheat crops.", 18, 30, "rew_c_01", Material.WHEAT);
        add("q_farm_02", GuildRank.F, GuildQuestType.HARVEST_CROP, "CARROT", 24, "Thu Hoạch Cà Rốt", "Carrot Harvest", "Thu hoạch 24 bụi Cà Rốt.", "Harvest 24 Carrots.", 18, 30, "rew_t_03", Material.CARROT);
        add("q_farm_03", GuildRank.F, GuildQuestType.HARVEST_CROP, "POTATO", 24, "Thu Hoạch Khoai Tây", "Potato Harvest", "Thu hoạch 24 bụi Khoai Tây.", "Harvest 24 Potatoes.", 18, 30, "rew_m_08", Material.POTATO);
        add("q_farm_04", GuildRank.E, GuildQuestType.HARVEST_CROP, "MELON_PUMPKIN", 16, "Vườn Dưa & Bí Ngô", "Melon & Pumpkin Picker", "Thu hoạch 16 quả Dưa Hấu hoặc Bí Ngô.", "Harvest 16 Melons or Pumpkins.", 28, 45, "rew_c_05", Material.PUMPKIN);
        add("q_farm_05", GuildRank.E, GuildQuestType.HARVEST_CROP, "SUGAR_CANE", 32, "Thu Hoạch Mía Làm Sách", "Paper Reed Harvest", "Thu hoạch 32 cây Mía cung cấp giấy cho Hội.", "Harvest 32 Sugar Cane for Guild scrolls.", 26, 42, "rew_m_04", Material.SUGAR_CANE);
        add("q_farm_06", GuildRank.F, GuildQuestType.CHOP_WOOD, "ANY_LOG", 32, "Tiều Phu Hội Quán", "Guild Lumberjack", "Đốn hạ 32 khúc Gỗ bất kỳ.", "Chop 32 Logs of any wood type.", 20, 35, "rew_c_02", Material.OAK_LOG);
        add("q_farm_07", GuildRank.E, GuildQuestType.CHOP_WOOD, "ANY_LOG", 64, "Xây Dựng Doanh Trại", "Timber Supply Run", "Đốn hạ 64 khúc Gỗ phục vụ mở rộng Hội Quán.", "Chop 64 Logs to expand Guild outposts.", 32, 55, "rew_c_06", Material.SPRUCE_LOG);
        add("q_farm_08", GuildRank.F, GuildQuestType.FISH_CATCH, "ANY_FISH", 6, "Cần Thủ Nhàn Rỗi", "Relaxed Angler", "Câu thành công 6 lần ngoài sông hoặc biển.", "Catch 6 fish or treasures with a Fishing Rod.", 24, 40, "rew_m_09", Material.FISHING_ROD);
        add("q_farm_09", GuildRank.D, GuildQuestType.FISH_CATCH, "ANY_FISH", 16, "Bậc Thầy Câu Cá", "Master Fisher", "Câu thành công 16 lần ngoài đại dương.", "Catch 16 fish or treasures.", 45, 80, "rew_m_13", Material.COOKED_SALMON);
        add("q_farm_10", GuildRank.F, GuildQuestType.SHEAR_OR_BREED, "SHEAR", 10, "Cắt Lông Cừu Thảo Nguyên", "Wool Shearing", "Cắt lông 10 con Cừu lấy len dệt áo choàng.", "Shear 10 Sheep for Guild cloaks.", 22, 38, "rew_c_03", Material.SHEARS);
        add("q_farm_11", GuildRank.E, GuildQuestType.SHEAR_OR_BREED, "BREED", 6, "Chăn Nuôi Mở Rộng", "Ranch Breeder", "Nhân giống thành công 6 cặp động vật.", "Breed 6 pairs of animals.", 30, 50, "rew_c_05", Material.HAY_BLOCK);
        add("q_farm_12", GuildRank.E, GuildQuestType.SMELT_OR_CRAFT, "SMELT", 24, "Bếp Lửa & Lò Nung", "Smelting Master", "Rút 24 vật phẩm đã nung chín từ Lò Nung.", "Extract 24 smelted items from a Furnace.", 28, 48, "rew_t_01", Material.FURNACE);

        // 6. CRAFTING & RPG FORGE (7)
        add("q_frg_01", GuildRank.F, GuildQuestType.SMELT_OR_CRAFT, "CRAFT", 12, "Thợ Thủ Công Tập Sự", "Apprentice Crafter", "Chế tạo 12 lần bất kỳ trên bàn chế tạo.", "Craft 12 items at a Crafting Table.", 20, 35, "rew_c_02", Material.CRAFTING_TABLE);
        add("q_frg_02", GuildRank.E, GuildQuestType.FORGE_ACTION, "ENHANCE", 2, "Thợ Rèn Tập Sự", "Apprentice Blacksmith", "Thực hiện cường hóa trang bị 2 lần tại /k nangcap.", "Attempt gear enhancement 2 times at /k nangcap.", 35, 60, "rew_m_04", Material.ANVIL);
        add("q_frg_03", GuildRank.D, GuildQuestType.FORGE_ACTION, "ENHANCE", 5, "Luyện Thép Thành Thần", "Master Forging", "Thực hiện cường hóa trang bị 5 lần tại /k nangcap.", "Attempt gear enhancement 5 times at /k nangcap.", 50, 95, "rew_m_06", Material.NETHER_STAR);
        add("q_frg_04", GuildRank.D, GuildQuestType.FORGE_ACTION, "INFUSE", 1, "Khắc Ấn Pháp Thuật", "Arcane Inscription", "Ép thành công 1 Sách Phép hoặc Sách Kỹ Năng tại /k nangcap.", "Infuse 1 Spellbook or Sword Skill Book at /k nangcap.", 48, 88, "rew_g_09", Material.ENCHANTED_BOOK);
        add("q_frg_05", GuildRank.E, GuildQuestType.FORGE_ACTION, "REPAIR", 2, "Bảo Dưỡng Vũ Khí", "Weapon Maintenance", "Dùng /k suado sửa chữa trang bị bị hao mòn 2 lần.", "Use /k suado to repair damaged gear 2 times.", 28, 45, "rew_c_05", Material.GRINDSTONE);
        add("q_frg_06", GuildRank.F, GuildQuestType.FORGE_ACTION, "SHOP_BUY", 3, "Khách Quen Thương Hội", "Guild Patron", "Mua 3 món hàng bất kỳ trong /k shop.", "Purchase 3 items from /k shop.", 22, 38, "rew_c_04", Material.EMERALD);
        add("q_frg_07", GuildRank.D, GuildQuestType.FORGE_ACTION, "OPEN_CRATE", 1, "Khui Rương Mạo Hiểm", "Crate Unboxing", "Mở 1 Rương Thưởng Hội Mạo Hiểm Giả.", "Open 1 Adventurer Guild Reward Crate.", 35, 65, "rew_c_16", Material.CHEST);

        // 7. RPG SKILL COMBAT (6)
        add("q_skl_01", GuildRank.E, GuildQuestType.SKILL_COMBAT, "DASH", 15, "Luyện Tập Thân Pháp", "Dash Agility Drill", "Sử dụng kỹ năng Lướt (Nhảy 2 lần) 15 lần.", "Use Double-Jump Dash 15 times.", 26, 45, "rew_m_02", Material.FEATHER);
        add("q_skl_02", GuildRank.D, GuildQuestType.SKILL_COMBAT, "SWORD_SKILL", 10, "Kiếm Đạo Tinh Thông", "Sword Wave Practice", "Thi triển Kiếm Khí / Kỹ Năng Kiếm 10 lần.", "Cast Sword Beam / Sword Skills 10 times.", 42, 75, "rew_r_19", Material.DIAMOND_SWORD);
        add("q_skl_03", GuildRank.D, GuildQuestType.SKILL_COMBAT, "CAST_SPELL", 10, "Pháp Sư Thực Chiến", "Arcane Spell Casting", "Thi triển Phép Thuật từ Sách Phép hoặc Pháp Trượng 10 lần.", "Cast 10 spells with a Staff or Spellbook.", 45, 80, "rew_r_06", Material.BLAZE_ROD);
        add("q_skl_04", GuildRank.C, GuildQuestType.SKILL_COMBAT, "BOW_SKILL", 8, "Xạ Thủ Nguyên Tố", "Elemental Marksman", "Bắn chiêu Cung Nguyên Tố 8 lần.", "Fire 8 Elemental Bow skills.", 58, 105, "rew_g_14", Material.BOW);
        add("q_skl_05", GuildRank.E, GuildQuestType.SKILL_COMBAT, "USE_FOOD", 6, "Dinh Dưỡng Chiến Đấu", "Battle Rations", "Sử dụng Thức Ăn RPG hoặc Bình Thuốc 6 lần.", "Use RPG Foods or Potions 6 times.", 28, 48, "rew_m_10", Material.COOKED_BEEF);
        add("q_skl_06", GuildRank.C, GuildQuestType.SKILL_COMBAT, "HIGH_WILD", 12, "Thợ Săn Quái Dị Cấp Cao", "High-Level Wild Hunter", "Hạ gục 12 quái tự nhiên RPG cấp Lv.8 trở lên.", "Slay 12 wild RPG monsters Lv.8 or higher.", 65, 125, "rew_r_03", Material.GOLDEN_SWORD);

        // 8. GATE & EMERGENCY COMMISSIONS (6)
        add("q_gate_01", GuildRank.C, GuildQuestType.GATE_COMBAT, "GATE_ELITE", 12, "Dọn Đường Cánh Cổng", "Gate Vanguard Clear", "Hạ gục 12 Quái Tinh Anh bên trong Cánh Cổng.", "Slay 12 Gate Elite mobs inside a Dungeon.", 70, 130, "rew_r_04", Material.IRON_BARS);
        add("q_gate_02", GuildRank.B, GuildQuestType.GATE_COMBAT, "GATE_BOSS", 1, "Chinh Phục Cánh Cổng", "Gate Boss Subjugation", "Hạ gục 1 Boss Cánh Cổng bất kỳ.", "Defeat 1 Gate Dungeon Boss.", 95, 185, "rew_m_14", Material.WITHER_SKELETON_SKULL);
        add("q_gate_03", GuildRank.A, GuildQuestType.GATE_COMBAT, "GATE_BOSS", 3, "Diệt Chúa Tể Phó Bản", "Dungeon Overlord Hunt", "Hạ gục 3 Boss Cánh Cổng.", "Defeat 3 Gate Dungeon Bosses.", 140, 280, "rew_t_21", Material.DRAGON_HEAD);
        add("q_gate_04", GuildRank.A, GuildQuestType.GATE_COMBAT, "CRYSTAL_PILLAR", 3, "Phá Hủy Trụ Tinh Thể", "Crystal Shatterer", "Đập vỡ 3 Trụ Tinh Thể của Obsidian Titan (Tầng 3).", "Shatter 3 Obsidian Titan Crystal Pillars.", 120, 240, "rew_t_22", Material.END_CRYSTAL);
        add("q_gate_05", GuildRank.B, GuildQuestType.EMERGENCY_BOUNTY, "WORLD_BOUNTY", 1, "Thảo Phạt Truy Nã Thế Giới", "World Emergency Bounty", "Hạ gục 1 Thủ Lĩnh Truy Nã Khẩn Cấp ngoài Overworld.", "Slay 1 Overworld Emergency Bounty Leader.", 110, 220, "rew_g_24", Material.BELL);
        add("q_gate_06", GuildRank.S, GuildQuestType.GATE_COMBAT, "TIER5_BOSS", 1, "Huyền Thoại Vực Thẳm", "Abyssal Legend", "Hạ gục Chúa Tể Vực Thẳm ở Tầng 5 Phó Bản.", "Defeat the Abyssal Sovereign on Floor 5.", 200, 420, "rew_g_26", Material.NETHER_STAR);

                // ============================================================
        // 10. NEWBIE EXPANSION FOR FRESH SERVERS — NHIEM VU TAN THU F & E (40 quests)
        // ============================================================
        add("q_nb_01", GuildRank.F, GuildQuestType.CHOP_WOOD, "OAK_LOG", 20, "Đốn Gỗ Sồi Làng Tân Thủ", "Village Oak Logging", "Chặt 20 khúc Gỗ Sồi (Oak Log).", "Chop 20 Oak Logs.", 16, 25, "rew_c_01", Material.OAK_LOG);
        add("q_nb_02", GuildRank.F, GuildQuestType.CHOP_WOOD, "BIRCH_LOG", 20, "Đốn Gỗ Bạch Dương", "Birch Timber", "Chặt 20 khúc Gỗ Bạch Dương (Birch Log).", "Chop 20 Birch Logs.", 16, 25, "rew_c_01", Material.BIRCH_LOG);
        add("q_nb_03", GuildRank.F, GuildQuestType.CHOP_WOOD, "SPRUCE_LOG", 20, "Đốn Gỗ Vân Sam", "Spruce Timber", "Chặt 20 khúc Gỗ Vân Sam (Spruce Log).", "Chop 20 Spruce Logs.", 18, 28, "rew_c_02", Material.SPRUCE_LOG);
        add("q_nb_04", GuildRank.F, GuildQuestType.MINE_BLOCK, "DIRT_SAND", 48, "San Lấp Nền Móng", "Foundation Digging", "Đào 48 khối Đất, Cát hoặc Sỏi.", "Dig 48 Dirt, Sand, or Gravel blocks.", 15, 22, "rew_m_08", Material.IRON_SHOVEL);
        add("q_nb_05", GuildRank.F, GuildQuestType.MINE_BLOCK, "COAL_ORE", 12, "Nhóm Lửa Trại Đêm", "Campfire Coal", "Khai thác 12 quặng Than đá.", "Mine 12 Coal Ore.", 16, 25, "rew_c_01", Material.TORCH);
        add("q_nb_06", GuildRank.F, GuildQuestType.MINE_BLOCK, "COPPER_ORE", 12, "Đào Đồng Khởi Nghiệp", "Starter Copper", "Khai thác 12 quặng Đồng.", "Mine 12 Copper Ore.", 16, 25, "rew_c_02", Material.COPPER_INGOT);
        add("q_nb_07", GuildRank.F, GuildQuestType.MINE_BLOCK, "STONE", 32, "Khai Đá Xây Tường", "Wall Cobblestone", "Đào 32 khối Đá hoặc Đá Cuội.", "Mine 32 Stone or Cobblestone.", 15, 24, "rew_t_01", Material.COBBLESTONE);
        add("q_nb_08", GuildRank.F, GuildQuestType.KILL_MOB, "ZOMBIE", 6, "Vệ Binh Cổng Làng", "Village Gate Guard", "Hạ gục 6 Zombie quanh khu dân cư.", "Slay 6 Zombies near settlements.", 16, 25, "rew_c_01", Material.WOODEN_SWORD);
        add("q_nb_09", GuildRank.F, GuildQuestType.KILL_MOB, "SKELETON", 6, "Dẹp Xương Đêm Khuya", "Midnight Bones", "Hạ gục 6 Skeleton ngoài đồng.", "Slay 6 Skeletons in the open.", 16, 25, "rew_c_02", Material.ARROW);
        add("q_nb_10", GuildRank.F, GuildQuestType.KILL_MOB, "SPIDER", 6, "Diệt Nhện Rừng Thưa", "Forest Edge Spiders", "Hạ gục 6 Nhện ngoài bìa rừng.", "Slay 6 Spiders at the forest edge.", 16, 25, "rew_m_01", Material.STRING);
        add("q_nb_11", GuildRank.F, GuildQuestType.KILL_MOB, "ANY_WILD", 8, "Khởi Động Kiếm Thuật", "First Hunt Warmup", "Tiêu diệt 8 quái vật bất kỳ.", "Slay 8 wild monsters of any kind.", 18, 28, "rew_c_02", Material.STONE_SWORD);
        add("q_nb_12", GuildRank.F, GuildQuestType.DELIVER_ITEM, "COBBLESTONE", 64, "Cung Cấp Đá Cuội", "Cobblestone Delivery", "Giao nộp 64 Đá Cuội cho đội sửa đường.", "Deliver 64 Cobblestone to road builders.", 16, 25, "rew_c_01", Material.COBBLESTONE);
        add("q_nb_13", GuildRank.F, GuildQuestType.DELIVER_ITEM, "OAK_PLANKS", 48, "Ván Gỗ Đóng Thùng", "Crate Planks Order", "Giao nộp 48 Ván Gỗ Sồi cho kho Hội.", "Deliver 48 Oak Planks to Guild storage.", 16, 25, "rew_c_02", Material.OAK_PLANKS);
        add("q_nb_14", GuildRank.F, GuildQuestType.DELIVER_ITEM, "WHITE_WOOL", 12, "Len Trắng May Chăn", "White Wool Bedding", "Giao nộp 12 Len Trắng cho khu nghỉ ngơi.", "Deliver 12 White Wool to the Guild inn.", 18, 28, "rew_m_08", Material.WHITE_WOOL);
        add("q_nb_15", GuildRank.F, GuildQuestType.DELIVER_ITEM, "APPLE", 8, "Trái Cây Tươi Mát", "Fresh Apples Order", "Giao nộp 8 Quả Táo đỏ cho bếp ăn.", "Deliver 8 Apples to the Guild kitchen.", 18, 28, "rew_t_03", Material.APPLE);
        add("q_nb_16", GuildRank.F, GuildQuestType.DELIVER_ITEM, "SUGAR_CANE", 24, "Mía Ngọt Tiếp Sức", "Sweet Cane Supply", "Giao nộp 24 cây Mía cho thợ làm giấy.", "Deliver 24 Sugar Cane for scroll paper.", 18, 28, "rew_c_03", Material.SUGAR_CANE);
        add("q_nb_17", GuildRank.F, GuildQuestType.DELIVER_ITEM, "COAL", 16, "Than Sưởi Ấm Lò", "Hearth Coal Delivery", "Giao nộp 16 Than đá cho lò sưởi Hội.", "Deliver 16 Coal to the Guild hearth.", 18, 28, "rew_c_03", Material.COAL);
        add("q_nb_18", GuildRank.F, GuildQuestType.HARVEST_CROP, "BEETROOT", 16, "Thu Hoạch Củ Dền", "Beetroot Harvest", "Thu hoạch 16 bụi Củ Dền đỏ.", "Harvest 16 Beetroot crops.", 18, 28, "rew_c_02", Material.BEETROOT);
        add("q_nb_19", GuildRank.F, GuildQuestType.HARVEST_CROP, "WHEAT", 12, "Gặt Lúa Mì Tân Binh", "Novice Wheat Reaping", "Thu hoạch 12 bụi Lúa Mì chín.", "Harvest 12 ripe Wheat crops.", 15, 24, "rew_c_01", Material.WHEAT);
        add("q_nb_20", GuildRank.F, GuildQuestType.SMELT_OR_CRAFT, "CRAFT", 6, "Chế Tạo Dụng Cụ Cơ Bản", "Basic Toolmaking", "Chế tạo 6 lần trên bàn chế tạo.", "Craft 6 items at a Crafting Table.", 16, 25, "rew_c_01", Material.CRAFTING_TABLE);
        add("q_nb_21", GuildRank.F, GuildQuestType.SMELT_OR_CRAFT, "SMELT", 10, "Nung Chín Thực Phẩm", "Campfire Cooking", "Lấy 10 vật phẩm đã nung chín từ Lò Nung.", "Take 10 smelted items from a Furnace.", 18, 28, "rew_m_01", Material.FURNACE);
        add("q_nb_22", GuildRank.F, GuildQuestType.FISH_CATCH, "ANY_FISH", 3, "Thử Cần Câu Mới", "First Catch", "Câu thành công 3 con cá.", "Catch 3 fish with a Fishing Rod.", 18, 28, "rew_m_02", Material.COD);
        add("q_nb_23", GuildRank.F, GuildQuestType.EXPLORE_DISTANCE, "WALK", 300, "Dạo Quanh Vùng Đất Mới", "Neighborhood Stroll", "Đi bộ khám phá 300 block quanh thế giới.", "Walk 300 blocks exploring the surroundings.", 15, 24, "rew_c_01", Material.LEATHER_BOOTS);
        add("q_nb_24", GuildRank.F, GuildQuestType.VISIT_BIOME, "PLAINS", 1, "Khảo Sát Thảo Nguyên", "Plains Survey", "Đặt chân tới vùng Đồng Bằng (Plains / Meadow).", "Visit a Plains or Meadow biome.", 16, 25, "rew_c_02", Material.GRASS_BLOCK);
        add("q_nb_25", GuildRank.F, GuildQuestType.VISIT_BIOME, "RIVER", 1, "Khảo Sát Dòng Sông", "Riverbank Scout", "Đặt chân tới bờ Sông (River).", "Visit a River biome.", 16, 25, "rew_m_08", Material.WATER_BUCKET);

        // Rank E newbie expansion (15 quests)
        add("q_nb_26", GuildRank.E, GuildQuestType.KILL_MOB, "ANY_WILD", 25, "Tuần Tra Mở Rộng", "Extended Wild Patrol", "Hạ gục 25 quái vật ngoài tự nhiên.", "Slay 25 wild monsters.", 30, 50, "rew_c_05", Material.IRON_SWORD);
        add("q_nb_27", GuildRank.E, GuildQuestType.KILL_MOB, "ZOMBIE", 18, "Truy Quét Bầy Xác Sống", "Zombie Horde Sweep", "Tiêu diệt 18 Zombie ngoài thế giới.", "Slay 18 Zombies.", 28, 48, "rew_m_09", Material.IRON_HELMET);
        add("q_nb_28", GuildRank.E, GuildQuestType.KILL_MOB, "SKELETON", 18, "Bẻ Gãy Cung Xương", "Shatter Bone Bows", "Tiêu diệt 18 Skeleton ngoài thế giới.", "Slay 18 Skeletons.", 28, 48, "rew_t_01", Material.BOW);
        add("q_nb_29", GuildRank.E, GuildQuestType.MINE_BLOCK, "IRON_ORE", 16, "Đào Sắt Rèn Giáp", "Armor Iron Mining", "Khai thác 16 quặng Sắt.", "Mine 16 Iron Ore.", 28, 48, "rew_c_05", Material.IRON_PICKAXE);
        add("q_nb_30", GuildRank.E, GuildQuestType.MINE_BLOCK, "COAL_ORE", 36, "Kho Than Dự Trữ", "Coal Stockpile", "Khai thác 36 quặng Than đá.", "Mine 36 Coal Ore.", 28, 46, "rew_t_06", Material.COAL_BLOCK);
        add("q_nb_31", GuildRank.E, GuildQuestType.DELIVER_ITEM, "COOKED_BEEF", 16, "Bít Tết Cho Đội Tuần Tra", "Patrol Rations", "Giao nộp 16 Thịt Bò Nướng cho Hội.", "Deliver 16 Cooked Beef to the Guild.", 30, 50, "rew_c_06", Material.COOKED_BEEF);
        add("q_nb_32", GuildRank.E, GuildQuestType.DELIVER_ITEM, "BREAD", 24, "Bánh Mì Hành Quân", "Marching Bread", "Giao nộp 24 ổ Bánh Mì cho đội trinh sát.", "Deliver 24 Bread to Guild scouts.", 26, 44, "rew_m_03", Material.BREAD);
        add("q_nb_33", GuildRank.E, GuildQuestType.DELIVER_ITEM, "COPPER_INGOT", 32, "Thỏi Đồng Chế Tác", "Copper Ingot Shipment", "Giao nộp 32 Thỏi Đồng cho xưởng cơ khí.", "Deliver 32 Copper Ingots to the workshop.", 28, 48, "rew_m_04", Material.COPPER_INGOT);
        add("q_nb_34", GuildRank.E, GuildQuestType.DELIVER_ITEM, "ROTTEN_FLESH", 40, "Thanh Lý Thịt Thối Lớn", "Bulk Rotten Flesh", "Giao nộp 40 Thịt Thối (thường hoặc đột biến).", "Deliver 40 Rotten Flesh.", 30, 50, "rew_c_06", Material.ROTTEN_FLESH);
        add("q_nb_35", GuildRank.E, GuildQuestType.HARVEST_CROP, "WHEAT", 40, "Đại Thu Hoạch Lúa Mì", "Grand Wheat Harvest", "Thu hoạch 40 bụi Lúa Mì.", "Harvest 40 Wheat crops.", 28, 46, "rew_t_03", Material.HAY_BLOCK);
        add("q_nb_36", GuildRank.E, GuildQuestType.HARVEST_CROP, "CARROT", 36, "Vườn Cà Rốt Bội Thu", "Bountiful Carrots", "Thu hoạch 36 bụi Cà Rốt.", "Harvest 36 Carrot crops.", 28, 46, "rew_c_05", Material.GOLDEN_CARROT);
        add("q_nb_37", GuildRank.E, GuildQuestType.CHOP_WOOD, "ANY_LOG", 48, "Cung Ứng Gỗ Xây Dựng", "Construction Lumber", "Chặt 48 khúc Gỗ bất kỳ.", "Chop 48 Logs of any type.", 28, 46, "rew_g_06", Material.IRON_AXE);
        add("q_nb_38", GuildRank.E, GuildQuestType.FISH_CATCH, "ANY_FISH", 10, "Chuyến Ra Khơi Nhỏ", "Coastal Fishing Trip", "Câu thành công 10 lần.", "Catch 10 fish or treasures.", 30, 52, "rew_r_01", Material.SALMON);
        add("q_nb_39", GuildRank.E, GuildQuestType.SMELT_OR_CRAFT, "CRAFT", 24, "Xưởng Chế Tạo Nhộn Nhịp", "Busy Workbench", "Chế tạo 24 lần trên bàn chế tạo.", "Craft 24 items.", 28, 46, "rew_c_15", Material.CRAFTING_TABLE);
        add("q_nb_40", GuildRank.E, GuildQuestType.VISIT_BIOME, "MOUNTAIN", 1, "Chinh Phục Đỉnh Đồi", "Highland Climb", "Đặt chân tới vùng Núi hoặc Đồi cao (Hills / Peaks).", "Visit a Mountain, Windswept Hills, or Peaks biome.", 32, 55, "rew_g_02", Material.STONE);

        // 9. RANK PROMOTION EXAMS (6)
        addPromo("promo_f_to_e", GuildRank.F, GuildQuestType.KILL_MOB, "ANY_WILD", 20, "Bài Thi Thăng Hạng [F → E]", "Promotion Exam [F → E]", "Hạ gục 20 quái vật ngoài tự nhiên để chứng minh thực lực Tân Binh.", "Slay 20 wild monsters to prove your readiness for Rank E.", 80, "rew_m_12", Material.IRON_INGOT);
        addPromo("promo_e_to_d", GuildRank.E, GuildQuestType.DELIVER_ITEM, "IRON_INGOT", 32, "Bài Thi Thăng Hạng [E → D]", "Promotion Exam [E → D]", "Thu thập và nộp 32 Phôi Sắt cho Quầy Tiếp Tân để nhận Thẻ Chính Thức [D].", "Deliver 32 Iron Ingots to Reception to earn Official Rank [D].", 130, "rew_m_13", Material.COPPER_INGOT);
        addPromo("promo_d_to_c", GuildRank.D, GuildQuestType.KILL_MOB, "ENDERMAN", 10, "Bài Thi Thăng Hạng [D → C]", "Promotion Exam [D → C]", "Tiêu diệt 10 Enderman ngoài thế giới để lên bậc Kỳ Cựu [C].", "Slay 10 Endermen to earn Veteran Rank [C].", 200, "rew_g_22", Material.LAPIS_LAZULI);
        addPromo("promo_c_to_b", GuildRank.C, GuildQuestType.KILL_MOB, "WITHER_SKELETON", 12, "Bài Thi Thăng Hạng [C → B]", "Promotion Exam [C → B]", "Chinh phục Nether bằng cách hạ 12 Wither Skeleton để lên bậc Tinh Anh [B].", "Slay 12 Wither Skeletons in the Nether to earn Elite Rank [B].", 300, "rew_m_14", Material.AMETHYST_SHARD);
        addPromo("promo_b_to_a", GuildRank.B, GuildQuestType.GATE_COMBAT, "GATE_BOSS", 2, "Bài Thi Thăng Hạng [B → A]", "Promotion Exam [B → A]", "Hạ gục 2 Boss Cánh Cổng để chứng minh đẳng cấp Bậc Thầy [A].", "Defeat 2 Gate Dungeon Bosses to earn Master Rank [A].", 450, "rew_r_11", Material.GOLD_INGOT);
        addPromo("promo_a_to_s", GuildRank.A, GuildQuestType.GATE_COMBAT, "TIER5_BOSS", 1, "Bài Thi Thăng Hạng [A → S]", "Promotion Exam [A → S]", "Chinh phục Chúa Tể Vực Thẳm Tầng 5 để ghi tên vào hàng ngũ Huyền Thoại [S]!", "Defeat the Floor 5 Abyssal Sovereign to ascend to Guild Legend [S]!", 700, "rew_m_15", Material.NETHER_STAR);
    }

    public GuildQuest getById(String id) { return quests.get(id); }
    public int regularSize() { return regularQuests.size(); }
    public int totalSize() { return quests.size(); }

    public List<GuildQuest> rollBoardForRank(GuildRank rank, int count) {
        return rollBoardForRank(rank, count, Collections.emptySet());
    }

    public List<GuildQuest> rollBoardForRank(GuildRank rank, int count, java.util.Collection<String> excludeIds) {
        GuildRank r = rank == null ? GuildRank.F : rank;
        java.util.Set<String> excluded = excludeIds == null ? Collections.emptySet() : new java.util.HashSet<>(excludeIds);
        List<GuildQuest> fresh = new ArrayList<>();
        List<GuildQuest> fallback = new ArrayList<>();
        for (GuildQuest q : regularQuests) {
            if (q.getMinRank().getTier() <= r.getTier()) {
                fallback.add(q);
                if (!excluded.contains(q.getId())) {
                    fresh.add(q);
                }
            }
        }
        Collections.shuffle(fresh);
        Collections.shuffle(fallback);

        List<GuildQuest> picked = new ArrayList<>();
        java.util.Set<String> pickedIds = new java.util.HashSet<>();
        java.util.Map<GuildQuestType, Integer> typeCounts = new java.util.HashMap<>();

        // Pass 1: diversify categories (max 2 per GuildQuestType) from non-repeated pool
        for (GuildQuest q : fresh) {
            if (picked.size() >= count) break;
            int tc = typeCounts.getOrDefault(q.getType(), 0);
            if (tc < 2 && pickedIds.add(q.getId())) {
                picked.add(q);
                typeCounts.put(q.getType(), tc + 1);
            }
        }
        // Pass 2: fill remaining from non-repeated pool
        for (GuildQuest q : fresh) {
            if (picked.size() >= count) break;
            if (pickedIds.add(q.getId())) {
                picked.add(q);
            }
        }
        // Pass 3: fallback if eligible pool was smaller than count
        for (GuildQuest q : fallback) {
            if (picked.size() >= count) break;
            if (pickedIds.add(q.getId())) {
                picked.add(q);
            }
        }
        return picked;
    }
}
