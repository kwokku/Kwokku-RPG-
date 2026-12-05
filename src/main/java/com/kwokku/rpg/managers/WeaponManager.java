package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.ElementalBowType;
import com.kwokku.rpg.models.ItemRarity;
import com.kwokku.rpg.models.GuildRank;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.models.RingRelicType;
import com.kwokku.rpg.models.StaffType;
import org.bukkit.entity.Player;
import com.kwokku.rpg.models.SpellBookType;
import com.kwokku.rpg.models.SwordSkillBookType;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

public final class WeaponManager {

    private final KwokkuRPG plugin;

    public WeaponManager(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    public ItemStack createStarterSword(boolean english) {
        return createRpgSword(ItemRarity.COMMON, 0, english,
                english ? "&6&l⚔ Starter Sword" : plugin.getConfig().getString("weapon.base-name", "&6&l⚔ Kiếm Tân Thủ"),
                null);
    }

    public ItemStack createRpgSword(ItemRarity rarity, int enhanceLevel, boolean english, String customBaseName) {
        return createRpgSword(rarity, enhanceLevel, english, customBaseName, null);
    }

    public ItemStack createRpgSword(
            ItemRarity rarity,
            int enhanceLevel,
            boolean english,
            String customBaseName,
            SwordSkillBookType boundSkill
    ) {
        Material mat = switch (rarity) {
            case COMMON -> Material.IRON_SWORD;
            case UNCOMMON, RARE -> Material.DIAMOND_SWORD;
            default -> Material.NETHERITE_SWORD;
        };
        double baseDmg = plugin.getConfig().getDouble("weapon.initial-base-damage", 6.0) * rarity.getStatMultiplier()
                + enhanceLevel * plugin.getConfig().getDouble("weapon.damage-per-enhance", 1.8);
        double skillDmg = plugin.getConfig().getDouble("weapon.initial-skill-damage", 8.0) * rarity.getStatMultiplier()
                + enhanceLevel * plugin.getConfig().getDouble("weapon.skill-damage-per-enhance", 2.5);

        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            String baseName = customBaseName != null ? customBaseName
                    : (rarity.getColor() + (english ? "⚔ RPG Blade" : "⚔ Thần Kiếm RPG"));
            meta.displayName(ColorUtil.toComponent(baseName + " &e[+" + enhanceLevel + "]"));
            List<String> lore = new ArrayList<>();
            lore.add("&8&m-----------------------------");
            lore.add(english ? "&e&lWEAPON STATS" : "&e&lCHỈ SỐ VŨ KHÍ");
            lore.add((english ? "&7• Rarity: " : "&7• Phẩm chất: ") + rarity.getDisplayName(english));
            lore.add(String.format(english ? "&7• Physical Damage: &c%.1f" : "&7• Sát thương vật lý: &c%.1f", baseDmg));
            lore.add(" ");
            lore.add(english ? "&b&lSKILL 1 [Right-Click]: &dSword Beam" : "&b&lCHIÊU 1 [Chuột Phải]: &dKiếm Khí Hắc Ám");
            lore.add(String.format(english ? "&7• Skill Damage: &d%.1f" : "&7• Sát thương phép: &d%.1f", skillDmg));
            lore.add(english ? "&7• Mana: &b15 &8| &7Range: &e12m &8| &7CD: &e3.0s" : "&7• Mana: &b15 &8| &7Tầm: &e12m &8| &7Hồi chiêu: &e3.0s");
            lore.add(" ");
            if (boundSkill != null) {
                lore.add((english ? "&c&lSKILL 2 [Shift + Right-Click]: " : "&c&lCHIÊU 2 [Shift + Chuột Phải]: ") + boundSkill.getName(english));
                lore.add(String.format(english ? "&7• Skill Damage: &d%.1f" : "&7• Sát thương chiêu: &d%.1f", skillDmg * boundSkill.getDamageMultiplier()));
                lore.add(String.format(english ? "&7• Mana: &b%.0f &8| &7CD: &e%.1fs" : "&7• Mana: &b%.0f &8| &7Hồi chiêu: &e%.1fs", boundSkill.getManaCost(), boundSkill.getCooldownSeconds()));
                lore.add("&7• " + boundSkill.getDescription(english));
            }
            lore.add(" ");
            lore.add(english ? "&d&lSPECIAL ATTRIBUTES" : "&d&lTHUỘC TÍNH ĐẶC BIỆT");
            int bonusDmgPct = Math.max(0, (rarity.getRank() - 1) * 6 + enhanceLevel * 3);
            int bonusHp = Math.max(0, (rarity.getRank() - 1) * 2 + enhanceLevel);
            if (bonusHp > 0) {
                lore.add(english ? "&7• Bonus Health: &c+" + bonusHp + " HP" : "&7• Máu tối đa: &c+" + bonusHp + " HP");
            }
            if (bonusDmgPct > 0) {
                lore.add(english ? "&7• Physical Damage: &e+" + bonusDmgPct + "%" : "&7• Sát thương vật lý: &e+" + bonusDmgPct + "%");
            }
            lore.add((english ? "&7• Enhance Tier: &e+" : "&7• Cấp cường hóa: &e+") + enhanceLevel);
            lore.add("&8&m-----------------------------");
            int sellSilver = Math.max(1, rarity.getRank());
            lore.add(english ? "&7Durability: &a100% &7(/k suado to repair)" : "&7Độ bền hiện tại: &a100% &7(/k suado để sửa)");
            lore.add(english ? "&7Shop Sell Value: &f" + sellSilver + " Silver" : "&7Giá bán Shop: &f" + sellSilver + " Hạt Bạc");
            lore.add(english ? "&8Use /k nangcap to enhance" : "&8Dùng /k nangcap để cường hóa");
            meta.lore(ColorUtil.toLore(lore));
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);

            Enchantment sharp = CompatUtil.resolveEnchantment("sharpness");
            if (sharp != null && enhanceLevel > 0) {
                meta.addEnchant(sharp, Math.min(10, enhanceLevel), true);
            }

            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(plugin.getKeys().itemType, PersistentDataType.STRING, "SWORD");
            pdc.set(plugin.getKeys().rarity, PersistentDataType.STRING, rarity.name());
            pdc.set(plugin.getKeys().enhanceLevel, PersistentDataType.INTEGER, enhanceLevel);
            pdc.set(plugin.getKeys().baseDamage, PersistentDataType.DOUBLE, baseDmg);
            pdc.set(plugin.getKeys().skillDamage, PersistentDataType.DOUBLE, skillDmg);
            if (bonusHp > 0) {
                pdc.set(plugin.getKeys().swordBonusHp, PersistentDataType.DOUBLE, (double) bonusHp);
            }
            if (bonusDmgPct > 0) {
                pdc.set(plugin.getKeys().swordBonusDmgPct, PersistentDataType.DOUBLE, (double) bonusDmgPct);
            }
            if (boundSkill != null) {
                pdc.set(plugin.getKeys().swordSkill, PersistentDataType.STRING, boundSkill.getId());
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack[] createStarterArmor(boolean english) {
        return new ItemStack[]{
                createRpgArmor(Material.IRON_BOOTS, ItemRarity.COMMON, 0, english),
                createRpgArmor(Material.IRON_LEGGINGS, ItemRarity.COMMON, 0, english),
                createRpgArmor(Material.IRON_CHESTPLATE, ItemRarity.COMMON, 0, english),
                createRpgArmor(Material.IRON_HELMET, ItemRarity.COMMON, 0, english)
        };
    }

    public ItemStack createRpgArmor(Material material, ItemRarity rarity, int enhanceLevel, boolean english) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            String pieceVi = switch (material) {
                case IRON_HELMET, DIAMOND_HELMET, NETHERITE_HELMET -> "Mũ Giáp RPG";
                case IRON_CHESTPLATE, DIAMOND_CHESTPLATE, NETHERITE_CHESTPLATE -> "Áo Giáp RPG";
                case IRON_LEGGINGS, DIAMOND_LEGGINGS, NETHERITE_LEGGINGS -> "Quần Giáp RPG";
                default -> "Giày Giáp RPG";
            };
            String pieceEn = switch (material) {
                case IRON_HELMET, DIAMOND_HELMET, NETHERITE_HELMET -> "RPG Helmet";
                case IRON_CHESTPLATE, DIAMOND_CHESTPLATE, NETHERITE_CHESTPLATE -> "RPG Chestplate";
                case IRON_LEGGINGS, DIAMOND_LEGGINGS, NETHERITE_LEGGINGS -> "RPG Leggings";
                default -> "RPG Boots";
            };
            meta.displayName(ColorUtil.toComponent(rarity.getColor() + "🛡 " + (english ? pieceEn : pieceVi) + " &e[+" + enhanceLevel + "]"));
            int sellSilver = Math.max(1, rarity.getRank());
            int defBonus = Math.max(1, rarity.getRank() + enhanceLevel);
            List<String> lore = List.of(
                    "&8&m-----------------------------",
                    english ? "&e&lARMOR STATS" : "&e&lCHỈ SỐ GIÁP",
                    (english ? "&7• Rarity: " : "&7• Phẩm chất: ") + rarity.getDisplayName(english),
                    (english ? "&7• RPG Defense Rating: &b+" : "&7• Điểm phòng thủ RPG: &b+") + defBonus,
                    (english ? "&7• Enhance Tier: &e+" : "&7• Cấp cường hóa: &e+") + enhanceLevel,
                    "&8&m-----------------------------",
                    english ? "&7Durability: &a100% &7(/k suado to repair)" : "&7Độ bền hiện tại: &a100% &7(/k suado để sửa)",
                    english ? "&7Shop Sell Value: &f" + sellSilver + " Silver" : "&7Giá bán Shop: &f" + sellSilver + " Hạt Bạc",
                    english ? "&8Use /k nangcap to enhance" : "&8Dùng /k nangcap để cường hóa"
            );
            meta.lore(ColorUtil.toLore(lore));
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
            Enchantment prot = CompatUtil.resolveEnchantment("protection");
            if (prot != null) {
                meta.addEnchant(prot, Math.min(8, Math.max(1, rarity.getRank() + enhanceLevel / 2)), true);
            }
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(plugin.getKeys().itemType, PersistentDataType.STRING, "ARMOR");
            pdc.set(plugin.getKeys().rarity, PersistentDataType.STRING, rarity.name());
            pdc.set(plugin.getKeys().enhanceLevel, PersistentDataType.INTEGER, enhanceLevel);
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack createMagicStaff(ItemRarity rarity, SpellBookType boundSpell, boolean english) {
        ItemStack item = new ItemStack(Material.BLAZE_ROD);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toComponent(rarity.getColor() + (english ? "🪄 Ancient Magic Staff" : "🪄 Pháp Trượng Cổ Đại")));
            List<String> lore = new ArrayList<>();
            lore.add("&8&m-----------------------------");
            lore.add(english ? "&e&lSTAFF STATS" : "&e&lCHỈ SỐ PHÁP TRƯỢNG");
            lore.add((english ? "&7• Rarity: " : "&7• Phẩm chất: ") + rarity.getDisplayName(english));
            lore.add(String.format(english ? "&7• Spell Multiplier: &d%.2fx" : "&7• Khuếch đại sát thương phép: &d%.2fx", 1.25 * rarity.getStatMultiplier()));
            lore.add(" ");
            if (boundSpell != null) {
                lore.add((english ? "&b&lSKILL 1 [Right-Click]: " : "&b&lCHIÊU 1 [Chuột Phải]: ") + boundSpell.getName(english));
                lore.add("&7• " + boundSpell.getDescription(english));
                lore.add(String.format(english ? "&7• Mana: &b%.0f &8| &7CD: &e%.1fs" : "&7• Mana: &b%.0f &8| &7Hồi chiêu: &e%.1fs", boundSpell.getManaCost(), boundSpell.getCooldownSeconds()));
            } else {
                lore.add(english ? "&b&lSKILL 1 [Right-Click]: &8Empty Spell Slot" : "&b&lCHIÊU 1 [Chuột Phải]: &8Chưa ép Sách Phép");
                lore.add(english ? "&7• Infuse a Spellbook at &b/k nangcap" : "&7• Ép Sách Phép tại &b/k nangcap");
            }
            lore.add("&8&m-----------------------------");
            lore.add(english ? "&7Shop Sell Value: &f" + Math.max(1, rarity.getRank()) + " Silver" : "&7Giá bán Shop: &f" + Math.max(1, rarity.getRank()) + " Hạt Bạc");
            lore.add(english ? "&8Use /k nangcap to infuse spells" : "&8Dùng /k nangcap để ép Sách Phép");
            meta.lore(ColorUtil.toLore(lore));
            Enchantment unb = CompatUtil.resolveEnchantment("unbreaking");
            if (unb != null) {
                meta.addEnchant(unb, 1, true);
            }
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(plugin.getKeys().itemType, PersistentDataType.STRING, "STAFF");
            pdc.set(plugin.getKeys().rarity, PersistentDataType.STRING, rarity.name());
            if (boundSpell != null) {
                pdc.set(plugin.getKeys().staffSpell, PersistentDataType.STRING, boundSpell.getId());
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack createSpellBook(SpellBookType type, boolean english) {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toComponent(type.getName(english)));
            List<String> lore = List.of(
                    "&8&m-------------------------",
                    english ? "&7Type: &dAncient Spellbook" : "&7Loại: &dSách Phép Cổ Đại",
                    "&7• " + type.getDescription(english),
                    String.format("&7• Mana: &b%.0f &8| &7CD: &e%.1fs", type.getManaCost(), type.getCooldownSeconds()),
                    "&8&m-------------------------",
                    english ? "&e▸ Infuse onto Staff at /k nangcap or Right-Click to cast!"
                            : "&e▸ Ép lên Pháp Trượng tại /k nangcap hoặc Chuột Phải thi triển!"
            );
            meta.lore(ColorUtil.toLore(lore));
            meta.getPersistentDataContainer().set(plugin.getKeys().itemType, PersistentDataType.STRING, "SPELLBOOK");
            meta.getPersistentDataContainer().set(plugin.getKeys().spellBookType, PersistentDataType.STRING, type.getId());
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack createSwordSkillBook(SwordSkillBookType type, boolean english) {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toComponent(type.getName(english)));
            List<String> lore = List.of(
                    "&8&m-------------------------",
                    english ? "&7Type: &6Sword Skill Book" : "&7Loại: &6Sách Kỹ Năng Kiếm",
                    "&7• " + type.getDescription(english),
                    String.format("&7• Mana: &b%.0f &8| &7CD: &e%.1fs &8| &cDMG: &fx%.2f",
                            type.getManaCost(), type.getCooldownSeconds(), type.getDamageMultiplier()),
                    "&8&m-------------------------",
                    english ? "&e▸ Infuse onto RPG Sword at /k nangcap or Right-Click to cast!"
                            : "&e▸ Ép lên Kiếm RPG tại /k nangcap hoặc Chuột Phải thi triển!"
            );
            meta.lore(ColorUtil.toLore(lore));
            meta.getPersistentDataContainer().set(plugin.getKeys().itemType, PersistentDataType.STRING, "SWORD_SKILL_BOOK");
            meta.getPersistentDataContainer().set(plugin.getKeys().swordSkillBookType, PersistentDataType.STRING, type.getId());
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack createElementalBow(ElementalBowType type, ItemRarity rarity, boolean english) {
        ItemStack item = new ItemStack(Material.BOW);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toComponent(type.getName(english)));
            List<String> lore = List.of(
                    "&8&m-----------------------------",
                    english ? "&e&lELEMENTAL BOW STATS" : "&e&lCHỈ SỐ CUNG NGUYÊN TỐ",
                    (english ? "&7• Rarity: " : "&7• Phẩm chất: ") + rarity.getDisplayName(english),
                    " ",
                    (english ? "&b&lSKILL 1 [Shoot]: " : "&b&lCHIÊU 1 [Bắn Cung]: ") + type.getName(english),
                    "&7• " + type.getDescription(english),
                    "&8&m-----------------------------",
                    english ? "&7Durability: &a100% &7(/k suado to repair)" : "&7Độ bền hiện tại: &a100% &7(/k suado để sửa)",
                    english ? "&7Shop Sell Value: &f" + Math.max(1, rarity.getRank()) + " Silver" : "&7Giá bán Shop: &f" + Math.max(1, rarity.getRank()) + " Hạt Bạc"
            );
            meta.lore(ColorUtil.toLore(lore));
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
            Enchantment power = CompatUtil.resolveEnchantment("power");
            if (power != null) {
                meta.addEnchant(power, Math.min(6, Math.max(1, rarity.getRank())), true);
            }
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(plugin.getKeys().itemType, PersistentDataType.STRING, "BOW");
            pdc.set(plugin.getKeys().rarity, PersistentDataType.STRING, rarity.name());
            pdc.set(plugin.getKeys().bowType, PersistentDataType.STRING, type.getId());
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack createRing(ItemRarity rarity, boolean english) {
        String[] types = {"HEALTH", "MANA", "DAMAGE", "DEFENSE", "LUCK"};
        String bonusType = types[ThreadLocalRandom.current().nextInt(types.length)];
        return createSpecificRing(bonusType, rarity, english);
    }

    public ItemStack createSpecificRing(String bonusType, ItemRarity rarity, boolean english) {
        String normType = bonusType == null ? "HEALTH" : bonusType.toUpperCase();
        double value = switch (normType) {
            case "HEALTH" -> 2.0 * rarity.getRank();
            case "MANA" -> 15.0 * rarity.getRank();
            case "DAMAGE" -> 3.0 * rarity.getRank();
            case "DEFENSE" -> 2.0 * rarity.getRank();
            default -> 4.0 * rarity.getRank();
        };
        String nameVi = switch (normType) {
            case "HEALTH" -> "💍 Nhẫn Sinh Mệnh";
            case "MANA" -> "💍 Nhẫn Ma Lực";
            case "DAMAGE" -> "💍 Nhẫn Cuồng Sát";
            case "DEFENSE" -> "💍 Nhẫn Thiết Giáp";
            default -> "💍 Nhẫn Tài Lộc";
        };
        String nameEn = switch (normType) {
            case "HEALTH" -> "💍 Vitality Ring";
            case "MANA" -> "💍 Arcane Mana Ring";
            case "DAMAGE" -> "💍 Berserker Ring";
            case "DEFENSE" -> "💍 Bastion Ring";
            default -> "💍 Fortune Ring";
        };
        String statVi = switch (normType) {
            case "HEALTH" -> "+" + (int) value + " Máu tối đa";
            case "MANA" -> "+" + (int) value + " Mana tối đa";
            case "DAMAGE" -> "+" + (int) value + "% Sát thương";
            case "DEFENSE" -> "+" + (int) value + "% Phòng thủ";
            default -> "+" + (int) value + "% May mắn";
        };
        String statEn = switch (normType) {
            case "HEALTH" -> "+" + (int) value + " Max HP";
            case "MANA" -> "+" + (int) value + " Max Mana";
            case "DAMAGE" -> "+" + (int) value + "% Damage";
            case "DEFENSE" -> "+" + (int) value + "% Defense";
            default -> "+" + (int) value + "% Luck";
        };

        ItemStack item = new ItemStack(Material.AMETHYST_SHARD);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toComponent(rarity.getColor() + (english ? nameEn : nameVi)));
            meta.lore(ColorUtil.toLore(List.of(
                    "&8&m-------------------------",
                    (english ? "&7Rarity: " : "&7Phẩm chất: ") + rarity.getDisplayName(english),
                    "&a• " + (english ? statEn : statVi),
                    english ? "&e▸ Equip inside /k nhan" : "&e▸ Trang bị trong kho /k nhan",
                    "&8&m-------------------------"
            )));
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(plugin.getKeys().itemType, PersistentDataType.STRING, "RING");
            pdc.set(plugin.getKeys().rarity, PersistentDataType.STRING, rarity.name());
            pdc.set(plugin.getKeys().ringId, PersistentDataType.STRING, "ring_" + normType.toLowerCase());
            pdc.set(plugin.getKeys().ringBonusType, PersistentDataType.STRING, normType);
            pdc.set(plugin.getKeys().ringBonusValue, PersistentDataType.DOUBLE, value);
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack createEnhanceStone(int amount, boolean english) {
        ItemStack item = new ItemStack(Material.NETHER_STAR, Math.max(1, amount));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toComponent(english ? "&b&l✦ Weapon Enhance Stone" : "&b&l✦ Đá Cường Hóa Vũ Khí"));
            meta.lore(ColorUtil.toLore(List.of(
                    english ? "&7Used at &e/k nangcap &7to upgrade RPG gear." : "&7Dùng tại &e/k nangcap &7để cường hóa trang bị RPG."
            )));
            meta.getPersistentDataContainer().set(plugin.getKeys().itemType, PersistentDataType.STRING, "ENHANCE_STONE");
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack createProtectionCharm(int amount, boolean english) {
        ItemStack item = new ItemStack(Material.PAPER, Math.max(1, amount));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toComponent(english ? "&e&l📜 Enhance Protection Charm" : "&e&l📜 Bùa Bảo Hộ Cường Hóa"));
            meta.lore(ColorUtil.toLore(List.of(
                    english ? "&7Prevents gear breakage when enhancing fails." : "&7Chống vỡ trang bị khi cường hóa thất bại."
            )));
            meta.getPersistentDataContainer().set(plugin.getKeys().itemType, PersistentDataType.STRING, "PROTECT_CHARM");
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack createConsumable(String type, int amount, boolean english) {
        Material mat;
        String name;
        String desc;
        switch (type.toUpperCase()) {
            case "MANA_POTION" -> {
                mat = Material.EXPERIENCE_BOTTLE;
                name = english ? "&b&l🧪 Mana Elixir" : "&b&l🧪 Bình Hồi Mana";
                desc = english ? "&7Restores 60% Max Mana on right-click." : "&7Hồi ngay 60% Mana tối đa khi bấm Chuột Phải.";
            }
            case "DAMAGE_CHARM" -> {
                mat = Material.BLAZE_POWDER;
                name = english ? "&c&l🔥 Berserker Damage Charm" : "&c&l🔥 Bùa Cuồng Nộ (+25% Sát Thương)";
                desc = english ? "&7+25% Damage for 3 minutes on right-click." : "&7Tăng +25% sát thương trong 3 phút khi dùng.";
            }
            default -> {
                mat = Material.POTION;
                name = english ? "&c&l❤ Crimson Health Potion" : "&c&l❤ Bình Hồi Máu RPG";
                desc = english ? "&7Restores 50% Max HP on right-click." : "&7Hồi ngay 50% Máu tối đa khi bấm Chuột Phải.";
            }
        }
        ItemStack item = new ItemStack(mat, Math.max(1, amount));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toComponent(name));
            meta.lore(ColorUtil.toLore(List.of(desc)));
            meta.addItemFlags(ItemFlag.HIDE_ADDITIONAL_TOOLTIP);
            meta.getPersistentDataContainer().set(plugin.getKeys().itemType, PersistentDataType.STRING, "CONSUMABLE");
            meta.getPersistentDataContainer().set(plugin.getKeys().consumableType, PersistentDataType.STRING, type.toUpperCase());
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack createShopFoodItem(Material material, int amount, String viName, String enName, String viDesc, String enDesc, boolean english) {
        ItemStack item = new ItemStack(material, Math.max(1, amount));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toComponent(english ? enName : viName));
            meta.lore(ColorUtil.toLore(List.of("&7" + (english ? enDesc : viDesc))));
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack createElementalStaff(StaffType staffType, SpellBookType boundSpell, boolean english) {
        ItemStack item = new ItemStack(staffType.getMaterial());
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toComponent(staffType.getDisplayName(english)));
            List<String> lore = new ArrayList<>();
            lore.add("&8&m-----------------------------");
            lore.add(english ? "&e&lELEMENTAL STAFF STATS" : "&e&lCHỈ SỐ PHÁP TRƯỢNG NGUYÊN TỐ");
            lore.add((english ? "&7• Rarity: " : "&7• Phẩm chất: ") + staffType.getRarity().getDisplayName(english));
            lore.add((english ? "&7• Element: " : "&7• Nguyên tố: ") + staffType.getElementLabel(english));
            lore.add(" ");
            if (boundSpell != null) {
                lore.add((english ? "&b&lSKILL 1 [Right-Click]: " : "&b&lCHIÊU 1 [Chuột Phải]: ") + boundSpell.getName(english));
                lore.add("&7• " + boundSpell.getDescription(english));
                lore.add(String.format(english ? "&7• Mana: &b%.0f &8| &7CD: &e%.1fs" : "&7• Mana: &b%.0f &8| &7Hồi chiêu: &e%.1fs", boundSpell.getManaCost(), boundSpell.getCooldownSeconds()));
            } else {
                lore.add(english ? "&b&lSKILL 1 [Right-Click]: &8Empty Spell Slot" : "&b&lCHIÊU 1 [Chuột Phải]: &8Chưa ép Sách Phép");
                lore.add(english ? "&7• Infuse a Spellbook at &b/k nangcap" : "&7• Ép Sách Phép tại &b/k nangcap");
            }
            lore.add(" ");
            lore.add(english ? "&d&lSPECIAL ATTRIBUTES" : "&d&lTHUỘC TÍNH ĐẶC BIỆT");
            lore.add(String.format(english ? "&7• Magic Power: &d+%.0f%%" : "&7• Sát thương phép: &d+%.0f%%", staffType.getMagicDamageBonusPct()));
            lore.add(String.format(english ? "&7• Mana Regen: &b+%.1f/s" : "&7• Hồi Mana: &b+%.1f/s", staffType.getManaRegenBonus()));
            lore.add("&8&m-----------------------------");
            lore.add(english ? "&7Shop Sell Value: &f" + Math.max(1, staffType.getRarity().getRank()) + " Silver" : "&7Giá bán Shop: &f" + Math.max(1, staffType.getRarity().getRank()) + " Hạt Bạc");
            lore.add(english ? "&8Use /k nangcap to infuse spells" : "&8Dùng /k nangcap để ép Sách Phép");
            meta.lore(ColorUtil.toLore(lore));
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(plugin.getKeys().itemType, PersistentDataType.STRING, "STAFF");
            pdc.set(plugin.getKeys().legacyGearType, PersistentDataType.STRING, "STAFF");
            pdc.set(plugin.getKeys().rarity, PersistentDataType.STRING, staffType.getRarity().name());
            pdc.set(plugin.getKeys().staffElementId, PersistentDataType.STRING, staffType.getId());
            pdc.set(plugin.getKeys().legacyStaffId, PersistentDataType.STRING, staffType.getId());
            if (boundSpell != null) {
                pdc.set(plugin.getKeys().staffSpell, PersistentDataType.STRING, boundSpell.getId());
                pdc.set(plugin.getKeys().legacyInscribedSpell, PersistentDataType.STRING, boundSpell.getId());
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    public Optional<StaffType> getStaffType(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return Optional.empty();
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        String id = pdc.get(plugin.getKeys().staffElementId, PersistentDataType.STRING);
        if (id == null) id = pdc.get(plugin.getKeys().legacyStaffId, PersistentDataType.STRING);
        return StaffType.fromId(id);
    }

    public ItemStack createGuardianHelmet(boolean english) {
        return createNamedRpgArmor(Material.DIAMOND_HELMET, ItemRarity.RARE, 2,
                english ? "&b&l🛡 Guardian Helmet" : "&b&l🛡 Mũ Hộ Vệ Cổ Đại", english);
    }

    public ItemStack createGuardianChestplate(boolean english) {
        return createNamedRpgArmor(Material.DIAMOND_CHESTPLATE, ItemRarity.EPIC, 3,
                english ? "&b&l🛡 Guardian Chestplate" : "&b&l🛡 Giáp Ngực Hộ Vệ", english);
    }

    public ItemStack createGuardianLeggings(boolean english) {
        return createNamedRpgArmor(Material.DIAMOND_LEGGINGS, ItemRarity.RARE, 2,
                english ? "&b&l🛡 Guardian Leggings" : "&b&l🛡 Quần Giáp Hộ Vệ", english);
    }

    public ItemStack createSwiftBoots(boolean english) {
        return createNamedRpgArmor(Material.IRON_BOOTS, ItemRarity.RARE, 2,
                english ? "&a&l👟 Swift Gale Boots" : "&a&l👟 Giày Thần Tốc", english);
    }

    private ItemStack createNamedRpgArmor(Material mat, ItemRarity rarity, int enhance, String customName, boolean english) {
        ItemStack armor = createRpgArmor(mat, rarity, enhance, english);
        ItemMeta meta = armor.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toComponent(customName + " &e[+" + enhance + "]"));
            armor.setItemMeta(meta);
        }
        return armor;
    }

    public ItemStack createThunderSword(boolean english) {
        return createRpgSword(ItemRarity.EPIC, 3, english,
                english ? "&e&l⚡ Thunderstrike Blade" : "&e&l⚡ Lôi Đình Kiếm",
                SwordSkillBookType.THUNDER_DASH);
    }

    public ItemStack createBossSlayerSword(boolean english) {
        return createRpgSword(ItemRarity.LEGENDARY, 4, english,
                english ? "&6&l⚔ Boss Slayer Blade" : "&6&l⚔ Kiếm Săn Boss",
                SwordSkillBookType.CRIMSON_SLASH);
    }

    public ItemStack createManaRegenRing(boolean english) {
        ItemStack ring = createSpecificRing("MANA", ItemRarity.EPIC, english);
        ItemMeta meta = ring.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toComponent(english ? "&3&l💍 Ancient Mana Ring" : "&3&l💍 Nhẫn Hồi Mana Cổ Đại"));
            ring.setItemMeta(meta);
        }
        return ring;
    }

    public ItemStack createFortuneTalisman(boolean english) {
        ItemStack ring = createSpecificRing("LUCK", ItemRarity.LEGENDARY, english);
        ItemMeta meta = ring.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toComponent(english ? "&e&l🍀 Fortune Talisman" : "&e&l🍀 Bùa May Mắn Cổ Xưa"));
            ring.setItemMeta(meta);
        }
        return ring;
    }

    public ItemStack createGuildCard(Player player, PlayerProfile profile) {
        boolean en = profile.isEnglish();
        GuildRank rank = profile.getGuildRank();
        ItemStack item = new ItemStack(rank.getCardMaterial());
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toComponent(en
                    ? "&6&l🪪 Adventurer's Card " + rank.getBadge()
                    : "&6&l🪪 Thẻ Mạo Hiểm Giả " + rank.getBadge()));
            List<String> lore = new ArrayList<>();
            lore.add("&8&m-------------------------");
            lore.add((en ? "&7Holder: &f" : "&7Chủ thẻ: &f") + player.getName());
            lore.add((en ? "&7Rank: " : "&7Cấp bậc: ") + rank.getFullDisplay(en));
            lore.add((en ? "&7Guild Fame: &e" : "&7Danh vọng Hội: &e") + profile.getGuildFame());
            lore.add((en ? "&7Completed: &a" : "&7Đã hoàn thành: &a") + profile.getGuildQuestsCompleted());
            lore.add((en ? "&7Shop Discount: &b-" : "&7Giảm giá Shop: &b-") + rank.getShopDiscountPercent() + "%");
            lore.add("&8&m-------------------------");
            lore.add(en ? "&e▸ Right-Click anywhere to inspect active quests!" : "&e▸ Chuột Phải bất cứ đâu để xem ủy thác đang nhận!");
            meta.lore(ColorUtil.toLore(lore));
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(plugin.getKeys().itemType, PersistentDataType.STRING, "GUILD_CARD");
            pdc.set(plugin.getKeys().guildCardOwner, PersistentDataType.STRING, player.getUniqueId().toString());
            item.setItemMeta(meta);
        }
        return item;
    }

    public boolean isGuildCard(ItemStack item) {
        return "GUILD_CARD".equals(getItemType(item));
    }

    public ItemStack createGuildCrate(GuildRank tierRank, int amount, boolean english) {
        GuildRank r = tierRank == null ? GuildRank.F : tierRank;
        ItemStack item = new ItemStack(Material.CHEST, Math.max(1, amount));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toComponent(r.getColor() + (english
                    ? "🎁 Adventurer Guild Crate [" + r.getCode() + "]"
                    : "🎁 Rương Thưởng Hội Mạo Hiểm [" + r.getCode() + "]")));
            meta.lore(ColorUtil.toLore(List.of(
                    "&8&m-------------------------",
                    english ? "&7Right-Click to open for a random" : "&7Chuột Phải để mở nhận ngẫu nhiên",
                    (english ? "&7Rank " : "&7phần thưởng bậc ") + r.getBadge() + (english ? " &7Guild reward!" : " &7từ kho Hội!"),
                    "&8&m-------------------------"
            )));
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(plugin.getKeys().itemType, PersistentDataType.STRING, "GUILD_CRATE");
            pdc.set(plugin.getKeys().guildCrateTier, PersistentDataType.STRING, r.getCode());
            item.setItemMeta(meta);
        }
        return item;
    }

    public Optional<GuildRank> getGuildCrateTier(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return Optional.empty();
        String code = item.getItemMeta().getPersistentDataContainer().get(plugin.getKeys().guildCrateTier, PersistentDataType.STRING);
        return code == null ? Optional.empty() : Optional.of(GuildRank.fromCode(code));
    }

    public ItemStack createRingRelic(RingRelicType relic, boolean english) {
        ItemStack item = new ItemStack(relic.getMaterial());
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toComponent(relic.getDisplayName(english)));
            List<String> lore = new ArrayList<>();
            lore.add("&8&m-------------------------");
            lore.add((english ? "&7Rarity: " : "&7Phẩm chất: ") + relic.getRarity().getDisplayName(english));
            lore.addAll(relic.getPassiveLore(english));
            lore.add(english ? "&e▸ Equip inside /k nhan" : "&e▸ Trang bị trong kho /k nhan");
            lore.add("&8&m-------------------------");
            meta.lore(ColorUtil.toLore(lore));
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(plugin.getKeys().itemType, PersistentDataType.STRING, "RING");
            pdc.set(plugin.getKeys().legacyGearType, PersistentDataType.STRING, "RING");
            pdc.set(plugin.getKeys().rarity, PersistentDataType.STRING, relic.getRarity().name());
            pdc.set(plugin.getKeys().ringId, PersistentDataType.STRING, relic.getId());
            item.setItemMeta(meta);
        }
        return item;
    }

    public Optional<RingRelicType> getRingRelicType(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return Optional.empty();
        }
        String id = item.getItemMeta().getPersistentDataContainer().get(plugin.getKeys().ringId, PersistentDataType.STRING);
        return RingRelicType.fromId(id);
    }

    public ItemStack createBossSpecialSword(String templateId, boolean english) {
        String id = templateId == null ? "boss_blood_moon_blade" : templateId.toLowerCase();
        ItemRarity rarity;
        int enhance;
        String name;
        SwordSkillBookType boundSkill;
        switch (id) {
            case "boss_abyss_sovereign_blade" -> {
                rarity = ItemRarity.MYTHIC;
                enhance = 6;
                name = english ? "&4&l⚔ Abyssal Sovereign Blade" : "&4&l⚔ Kiếm Chúa Tể Vực Thẳm";
                boundSkill = SwordSkillBookType.VOID_EXECUTION;
            }
            case "boss_godslayer_blade" -> {
                rarity = ItemRarity.LEGENDARY;
                enhance = 5;
                name = english ? "&6&l⚔ Godslayer Greatsword" : "&6&l⚔ Thần Sát Đại Kiếm";
                boundSkill = SwordSkillBookType.THUNDER_DASH;
            }
            default -> {
                rarity = ItemRarity.EPIC;
                enhance = 4;
                name = english ? "&c&l⚔ Blood Moon Blade" : "&c&l⚔ Huyết Nguyệt Ma Kiếm";
                boundSkill = SwordSkillBookType.CRIMSON_SLASH;
            }
        }
        return createRpgSword(rarity, enhance, english, name, boundSkill);
    }

    public ItemStack createRpgFood(String foodId, int amount, boolean english) {
        String id = foodId == null ? "rpg_food_bread" : foodId.toLowerCase();
        Material mat;
        String name;
        List<String> lore;
        switch (id) {
            case "rpg_food_steak" -> {
                mat = Material.COOKED_BEEF;
                name = english ? "&c🥩 Prime RPG Steak" : "&c🥩 Thịt Bò Bít Tết Thượng Hạng";
                lore = english
                        ? List.of("&7Right-Click to consume immediately:", "&7• Restores &c+8 HP &7and &b+25 Mana&7.")
                        : List.of("&7Chuột Phải dùng ngay trong chiến đấu:", "&7• Hồi &c+8 HP &7và &b+25 Mana&7.");
            }
            case "rpg_food_golden_apple" -> {
                mat = Material.GOLDEN_APPLE;
                name = english ? "&e🍎 Refined Golden Apple" : "&e🍎 Táo Vàng Tinh Luyện";
                lore = english
                        ? List.of("&7Right-Click to consume immediately:", "&7• Restores &c+14 HP&7, &b+45 Mana &7& &dRegen II (5s)&7.")
                        : List.of("&7Chuột Phải dùng ngay trong chiến đấu:", "&7• Hồi &c+14 HP&7, &b+45 Mana &7và &dHồi Phục II (5s)&7.");
            }
            case "rpg_food_mushroom_stew" -> {
                mat = Material.MUSHROOM_STEW;
                name = english ? "&d🍲 Herbal Mushroom Stew" : "&d🍲 Súp Nấm Thảo Dược";
                lore = english
                        ? List.of("&7Right-Click to consume immediately:", "&7• Restores &c+6 HP &7and &b+40 Mana&7.")
                        : List.of("&7Chuột Phải dùng ngay trong chiến đấu:", "&7• Hồi &c+6 HP &7và &b+40 Mana&7.");
            }
            default -> {
                id = "rpg_food_bread";
                mat = Material.BREAD;
                name = english ? "&6🍞 Crispy Hearth Bread" : "&6🍞 Bánh Mì Nướng Giòn";
                lore = english
                        ? List.of("&7Right-Click to consume immediately:", "&7• Restores &c+4 HP &7and &b+15 Mana&7.")
                        : List.of("&7Chuột Phải dùng ngay trong chiến đấu:", "&7• Hồi &c+4 HP &7và &b+15 Mana&7.");
            }
        }
        ItemStack item = new ItemStack(mat, Math.max(1, amount));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toComponent(name));
            meta.lore(ColorUtil.toLore(lore));
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(plugin.getKeys().itemType, PersistentDataType.STRING, "CONSUMABLE");
            pdc.set(plugin.getKeys().consumableType, PersistentDataType.STRING, id);
            pdc.set(plugin.getKeys().legacyConsumableId, PersistentDataType.STRING, id);
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack createMutatedRottenFlesh(int amount, boolean english) {
        ItemStack item = new ItemStack(Material.ROTTEN_FLESH, Math.max(1, amount));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toComponent(english ? "&2☣ Mutated Rotten Flesh" : "&2☣ Thịt Thối Đột Biến"));
            meta.lore(ColorUtil.toLore(english
                    ? List.of("&7Dropped by wild RPG monsters.", "&eSell in /k shop for Copper Coins.", "&cWarning: Toxic if eaten!")
                    : List.of("&7Rơi từ quái vật RPG ngoài tự nhiên.", "&eBán trong /k shop để đổi Hạt Đồng.", "&cCảnh báo: Ăn vào sẽ bị Trúng Độc!")));
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(plugin.getKeys().consumableType, PersistentDataType.STRING, "mutated_rotten_flesh");
            pdc.set(plugin.getKeys().legacyConsumableId, PersistentDataType.STRING, "mutated_rotten_flesh");
            item.setItemMeta(meta);
        }
        return item;
    }

    public String getConsumableId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        String id = pdc.get(plugin.getKeys().consumableType, PersistentDataType.STRING);
        if (id != null && !id.isEmpty()) {
            return id;
        }
        return pdc.get(plugin.getKeys().legacyConsumableId, PersistentDataType.STRING);
    }

    public String getItemType(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        String type = pdc.get(plugin.getKeys().itemType, PersistentDataType.STRING);
        if (type != null && !type.isEmpty()) {
            return type;
        }
        String legacyGear = pdc.get(plugin.getKeys().legacyGearType, PersistentDataType.STRING);
        if (legacyGear != null && !legacyGear.isEmpty()) {
            if ("WEAPON".equalsIgnoreCase(legacyGear)) {
                return "SWORD";
            }
            if ("ACCESSORY".equalsIgnoreCase(legacyGear)) {
                return "RING";
            }
            return legacyGear.toUpperCase();
        }
        if (pdc.has(plugin.getKeys().legacyElementalBowId, PersistentDataType.STRING)) {
            return "BOW";
        }
        if (pdc.has(plugin.getKeys().legacyStaffId, PersistentDataType.STRING)) {
            return "STAFF";
        }
        if (pdc.has(plugin.getKeys().legacySpellBookId, PersistentDataType.STRING)) {
            return "SPELLBOOK";
        }
        if (pdc.has(plugin.getKeys().legacySwordSkillBook, PersistentDataType.STRING)) {
            return "SWORD_SKILL_BOOK";
        }
        if (pdc.has(plugin.getKeys().ringId, PersistentDataType.STRING)) {
            return "RING";
        }
        String legacyCons = pdc.get(plugin.getKeys().legacyConsumableId, PersistentDataType.STRING);
        if (legacyCons != null) {
            if ("enhance_stone".equalsIgnoreCase(legacyCons)) {
                return "ENHANCE_STONE";
            }
            if ("protection_charm".equalsIgnoreCase(legacyCons)) {
                return "PROTECT_CHARM";
            }
            return "CONSUMABLE";
        }
        return null;
    }

    public ItemRarity getRarity(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return ItemRarity.COMMON;
        }
        return ItemRarity.fromName(item.getItemMeta().getPersistentDataContainer().get(plugin.getKeys().rarity, PersistentDataType.STRING));
    }

    public int getEnhanceLevel(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return 0;
        }
        Integer lvl = item.getItemMeta().getPersistentDataContainer().get(plugin.getKeys().enhanceLevel, PersistentDataType.INTEGER);
        return lvl == null ? 0 : lvl;
    }

    public Optional<SpellBookType> getSpellBook(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return Optional.empty();
        }
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        String id = pdc.get(plugin.getKeys().spellBookType, PersistentDataType.STRING);
        if (id == null) {
            id = pdc.get(plugin.getKeys().legacySpellBookId, PersistentDataType.STRING);
        }
        return SpellBookType.fromId(id);
    }

    public Optional<SpellBookType> getStaffSpell(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return Optional.empty();
        }
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        String id = pdc.get(plugin.getKeys().staffSpell, PersistentDataType.STRING);
        if (id == null) {
            id = pdc.get(plugin.getKeys().legacyInscribedSpell, PersistentDataType.STRING);
        }
        return SpellBookType.fromId(id);
    }

    public Optional<SwordSkillBookType> getSwordSkillBook(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return Optional.empty();
        }
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        String id = pdc.get(plugin.getKeys().swordSkillBookType, PersistentDataType.STRING);
        if (id == null) {
            id = pdc.get(plugin.getKeys().legacySwordSkillBook, PersistentDataType.STRING);
        }
        return SwordSkillBookType.fromId(id);
    }

    public Optional<SwordSkillBookType> getSwordBoundSkill(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return Optional.empty();
        }
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        String id = pdc.get(plugin.getKeys().swordSkill, PersistentDataType.STRING);
        if (id == null) {
            id = pdc.get(plugin.getKeys().legacySwordSkill1, PersistentDataType.STRING);
        }
        return SwordSkillBookType.fromId(id);
    }

    public Optional<ElementalBowType> getElementalBow(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return Optional.empty();
        }
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        String id = pdc.get(plugin.getKeys().bowType, PersistentDataType.STRING);
        if (id == null) {
            id = pdc.get(plugin.getKeys().legacyElementalBowId, PersistentDataType.STRING);
        }
        return ElementalBowType.fromId(id);
    }

    public double getSwordBonusHp(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return 0.0;
        }
        if (!"SWORD".equals(getItemType(item))) {
            return 0.0;
        }
        Double stored = item.getItemMeta().getPersistentDataContainer()
                .get(plugin.getKeys().swordBonusHp, PersistentDataType.DOUBLE);
        if (stored != null) {
            return Math.max(0.0, stored);
        }
        int enhance = getEnhanceLevel(item);
        ItemRarity rarity = getRarity(item);
        return Math.max(0, (rarity.getRank() - 1) * 2 + enhance);
    }

    public double getSwordBonusDmgPercent(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return 0.0;
        }
        if (!"SWORD".equals(getItemType(item))) {
            return 0.0;
        }
        Double stored = item.getItemMeta().getPersistentDataContainer()
                .get(plugin.getKeys().swordBonusDmgPct, PersistentDataType.DOUBLE);
        if (stored != null) {
            return Math.max(0.0, stored);
        }
        int enhance = getEnhanceLevel(item);
        ItemRarity rarity = getRarity(item);
        return Math.max(0, (rarity.getRank() - 1) * 6 + enhance * 3);
    }

    public boolean repairItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta instanceof Damageable damageable && damageable.getDamage() > 0) {
            damageable.setDamage(0);
            item.setItemMeta(meta);
            return true;
        }
        return false;
    }
}
