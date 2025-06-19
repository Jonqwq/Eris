package org.eris.modules.impl.render;

import org.eris.modules.Category;
import org.eris.modules.Module;
import org.eris.modules.value.impl.BoolValue;
import org.eris.modules.value.impl.NumberValue;

public class BetterCamera extends Module {
    public final BoolValue noClip = new BoolValue("No Clip", false);
    public final NumberValue cameraDistance = new NumberValue("3rd Camera Distance", 4, 0, 10, 0.5);
    public final BoolValue smoothAnimation = new BoolValue("Smooth", true);
    public final BoolValue hurtCamera = new BoolValue("Hurt Camera", false);
    public final NumberValue hurtModify = new NumberValue("Hurt Modify", 0.0, 0.0, 5.0, 0.1, hurtCamera::getValue);
    public final BoolValue motionCamera = new BoolValue("Motion Camera", false);
    public final NumberValue motionModify = new NumberValue("Motion Modify", 2.0, 0.1, 5.0, 0.1, motionCamera::getValue);

    public BetterCamera() {
        super("BetterCamera", Category.Render);
    }
}
