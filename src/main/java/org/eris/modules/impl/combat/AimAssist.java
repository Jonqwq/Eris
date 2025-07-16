package org.eris.modules.impl.combat;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import org.eris.Client;
import org.eris.event.annotations.EventTarget;
import org.eris.event.impl.events.EventSetAngles;
import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.BoolValue;
import org.eris.modules.value.impl.ModeValue;
import org.eris.modules.value.impl.MultiNumberValue;
import org.eris.modules.value.impl.NumberValue;
import org.eris.utils.rotation.RayCastUtils;
import org.eris.utils.rotation.Rotation;
import org.eris.utils.rotation.RotationUtil;
import org.eris.utils.target.TargetUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * @author Jon_awa
 * @since 2025/6/16
 * @version 2.0
 */
public class AimAssist extends Module {
    private final MultiNumberValue yawSpeed = new MultiNumberValue("Yaw Aim Speed", new double[]{1, 4}, 1, 20, 1);
    private final MultiNumberValue pitchSpeed = new MultiNumberValue("Pitch Aim Speed", new double[]{1, 4}, 1, 20, 1);
    private final NumberValue fov = new NumberValue("Fov", 90, 1, 180, 1);
    private final NumberValue range = new NumberValue("Range", 4.4, 1, 8, 0.1);
    private final NumberValue prediction = new NumberValue("Prediction", 0, 0, 2, 0.1);
    private final NumberValue turnStrength = new NumberValue("Turn Strength", 0.75, 0, 1, 0.05);
    private final BoolValue keepPoint = new BoolValue("Keep Point", false);
    private final BoolValue keepAim = new BoolValue("Keep Aim", false);
    private final ModeValue targetMode = new ModeValue("Target Mode", new String[]{"Distance", "Health", "HurtTime", "Fov"}, "Distance");
    private final List<EntityLivingBase> targets = new ArrayList<>();

    public AimAssist() {
        super("AimAssist", Category.Combat);
    }

    @EventTarget
    public void onSetAngles(EventSetAngles event) {
        this.setSuffix(this.targetMode.getValue());

        for (Entity entity : mc.theWorld.loadedEntityList) {
            if (entity instanceof EntityLivingBase livingBase && TargetUtils.selectedTarget(livingBase, true) && mc.thePlayer.canEntityBeSeen(livingBase) && RotationUtil.getDistanceToEntityBox(livingBase) <= range.getValue()) {
                Rotation aimPoint = RotationUtil.getBestAimPoint(mc.thePlayer, livingBase, prediction.getValue().floatValue(), true, Client.instance.getModuleManager().getModule(AntiGrass.class).isState());

                if (aimPoint != null && Math.abs(MathHelper.wrapAngleTo180_float(RotationUtil.getAngleDifference(aimPoint.getYaw(), mc.thePlayer.rotationYaw))) <= fov.getValue()) {
                    targets.add(livingBase);
                }
            }
        }

        targets.removeIf((
                entity -> RotationUtil.getDistanceToEntity(entity, mc.thePlayer) > range.getValue()
                        || entity.getHealth() <= 0
                        || entity.isDead()
                        || mc.theWorld.getEntityByID(entity.getEntityId()) == null
                        || Math.abs(MathHelper.wrapAngleTo180_double(RotationUtil.getAngleDifference(Objects.requireNonNull(RotationUtil.getBestAimPoint(mc.thePlayer, entity, prediction.getValue().floatValue(), true, Client.instance.getModuleManager().getModule(AntiGrass.class).isState())).getYaw(), mc.thePlayer.rotationYaw))) > fov.getValue()
        ));

        if (targets.isEmpty()) {
            return;
        }

        switch (targetMode.getValue()) {
            case "Distance" -> targets.sort(Comparator.comparingDouble(entity -> RotationUtil.getDistanceToEntity(entity, mc.thePlayer)));
            case "Health" -> targets.sort(Comparator.comparingDouble(EntityLivingBase::getHealth));
            case "HurtTime" -> targets.sort(Comparator.comparingDouble(entity -> entity.hurtTime));
            case "Fov" -> targets.sort(Comparator.comparingDouble(RotationUtil::getRotationDifference));
        }

        final EntityLivingBase target = targets.get(0);

        if (((mc.objectMouseOver.entityHit == target
                || RayCastUtils.raycastEntity(range.getValue().floatValue(), mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch, (entity) -> entity == target) == target
                || mc.pointedEntity == target)
                && !this.keepPoint.getValue()
        ) || (!mc.gameSettings.keyBindAttack.isKeyDown() && !this.keepAim.getValue()) || (Math.abs(mc.thePlayer.posX - target.posX) < 0.5 && Math.abs(mc.thePlayer.posY - target.posY) < 0.5) && Math.abs(mc.thePlayer.posZ - target.posZ) < 0.5) {
            return;
        }

        final Rotation aimPoint = RotationUtil.getBestAimPoint(mc.thePlayer, target, prediction.getValue().floatValue(), false, Client.instance.getModuleManager().getModule(AntiGrass.class).isState());

        if (aimPoint != null) {
            float sensitivity = mc.gameSettings.mouseSensitivity * 0.6F + 0.2F;
            float gcd = sensitivity * sensitivity * sensitivity;

            float deltaYaw = MathHelper.wrapAngleTo180_float(RotationUtil.getAngleDifference(aimPoint.getYaw(), mc.thePlayer.rotationYaw));
            float prevYaw = mc.thePlayer.rotationYaw + deltaYaw * event.getPartialTicks();
            float deltaPitch = mc.thePlayer.getRotation().getPitch() - aimPoint.getPitch();
            float prevPitch = mc.thePlayer.rotationPitch - deltaPitch * event.getPartialTicks();

            mc.thePlayer.rotationYaw = (float) (mc.thePlayer.rotationYaw + (prevYaw - mc.thePlayer.rotationYaw) * gcd * yawSpeed.getRadomValue() + event.getYaw() * (1 - this.turnStrength.getValue()));
            mc.thePlayer.rotationPitch = (float) (mc.thePlayer.rotationPitch + (prevPitch - mc.thePlayer.rotationPitch) * gcd * pitchSpeed.getRadomValue() - event.getPitch() * (1 - this.turnStrength.getValue()));

            event.cancelEvent();
        }
    }
}
