package magicbees.tileentity;

import java.util.List;
import java.util.Map;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import com.gtnewhorizon.gtnhlib.chat.customcomponents.ChatComponentNumber;

import forestry.api.apiculture.IBee;
import forestry.api.apiculture.IBeeHousing;
import forestry.api.apiculture.IBeeModifier;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechDeviceInformation;
import gregtech.api.metatileentity.BaseMetaTileEntity;
import gregtech.common.tileentities.machines.basic.MTEIndustrialApiary;
import thaumcraft.api.aspects.Aspect;

public class TileEntityApimancersDrainerGT extends TileEntityApimancersDrainerCommon
        implements IGregTechDeviceInformation {

    @Override
    public boolean isGivingInformation() {
        return true;
    }

    @Override
    public void getInfoData(List<IChatComponent> info) {
        info.add(
                new ChatComponentTranslation("tile.apimancersDrainer.name")
                        .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.DARK_PURPLE)));
        info.add(
                aspect != null ? new ChatComponentTranslation("magicbees.scanner.drainer.attuned", aspect.getName())
                        : new ChatComponentTranslation("magicbees.scanner.drainer.not_attuned"));
        info.add(new ChatComponentTranslation("magicbees.scanner.drainer.stored"));

        // Aspect names are Thaumcraft's Latin names, the same in every language
        IChatComponent aspects = new ChatComponentText("");
        for (Map.Entry<Aspect, Integer> e : essentia.aspects.entrySet()) {
            if (!aspects.getSiblings().isEmpty()) aspects.appendText(", ");
            aspects.appendSibling(
                    new ChatComponentText(e.getKey().getName())
                            .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.LIGHT_PURPLE)));
            aspects.appendText(": ");
            aspects.appendSibling(
                    new ChatComponentNumber(e.getValue())
                            .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GREEN)));
        }
        info.add(aspects);
    }

    @Override
    protected IBeeHousing beeHousing(TileEntity above) {
        IBeeHousing regularCheck = super.beeHousing(above);
        if (regularCheck != null) return regularCheck;
        BaseMetaTileEntity GTMetaTileEntity = getGTTileEntity(above);
        if (GTMetaTileEntity != null) {
            IMetaTileEntity underlyingMetaTileEntity = GTMetaTileEntity.getMetaTileEntity();
            if (!(underlyingMetaTileEntity instanceof MTEIndustrialApiary)) return null;
            return (IBeeHousing) underlyingMetaTileEntity;
        }

        return null;
    }

    @Override
    protected boolean canWork(IBeeHousing beeHousing, TileEntity te) {
        BaseMetaTileEntity GTMetaTileEntity = getGTTileEntity(te);
        return GTMetaTileEntity != null ? GTMetaTileEntity.isActive() : super.canWork(beeHousing, te);
    }

    @Override
    protected ItemStack getQueen(IBeeHousing beeHousing, TileEntity te) {
        BaseMetaTileEntity GTMetaTileEntity = getGTTileEntity(te);
        MTEIndustrialApiary industrialApiary = getGTIndustrialApiary(GTMetaTileEntity);
        return industrialApiary != null ? industrialApiary.getUsedQueen() : super.getQueen(beeHousing, te);
    }

    @Override
    protected int getProductionMultiplier(IBeeModifier modifier, IBee queen, TileEntity te) {
        BaseMetaTileEntity GTMetaTileEntity = getGTTileEntity(te);
        MTEIndustrialApiary industrialApiary = getGTIndustrialApiary(GTMetaTileEntity);
        int housingProductionMultiplier = super.getProductionMultiplier(modifier, queen, te);
        return industrialApiary != null
                ? housingProductionMultiplier * (int) Math.ceil(Math.sqrt(industrialApiary.getSpeed()))
                : housingProductionMultiplier;
    }

    private BaseMetaTileEntity getGTTileEntity(TileEntity te) {
        boolean isGTMetaTileEntity = te instanceof BaseMetaTileEntity;
        return isGTMetaTileEntity ? (BaseMetaTileEntity) te : null;
    }

    private MTEIndustrialApiary getGTIndustrialApiary(BaseMetaTileEntity bmte) {
        if (bmte != null) {
            IMetaTileEntity underlyingMetaTileEntity = bmte.getMetaTileEntity();
            if (!(underlyingMetaTileEntity instanceof MTEIndustrialApiary)) return null;
            return (MTEIndustrialApiary) underlyingMetaTileEntity;
        }
        return null;
    }
}
