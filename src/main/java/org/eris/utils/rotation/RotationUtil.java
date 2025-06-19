package org.eris.utils.rotation;

import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import org.eris.event.annotations.EventPriority;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventMotion;
import org.eris.event.impl.events.EventTick;
import org.eris.event.impl.events.EventUpdate;
import org.eris.utils.msic.MinecraftInstance;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class RotationUtil implements MinecraftInstance {
    public Rotation rotation;
    public Rotation lastRotation;
    public static Rotation lastServerRotation;
    private static final Random random = new Random();
    public static double x, y, z = random.nextDouble();

    public RotationUtil() {
        this.rotation = new Rotation(0, 0);
    }

    public static double getRotationDifference(final Rotation rotation) {
        return lastServerRotation == null ? 0D : getRotationDifference(rotation, lastServerRotation);
    }

    public static boolean isFaced(Entity targetEntity, double blockReachDistance) {
        return RayCastUtils.raycastEntity(blockReachDistance, entity -> targetEntity != null && targetEntity.equals(entity)) != null;
    }

    public static boolean isVisible(final Vec3 vec3) {
        final Vec3 eyesPos = new Vec3(mc.thePlayer.posX, mc.thePlayer.getEntityBoundingBox().minY + mc.thePlayer.getEyeHeight(), mc.thePlayer.posZ);
        return mc.theWorld.rayTraceBlocks(eyesPos, vec3) == null;
    }

    public static Vec3 getCenter(AxisAlignedBB bb) {
        return new Vec3(bb.minX + (bb.maxX - bb.minX) * 0.5, bb.minY + (bb.maxY - bb.minY) * 0.5, bb.minZ + (bb.maxZ - bb.minZ) * 0.5);
    }


    public static double getRotationDifference(final Entity entity) {
        final Rotation rotation = toRotation(getCenter(entity.getEntityBoundingBox()), true);
        return getRotationDifference(rotation, mc.thePlayer.getRotation());
    }

    public static double getRotationDifference(final Rotation a, final Rotation b) {
        return Math.hypot(getAngleDifference(a.getYaw(), b.getYaw()), a.getPitch() - b.getPitch());
    }

    public static Double getDistanceToEntityBox(Entity entity) {
        Vec3 eyes = mc.thePlayer.getPositionEyes(1F);
        Vec3 pos = getNearestPointBB(eyes, entity.getEntityBoundingBox());
        double xDist = Math.abs(pos.xCoord - eyes.xCoord);
        double yDist = Math.abs(pos.yCoord - eyes.yCoord);
        double zDist = Math.abs(pos.zCoord - eyes.zCoord);
        return Math.sqrt(Math.pow(xDist, 2) + Math.pow(yDist, 2) + Math.pow(zDist, 2));
    }

    public static Rotation toRotation(Vec3 vec, boolean predict) {
        final Vec3 eyesPos = new Vec3(mc.thePlayer.posX, mc.thePlayer.getEntityBoundingBox().minY + mc.thePlayer.getEyeHeight(), mc.thePlayer.posZ);

        if (predict) {
            eyesPos.addVector(mc.thePlayer.motionX, mc.thePlayer.motionY, mc.thePlayer.motionZ);
        }

        final double diffX = vec.xCoord - eyesPos.xCoord;
        final double diffY = vec.yCoord - eyesPos.yCoord;
        final double diffZ = vec.zCoord - eyesPos.zCoord;

        return new Rotation(MathHelper.wrapAngleTo180_float((float) Math.toDegrees(Math.atan2(diffZ, diffX)) - 90F), MathHelper.wrapAngleTo180_float((float) (-Math.toDegrees(Math.atan2(diffY, Math.sqrt(diffX * diffX + diffZ * diffZ))))));
    }

    public static Rotation getBestAimPoint(Entity player, Entity target, float prediction, boolean alwaysHavePoint, boolean throughGrass) {
        float borderSize = target.getCollisionBorderSize();
        Vec3 eyePos = player.getPositionEyes(1.0f);
        AxisAlignedBB targetBox = target.getEntityBoundingBox().expand(borderSize, borderSize, borderSize);

        if (prediction != 0) {
            eyePos = eyePos.addVector(player.motionX * prediction, player.motionY * prediction, player.motionZ * prediction);
            targetBox = targetBox.offset(target.motionX * prediction, target.motionY * prediction, target.motionZ * prediction);
        }

        List<Vec3> possiblePoints = new ArrayList<>();

        double x = MathHelper.clamp_double(eyePos.xCoord, targetBox.minX, targetBox.maxX);
        double y = MathHelper.clamp_double(eyePos.yCoord, targetBox.minY, targetBox.maxY);
        double z = MathHelper.clamp_double(eyePos.zCoord, targetBox.minZ, targetBox.maxZ);

        possiblePoints.add(new Vec3(x, y, z));
        possiblePoints.add(new Vec3(targetBox.minX, y, z));
        possiblePoints.add(new Vec3(targetBox.maxX, y, z));
        possiblePoints.add(new Vec3(x, targetBox.minY, z));
        possiblePoints.add(new Vec3(x, targetBox.maxY, z));
        possiblePoints.add(new Vec3(x, y, targetBox.minZ));
        possiblePoints.add(new Vec3(x, y, targetBox.maxZ));
        possiblePoints.add(new Vec3((targetBox.minX + targetBox.maxX) * 0.5, targetBox.minY + target.height * 0.8, (targetBox.minZ + targetBox.maxZ) * 0.5));
        possiblePoints.add(new Vec3((targetBox.minX + targetBox.maxX) * 0.5, targetBox.minY + target.height * 0.6, (targetBox.minZ + targetBox.maxZ) * 0.5));
        possiblePoints.add(new Vec3((targetBox.minX + targetBox.maxX) * 0.5, targetBox.minY + target.height * 0.4, (targetBox.minZ + targetBox.maxZ) * 0.5));
        possiblePoints.add(new Vec3((targetBox.minX + targetBox.maxX) * 0.5, targetBox.minY + target.height * 0.2, (targetBox.minZ + targetBox.maxZ) * 0.5));

        Vec3 bestPoint = null;
        final Vec3 finalEyePos = eyePos;
        possiblePoints.sort(Comparator.comparingDouble(vec3 -> vec3.squareDistanceTo(finalEyePos)));

        for (int i = 0; i < possiblePoints.size(); ++i) {
            final Vec3 point = possiblePoints.get(i);

            if (!isBlocked(player.worldObj, eyePos, point, throughGrass)) {
                bestPoint = point;
                break;
            }
        }

        if (bestPoint == null && alwaysHavePoint) {
            bestPoint = new Vec3(x, y, z);
        } else if (bestPoint == null) {
            return null;
        }

        final double diffX = bestPoint.xCoord - eyePos.xCoord;
        final double diffY = bestPoint.yCoord - eyePos.yCoord;
        final double diffZ = bestPoint.zCoord - eyePos.zCoord;
        final double horizontalDist = Math.sqrt(diffX * diffX + diffZ * diffZ);

        float yaw = (float) Math.toDegrees(Math.atan2(diffZ, diffX)) - 90F;
        float pitch = (float) -Math.toDegrees(Math.atan2(diffY, horizontalDist));

        return new Rotation(MathHelper.wrapAngleTo180_float(yaw), MathHelper.wrapAngleTo180_float(pitch));
    }

    private static boolean isBlocked(World world, Vec3 start, Vec3 end, boolean throughGrass) {
        MovingObjectPosition blocks = world.rayTraceBlocks(start, end, false, throughGrass, false);

        if (blocks == null) {
            return false;
        }

        return blocks.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK;
    }

    public static VecRotation searchCenter(AxisAlignedBB bb, boolean random, boolean predict, float distance) {
        final Vec3 randomVec = new Vec3(bb.minX + (bb.maxX - bb.minX) * x * 0.8, bb.minY + (bb.maxY - bb.minY) * y * 0.8, bb.minZ + (bb.maxZ - bb.minZ) * z * 0.8);
        final Rotation randomRotation = toRotation(randomVec, predict);
        final Vec3 eyes = mc.thePlayer.getPositionEyes(1F);

        VecRotation vecRotation = null;

        for (double xSearch = 0.15D; xSearch < 0.85D; xSearch += 0.1D) {
            for (double ySearch = 0.15D; ySearch < 1D; ySearch += 0.1D) {
                for (double zSearch = 0.15D; zSearch < 0.85D; zSearch += 0.1D) {
                    final Vec3 vec3 = new Vec3(bb.minX + (bb.maxX - bb.minX) * xSearch, bb.minY + (bb.maxY - bb.minY) * ySearch, bb.minZ + (bb.maxZ - bb.minZ) * zSearch);
                    final Rotation rotation = toRotation(vec3, predict);
                    final double vecDist = eyes.distanceTo(vec3);

                    if (vecDist > distance)
                        continue;

                    if (isVisible(vec3)) {
                        final VecRotation currentVec = new VecRotation(vec3, rotation);

                        if (vecRotation == null || (random ? getRotationDifference(currentVec.getRotation(), randomRotation) < getRotationDifference(vecRotation.getRotation(), randomRotation) : getRotationDifference(currentVec.getRotation()) < getRotationDifference(vecRotation.getRotation())))
                            vecRotation = currentVec;
                    }
                }
            }
        }
        return vecRotation;
    }

    @NotNull
    public static Rotation limitAngleChange(final Rotation currentRotation, final Rotation targetRotation, final float turnSpeed) {
        final float yawDifference = getAngleDifference(targetRotation.getYaw(), currentRotation.getYaw());
        final float pitchDifference = getAngleDifference(targetRotation.getPitch(), currentRotation.getPitch());

        return new Rotation(
                currentRotation.getYaw() + (yawDifference > turnSpeed ? turnSpeed : Math.max(yawDifference, -turnSpeed)),
                currentRotation.getPitch() + (pitchDifference > turnSpeed ? turnSpeed : Math.max(pitchDifference, -turnSpeed)
                ));
    }

    public static float getAngleDifference(final float a, final float b) {
        return ((((a - b) % 360F) + 540F) % 360F) - 180F;
    }

    public static Vec3 getNearestPointBB(Vec3 eye, AxisAlignedBB box) {
        double[] origin = new double[]{eye.xCoord, eye.yCoord, eye.zCoord};
        double[] destMins = new double[]{box.minX, box.minY, box.minZ};
        double[] destMaxs = new double[]{box.maxX, box.maxY, box.maxZ};
        for (int i = 0; i < 3; ++i) {
            if (origin[i] > destMaxs[i]) {
                origin[i] = destMaxs[i];
                continue;
            }
            if (!(origin[i] < destMins[i])) continue;
            origin[i] = destMins[i];
        }
        return new Vec3(origin[0], origin[1], origin[2]);
    }

    public static float getDistanceToEntity(Entity target, Entity entityIn) {
        Vec3 eyes = entityIn.getPositionEyes(1.0f);
        Vec3 pos = RotationUtil.getNearestPointBB(eyes, target.getEntityBoundingBox());
        double xDist = Math.abs(pos.xCoord - eyes.xCoord);
        double yDist = Math.abs(pos.yCoord - eyes.yCoord);
        double zDist = Math.abs(pos.zCoord - eyes.zCoord);
        return (float) Math.sqrt(Math.pow(xDist, 2.0) + Math.pow(yDist, 2.0) + Math.pow(zDist, 2.0));
    }

    @EventTarget
    public void onTick(EventTick event) {
        if (random.nextGaussian() > 0.8D) x = Math.random();
        if (random.nextGaussian() > 0.8D) y = Math.random();
        if (random.nextGaussian() > 0.8D) z = Math.random();
    }

    @EventTarget
    @EventPriority(8888)
    public void onUpdate(EventUpdate event) {
        if (rotation == null || lastRotation == null) {
            rotation = lastRotation = lastServerRotation = mc.thePlayer.getRotation();
        }
    }

    @EventTarget
    @EventPriority(8888)
    public void onMotion(EventMotion event) {
        if (event.isPre()) {
            lastRotation = mc.thePlayer.getRotation();
        }
    }
}
