package net.furtitwo.createstuffadditions.client;

import net.furtitwo.createstuffadditions.compat.sable.SubLevels;
import net.furtitwo.createstuffadditions.item.GrapplinHook;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * In 3rd person the arm holding the whisk points at the hooked block (the other arm keeps its own pose), never
 * swinging more than {@link #MAX_INWARD} across the body, and easing toward new angles instead of snapping.
 * The aim is solved in the model's own frame, after the whole-body rotations the renderer applies (body yaw, elytra
 * flight, swimming, riptide spin). {@link #itemPosition} is the start of the chain drawn by {@link GrapplinChainRenderer}.
 */
public final class GrapplinArmPose {
	private static final float MODEL_SCALE = 0.9375f; // PlayerRenderer#scale
	private static final double ARM_LENGTH = 0.8;
	private static final float MAX_INWARD = 22.5f * Mth.DEG_TO_RAD;
	private static final double EASING_SPEED = 12;
	private static final long RESET_NANOS = 250_000_000L;
	/** Eased {xRot, yRot, last update nanos} per entity and arm, as last drawn. */
	private static final Map<LivingEntity, double[][]> EASED = new WeakHashMap<>();

	/** Constructor arguments of the {@code CREATE_SA_GRAPPLIN_HOOKED} arm pose, added by META-INF/enumextensions.json. */
	public static final EnumProxy<HumanoidModel.ArmPose> POINT_AT_HOOK = new EnumProxy<>(HumanoidModel.ArmPose.class, false, (IArmPoseTransformer) GrapplinArmPose::apply);

	private GrapplinArmPose() {
	}

	public static HumanoidArm armOf(LivingEntity entity, InteractionHand hand) {
		return hand == InteractionHand.MAIN_HAND ? entity.getMainArm() : entity.getMainArm().getOpposite();
	}

	private static void apply(HumanoidModel<?> model, LivingEntity entity, HumanoidArm arm) {
		ItemStack stack = entity.getItemInHand(arm == entity.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
		if (!GrapplinHook.isHooked(stack))
			return;
		Aim aim = aim(entity, arm, stack, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
		ModelPart part = arm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
		double[][] arms = EASED.computeIfAbsent(entity, e -> new double[2][]);
		double[] eased = arms[arm.ordinal()];
		long now = System.nanoTime();
		if (eased == null || now - eased[2] > RESET_NANOS) // just hooked or seen again: ease in from the current pose
			eased = arms[arm.ordinal()] = new double[] { part.xRot, clampInward(arm, Mth.wrapDegrees(part.yRot * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD), now };
		// Frame-rate independent easing. Yaw is eased linearly, not the shortest way round:
		// each arm's allowed range never crosses the body, so neither does the path inside it.
		double t = 1 - Math.exp(-(now - eased[2]) / 1.0E9 * EASING_SPEED);
		eased[0] += (aim.xRot - eased[0]) * t;
		eased[1] += (aim.yRot - eased[1]) * t;
		eased[2] = now;
		part.xRot = (float) eased[0];
		part.yRot = (float) eased[1];
		part.zRot = 0;
	}

	/** Where the whisk in {@code hand} is: at the end of the (eased) aimed arm, or at the screen corner in first person. */
	public static Vec3 itemPosition(LivingEntity entity, InteractionHand hand, ItemStack stack, Camera camera, float partialTick) {
		HumanoidArm arm = armOf(entity, hand);
		Minecraft minecraft = Minecraft.getInstance();
		if (entity == minecraft.getCameraEntity() && minecraft.options.getCameraType().isFirstPerson()) {
			Vector3f offset = new Vector3f(camera.getLookVector()).mul(0.6f).add(new Vector3f(camera.getUpVector()).mul(-0.3f))
					.add(new Vector3f(camera.getLeftVector()).mul(arm == HumanoidArm.RIGHT ? -0.35f : 0.35f));
			return camera.getPosition().add(offset.x(), offset.y(), offset.z());
		}
		Aim aim = aim(entity, arm, stack, partialTick);
		double[][] arms = EASED.get(entity);
		double[] eased = arms == null ? null : arms[arm.ordinal()];
		boolean fresh = eased != null && System.nanoTime() - eased[2] <= RESET_NANOS;
		float xRot = fresh ? (float) eased[0] : aim.xRot;
		float yRot = fresh ? (float) eased[1] : aim.yRot;
		// The arm hangs along model +Y, rotated Z * Y * X
		float sinX = Mth.sin(xRot);
		Vector3f direction = toWorld(aim.root, new Vector3f(sinX * Mth.sin(yRot), Mth.cos(xRot), sinX * Mth.cos(yRot)));
		return aim.shoulder.add(direction.x() * ARM_LENGTH, direction.y() * ARM_LENGTH, direction.z() * ARM_LENGTH);
	}

	private static Aim aim(LivingEntity entity, HumanoidArm arm, ItemStack stack, float partialTick) {
		float scale = entity.getScale(); // applied before the body rotations
		Vector3f offset = new Vector3f(0, entity.isCrouching() ? -0.125f * scale : 0, 0); // PlayerRenderer#getRenderOffset
		Quaternionf root = rootRotation(entity, partialTick, offset, scale);
		// Shoulder pivot in model pixels: x = -5 / 5, y = 2 (5.2 when crouching)
		offset.add(toWorld(root, new Vector3f(arm == HumanoidArm.RIGHT ? -5 : 5, entity.isCrouching() ? 5.2f : 2, 0).div(16).sub(0, 1.501f, 0).mul(MODEL_SCALE * scale)));
		Vec3 shoulder = entity.getPosition(partialTick).add(offset.x(), offset.y(), offset.z());

		// Direction to the hook in model space: undo the body rotation, then the model's (-1, -1, 1) flip
		Vec3 to = SubLevels.toWorld(entity.level(), Vec3.atCenterOf(GrapplinHook.hookPos(stack))).subtract(shoulder);
		Vector3f local = new Quaternionf(root).conjugate().transform(to.toVector3f()).mul(-1, -1, 1);
		if (local.lengthSquared() < 1.0E-8f)
			local.set(0, 0, -1);
		local.normalize();
		// Direction (sin x sin y, cos x, sin x cos y), with x in [-pi, 0] like the bow pose (-pi/2 = straight ahead)
		float xRot = (float) -Math.acos(Mth.clamp(local.y(), -1f, 1f));
		float yRot = clampInward(arm, (float) Math.atan2(-local.x(), -local.z()));
		return new Aim(shoulder, root, xRot, yRot);
	}

	/** Positive yaw turns toward the model's right. Past the limit, snaps to the nearer of the limit or straight back. */
	private static float clampInward(HumanoidArm arm, float yRot) {
		float inward = arm == HumanoidArm.RIGHT ? -yRot : yRot;
		if (inward > MAX_INWARD)
			inward = inward - MAX_INWARD < Mth.PI - inward ? MAX_INWARD : -Mth.PI;
		return arm == HumanoidArm.RIGHT ? -inward : inward;
	}

	/**
	 * In all body rotation of {@code LivingEntityRenderer} / {@code PlayerRenderer#setupRotations}: body yaw, riptide
	 * spin, elytra tilt and roll, swimming tilt. The swimming translation is added to {@code offset}, in world space.
	 */
	private static Quaternionf rootRotation(LivingEntity entity, float partialTick, Vector3f offset, float scale) {
		Quaternionf rootRot = new Quaternionf();
		float xRot = entity.getXRot();
		if (entity.getPose() != Pose.SLEEPING)
			rootRot.rotateY((180 - Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot)) * Mth.DEG_TO_RAD);
		boolean spinning = entity.isAutoSpinAttack();
		if (spinning)
			rootRot.rotateX((-90 - xRot) * Mth.DEG_TO_RAD).rotateY((entity.tickCount + partialTick) * -75 * Mth.DEG_TO_RAD);
		if (!(entity instanceof AbstractClientPlayer player))
			return rootRot;
		if (player.isFallFlying()) {
			float ticks = player.getFallFlyingTicks() + partialTick;
			if (!spinning)
				rootRot.rotateX(Mth.clamp(ticks * ticks / 100f, 0, 1) * (-90 - xRot) * Mth.DEG_TO_RAD);
			Vec3 view = player.getViewVector(partialTick);
			Vec3 motion = player.getDeltaMovementLerped(partialTick);
			double lengths = motion.horizontalDistanceSqr() * view.horizontalDistanceSqr();
			if (lengths > 0) {
				double cos = (motion.x * view.x + motion.z * view.z) / Math.sqrt(lengths);
				rootRot.rotateY((float) (Math.signum(motion.x * view.z - motion.z * view.x) * Math.acos(Mth.clamp(cos, -1, 1))));
			}
		} else if (player.getSwimAmount(partialTick) > 0) {
			float target = player.isInWater() || player.isInFluidType((type, height) -> player.canSwimInFluidType(type)) ? -90 - xRot : -90;
			rootRot.rotateX(Mth.lerp(player.getSwimAmount(partialTick), 0, target) * Mth.DEG_TO_RAD);
			if (player.isVisuallySwimming())
				offset.add(rootRot.transform(new Vector3f(0, -1, 0.3f).mul(scale)));
		}
		return rootRot;
	}

	/** Model space (before the renderer's (-1, -1, 1) flip) to world space, through the body rotation. */
	private static Vector3f toWorld(Quaternionf root, Vector3f model) {
		return root.transform(model.mul(-1, -1, 1));
	}

	private record Aim(Vec3 shoulder, Quaternionf root, float xRot, float yRot) {
	}
}
