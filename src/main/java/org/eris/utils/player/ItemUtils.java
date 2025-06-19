package org.eris.utils.player;

import net.minecraft.client.Minecraft;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.init.Items;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import org.apache.commons.lang3.ArrayUtils;

import java.util.List;
import java.util.Optional;

public final class ItemUtils {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private static final int[] itemHelmet = new int[]{298, 302, 306, 310, 314};
    private static final int[] itemChestPlate = new int[]{299, 303, 307, 311, 315};
    private static final int[] itemLeggings = new int[]{300, 304, 308, 312, 316};
    private static final int[] itemBoots = new int[]{301, 305, 309, 313, 317};

    public static boolean isGodAxe(ItemStack stack) {
        if (stack == null) {
            return false;
        }
        if (stack.getItem() != Items.golden_axe) {
            return false;
        }
        int durability = stack.getMaxDamage() - stack.getItemDamage();
        if (durability > 2) {
            return false;
        }
        NBTTagList enchantmentTagList = stack.getEnchantmentTagList();
        if (enchantmentTagList == null) {
            return false;
        }
        for (int i = 0; i < enchantmentTagList.tagCount(); ++i) {
            NBTTagCompound nbt = (NBTTagCompound)enchantmentTagList.get(i);
            if (!nbt.hasKey("id") || !nbt.hasKey("lvl") || nbt.getInteger("id") != 16 || nbt.getInteger("lvl") < 666) continue;
            return true;
        }
        return false;
    }

    public static boolean isKBBall(ItemStack stack) {
        if (stack == null) {
            return false;
        }
        if (stack.getItem() != Items.slime_ball) {
            return false;
        }
        NBTTagList enchantmentTagList = stack.getEnchantmentTagList();
        if (enchantmentTagList == null) {
            return false;
        }
        for (int i = 0; i < enchantmentTagList.tagCount(); ++i) {
            NBTTagCompound nbt = (NBTTagCompound)enchantmentTagList.get(i);
            if (!nbt.hasKey("id") || !nbt.hasKey("lvl") || nbt.getInteger("id") != 19 || nbt.getInteger("lvl") < 2) continue;
            return true;
        }
        return false;
    }

    public static float getSwordDamage(ItemStack itemStack) {
        float damage = 0.0f;
        Optional<AttributeModifier> attributeModifier = itemStack.getAttributeModifiers().values().stream().findFirst();
        if (attributeModifier.isPresent()) {
            damage = (float)attributeModifier.get().getAmount();
        }
        return damage + EnchantmentHelper.getModifierForCreature(itemStack, EnumCreatureAttribute.UNDEFINED);
    }

    public static boolean isBestSword(ContainerChest chest, ItemStack item) {
        float tempdamage;
        int i;
        float swordDamage = ItemUtils.getSwordDamage(item);
        float itemdamage = 0.0f;
        for (i = 0; i < 45; ++i) {
            if (!ItemUtils.mc.thePlayer.inventoryContainer.getSlot(i).getHasStack() || !((tempdamage = ItemUtils.getSwordDamage(ItemUtils.mc.thePlayer.inventoryContainer.getSlot(i).getStack())) >= itemdamage)) continue;
            itemdamage = tempdamage;
        }
        for (i = 0; i < chest.getLowerChestInventory().getSizeInventory(); ++i) {
            if (chest.getLowerChestInventory().getStackInSlot(i) == null || !((tempdamage = ItemUtils.getSwordDamage(chest.getLowerChestInventory().getStackInSlot(i))) >= itemdamage)) continue;
            itemdamage = tempdamage;
        }
        return swordDamage == itemdamage;
    }

    public static boolean isBestArmor(ContainerChest c, ItemStack item) {
        float damageReduceAmount = ((ItemArmor)item.getItem()).damageReduceAmount;
        float itempro2 = 0.0f;
        itempro2 = getBestArmor(c, item, itempro2, itemHelmet, itemChestPlate);
        itempro2 = getBestArmor(c, item, itempro2, itemLeggings, itemBoots);
        return damageReduceAmount == itempro2;
    }

    private static float getBestArmor(ContainerChest chest, ItemStack item, float itempro2, int[] itemLeggings, int[] itemBoots) {
        int i;
        float temppro;
        if (ItemUtils.isContain(itemLeggings, Item.getIdFromItem(item.getItem()))) {
            for (i = 0; i < 45; ++i) {
                if (!ItemUtils.mc.thePlayer.inventoryContainer.getSlot(i).getHasStack() || !ItemUtils.isContain(itemLeggings, Item.getIdFromItem(ItemUtils.mc.thePlayer.inventoryContainer.getSlot(i).getStack().getItem())) || !((temppro = (float)((ItemArmor)ItemUtils.mc.thePlayer.inventoryContainer.getSlot(i).getStack().getItem()).damageReduceAmount) > itempro2)) continue;
                itempro2 = temppro;
            }
            for (i = 0; i < chest.getLowerChestInventory().getSizeInventory(); ++i) {
                if (chest.getLowerChestInventory().getStackInSlot(i) == null || !ItemUtils.isContain(itemLeggings, Item.getIdFromItem(chest.getLowerChestInventory().getStackInSlot(i).getItem())) || !((temppro = (float)((ItemArmor)chest.getLowerChestInventory().getStackInSlot(i).getItem()).damageReduceAmount) > itempro2)) continue;
                itempro2 = temppro;
            }
        }
        if (ItemUtils.isContain(itemBoots, Item.getIdFromItem(item.getItem()))) {
            for (i = 0; i < 45; ++i) {
                if (!ItemUtils.mc.thePlayer.inventoryContainer.getSlot(i).getHasStack() || !ItemUtils.isContain(itemBoots, Item.getIdFromItem(ItemUtils.mc.thePlayer.inventoryContainer.getSlot(i).getStack().getItem())) || !((temppro = (float)((ItemArmor)ItemUtils.mc.thePlayer.inventoryContainer.getSlot(i).getStack().getItem()).damageReduceAmount) > itempro2)) continue;
                itempro2 = temppro;
            }
            for (i = 0; i < chest.getLowerChestInventory().getSizeInventory(); ++i) {
                if (chest.getLowerChestInventory().getStackInSlot(i) == null || !ItemUtils.isContain(itemBoots, Item.getIdFromItem(chest.getLowerChestInventory().getStackInSlot(i).getItem())) || !((temppro = (float)((ItemArmor)chest.getLowerChestInventory().getStackInSlot(i).getItem()).damageReduceAmount) > itempro2)) continue;
                itempro2 = temppro;
            }
        }
        return itempro2;
    }

    public static boolean isContain(int[] arr, int targetValue) {
        return ArrayUtils.contains(arr, targetValue);
    }

    public static boolean isPotionNegative(ItemStack itemStack) {
        ItemPotion potion = (ItemPotion)itemStack.getItem();
        List<PotionEffect> potionEffectList = potion.getEffects(itemStack);
        return potionEffectList.stream().map(potionEffect -> Potion.potionTypes[potionEffect.getPotionID()]).anyMatch(Potion::isBadEffect);
    }
}

