package fr.machiasirene;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Le modèle de la sirène : buste, tête et cheveux, puis une queue de quatre morceaux articulés.
 * Le découpage de la texture (texOffs) est le même que dans {@code tools/Textures.java}.
 */
public class SirenModel extends EntityModel<SirenRenderState> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Machiasirene.id("siren"), "main");

	private static final int TAIL_PARTS = 4;
	/** Inclinaison vers l'avant quand elle nage vite. */
	private static final float SWIM_TILT = 1.0F;

	private final ModelPart hips;
	private final ModelPart head;
	private final ModelPart mouth;
	private final ModelPart lock;
	private final ModelPart lockEnd;
	private final ModelPart leftArm;
	private final ModelPart rightArm;
	private final ModelPart[] tail = new ModelPart[TAIL_PARTS];

	public SirenModel(ModelPart root) {
		super(root);
		this.hips = root.getChild("hips");
		ModelPart body = hips.getChild("body");
		this.head = body.getChild("head");
		this.mouth = head.getChild("mouth");
		this.lock = head.getChild("lock");
		this.lockEnd = lock.getChild("lock_end");
		this.leftArm = body.getChild("left_arm");
		this.rightArm = body.getChild("right_arm");
		ModelPart parent = hips;
		for (int i = 0; i < TAIL_PARTS; i++) {
			parent = parent.getChild("tail_" + i);
			tail[i] = parent;
		}
	}

	/** Les boîtes du modèle ; l'ensemble est réduit pour qu'elle ait à peu près la taille d'un joueur. */
	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		// Le bassin est le centre de rotation : le buste part vers le haut, la queue vers le bas.
		PartDefinition hips = mesh.getRoot().addOrReplaceChild("hips", CubeListBuilder.create(), PartPose.offset(0.0F, -1.0F, 0.0F));
		PartDefinition body = hips.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(104, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 10.0F, 4.0F), PartPose.offset(0.0F, -10.0F, 0.0F));

		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
				.texOffs(46, 0).addBox(-4.5F, -9.0F, -4.5F, 9.0F, 2.0F, 9.0F)       // cheveux, dessus
				.texOffs(82, 0).addBox(-4.5F, -8.5F, 3.0F, 9.0F, 9.0F, 2.0F)        // cheveux, arrière
				.texOffs(32, 0).addBox(-4.8F, -8.0F, -1.6F, 1.0F, 10.0F, 6.0F)      // mèches des côtés
				.texOffs(32, 0).addBox(3.8F, -8.0F, -1.6F, 1.0F, 10.0F, 6.0F)
				.texOffs(52, 12).addBox(-4.4F, -7.4F, -4.6F, 4.0F, 2.0F, 1.0F)      // frange
				.texOffs(64, 12).addBox(2.0F, -7.4F, -4.6F, 2.0F, 1.0F, 1.0F)
				.texOffs(72, 12).addBox(-4.5F, -9.5F, -4.7F, 9.0F, 1.0F, 1.0F)      // diadème
				.texOffs(112, 22).addBox(-2.5F, -11.7F, -4.4F, 5.0F, 3.0F, 1.0F)    // coquillage
				.texOffs(22, 30).addBox(4.4F, -7.5F, -2.9F, 1.0F, 3.0F, 3.0F),      // étoile de mer
				PartPose.ZERO);
		head.addOrReplaceChild("mouth", CubeListBuilder.create().texOffs(46, 12).addBox(-1.0F, -2.0F, -4.05F, 2.0F, 2.0F, 0.0F), PartPose.ZERO);
		PartDefinition lock = head.addOrReplaceChild("lock", CubeListBuilder.create()
				.texOffs(0, 16).addBox(-4.5F, 0.0F, -1.0F, 9.0F, 8.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 4.2F));
		lock.addOrReplaceChild("lock_end", CubeListBuilder.create()
				.texOffs(22, 16).addBox(-3.5F, 0.0F, -1.0F, 7.0F, 6.0F, 2.0F), PartPose.offset(0.0F, 8.0F, 0.0F));

		CubeListBuilder arm = CubeListBuilder.create().texOffs(40, 16).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 11.0F, 3.0F);
		body.addOrReplaceChild("left_arm", arm, PartPose.offset(5.5F, 1.0F, 0.0F));
		body.addOrReplaceChild("right_arm", arm, PartPose.offset(-5.5F, 1.0F, 0.0F));

		PartDefinition tail0 = hips.addOrReplaceChild("tail_0", CubeListBuilder.create()
				.texOffs(52, 16).addBox(-4.0F, 0.0F, -2.5F, 8.0F, 5.0F, 5.0F), PartPose.ZERO);
		PartDefinition tail1 = tail0.addOrReplaceChild("tail_1", CubeListBuilder.create()
				.texOffs(78, 16).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 5.0F, 4.0F), PartPose.offset(0.0F, 5.0F, 0.0F));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail_2", CubeListBuilder.create()
				.texOffs(98, 16).addBox(-2.0F, 0.0F, -1.5F, 4.0F, 5.0F, 3.0F), PartPose.offset(0.0F, 5.0F, 0.0F));
		PartDefinition tail3 = tail2.addOrReplaceChild("tail_3", CubeListBuilder.create()
				.texOffs(112, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 5.0F, 0.0F));
		for (int side = -1; side <= 1; side += 2) {
			String name = side < 0 ? "right" : "left";
			tail0.addOrReplaceChild(name + "_hip_fin", CubeListBuilder.create()
					.texOffs(0, 30).addBox(side * 0.5F - 0.5F, -0.5F, -2.0F, 1.0F, 5.0F, 4.0F),
					PartPose.offsetAndRotation(side * 4.0F, 2.0F, 0.0F, 0.0F, 0.0F, -side * 0.6F));
			tail3.addOrReplaceChild(name + "_fluke", CubeListBuilder.create()
					.texOffs(10, 30).addBox(side * 1.2F - 2.5F, 0.0F, -0.5F, 5.0F, 10.0F, 1.0F),
					PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, -side * 0.75F));
		}
		return LayerDefinition.create(mesh, 128, 64).apply(MeshTransformer.scaling(0.85F));
	}

	/** Ondulation de la queue et des cheveux, corps penché à la nage, bras ouverts et bouche ronde au chant. */
	@Override
	public void setupAnim(SirenRenderState state) {
		super.setupAnim(state);
		float time = state.ageInTicks / 20.0F;
		float sing = state.singAmount;
		float swim = state.isInWater ? Math.min(1.0F, state.walkAnimationSpeed * 2.5F) * (1.0F - sing) : 0.0F;

		hips.xRot = SWIM_TILT * swim;
		for (int i = 0; i < TAIL_PARTS; i++) {
			tail[i].xRot = 0.1F + Mth.sin(time * (2.6F + 3.0F * swim) - i * 0.8F) * (0.1F + i * 0.07F);
		}
		head.xRot = state.xRot * Mth.DEG_TO_RAD * (1.0F - swim) - 0.8F * hips.xRot - 0.12F * sing;
		head.yRot = state.yRot * Mth.DEG_TO_RAD;
		head.zRot = Mth.sin(time * 1.8F) * 0.07F * sing;
		mouth.visible = sing > 0.5F;
		lock.xRot = 0.12F + Mth.sin(time * 1.3F) * 0.07F + 0.5F * swim;
		lockEnd.xRot = 0.1F + Mth.sin(time * 1.3F - 0.9F) * 0.12F;

		float spread = 0.28F + Mth.sin(time * 1.6F) * 0.1F + sing;
		leftArm.zRot = -spread;
		rightArm.zRot = spread;
		leftArm.xRot = -0.2F * (1.0F - sing) - 0.5F * sing + 0.5F * swim;
		rightArm.xRot = leftArm.xRot;
	}
}
