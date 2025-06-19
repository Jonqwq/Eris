package net.viaMCP.fixes;

import net.viaLoadingBase.ViaLoadingBase;
import net.viaMCP.ViaMCP;
import org.eris.utils.msic.MinecraftInstance;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class FixedSoundEngine implements MinecraftInstance {
    /**
     * Fix for block breaking sounds on protocols above 1.8.x
     */
    public static boolean destroyBlock(World world, BlockPos pos, boolean dropBlock) {
        IBlockState iblockstate = world.getBlockState(pos);
        Block block = iblockstate.getBlock();

        // Moving playAusSFX out of else-statement to play sound correctly (For some reason block.getMaterial() always returns Material.air on 1.9+ protocols)
        // This should also function correctly on 1.8.x protocol, so no need for base version checks
        world.playAuxSFX(2001, pos, Block.getStateId(iblockstate));

        if (block.getMaterial() == Material.air) {
            return false;
        } else {
            if (dropBlock) {
                block.dropBlockAsItem(world, pos, iblockstate, 0);
            }

            return world.setBlockState(pos, Blocks.air.getDefaultState(), 3);
        }
    }

    /**
     * Fix for block placing sounds on protocols above 1.8.x
     */
    public static boolean onItemUse(ItemBlock iBlock, ItemStack stack, EntityPlayer playerIn, World worldIn, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ) {
        IBlockState iblockstate = worldIn.getBlockState(pos);
        Block block = iblockstate.getBlock();

        if (!block.isReplaceable(worldIn, pos)) {
            pos = pos.offset(side);
        }

        if (stack.stackSize == 0) {
            return false;
        } else if (!playerIn.canPlayerEdit(pos, side, stack)) {
            return false;
        } else if (worldIn.canBlockBePlaced(iBlock.getBlock(), pos, false, side, null, stack)) {
            int i = iBlock.getMetadata(stack.getMetadata());
            IBlockState iBlockState = iBlock.getBlock().onBlockPlaced(worldIn, pos, side, hitX, hitY, hitZ, i, playerIn);

            if (worldIn.setBlockState(pos, iBlockState, 3)) {
                iBlockState = worldIn.getBlockState(pos);

                if (iBlockState.getBlock() == iBlock.getBlock()) {
                    ItemBlock.setTileEntityNBT(worldIn, playerIn, pos, stack);
                    iBlock.getBlock().onBlockPlacedBy(worldIn, pos, iBlockState, playerIn, stack);
                }

                if (ViaLoadingBase.getInstance().getTargetVersion().getOriginalVersion() != ViaMCP.NATIVE_VERSION) {
                    // Using playSoundAtPos instead of playSoundEffect (I have no understanding as to why playSoundEffect is not functioning properly on 1.9+ protocols)
                    mc.theWorld.playSoundAtPos(pos.add(0.5, 0.5, 0.5), iBlock.getBlock().stepSound.getPlaceSound(), (iBlock.getBlock().stepSound.getVolume() + 1.0F) / 2.0F, iBlock.getBlock().stepSound.getFrequency() * 0.8F, false);
                } else {
                    worldIn.playSoundEffect((float) pos.getX() + 0.5F, (float) pos.getY() + 0.5F, (float) pos.getZ() + 0.5F, iBlock.getBlock().stepSound.getPlaceSound(), (iBlock.getBlock().stepSound.getVolume() + 1.0F) / 2.0F, iBlock.getBlock().stepSound.getFrequency() * 0.8F);
                }

                --stack.stackSize;
            }

            return true;
        } else {
            return false;
        }
    }
}
