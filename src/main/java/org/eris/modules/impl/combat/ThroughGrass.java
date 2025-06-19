package org.eris.modules.impl.combat;

import com.google.common.base.Predicates;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.eris.modules.Category;
import org.eris.modules.Module;

import java.util.List;

public class ThroughGrass extends Module {

    public ThroughGrass() {
        super("ThroughGrass", Category.Player);
    }

    public static Entity getEntityClosestToStartPos(Entity entityIn, World world, Vec3 startPos, Vec3 endPos) {
        Entity entity = null;
        List<Entity> list = world.getEntitiesInAABBexcluding(entityIn, new AxisAlignedBB(startPos.xCoord, startPos.yCoord, startPos.zCoord, endPos.xCoord, endPos.yCoord, endPos.zCoord), Predicates.and(EntitySelectors.NOT_SPECTATING, entity2 -> entity2 != null && entity2.canBeCollidedWith()));
        double d0 = 0.0D;
        AxisAlignedBB axisAlignedBB;

        for (Entity entity1 : list) {
            axisAlignedBB = entity1.getEntityBoundingBox().expandXyz(0.3D);
            MovingObjectPosition raytraceResult = axisAlignedBB.calculateIntercept(startPos, endPos);

            if (raytraceResult != null) {
                double d1 = startPos.squareDistanceTo(raytraceResult.hitVec);

                if (d1 < d0 || d0 == 0.0D) {
                    entity = entity1;
                    d0 = d1;
                }
            }
        }
        return entity;
    }
}
