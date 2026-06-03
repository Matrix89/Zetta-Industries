package com.bymarcin.zettaindustries.battery.client.model;

import com.bymarcin.zettaindustries.battery.block.BatteryGlassBlock;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public final class BatteryGlassConnectedModel implements IUnbakedGeometry<BatteryGlassConnectedModel> {
    private static final int VARIANT_COUNT = 16;
    private static final int TEXTURE_TOP = 1;
    private static final int TEXTURE_BOTTOM = 2;
    private static final int TEXTURE_LEFT = 4;
    private static final int TEXTURE_RIGHT = 8;

    public static final Loader LOADER = new Loader();

    private BatteryGlassConnectedModel() {
    }

    @Override
    public BakedModel bake(IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState, ItemOverrides overrides) {
        TextureAtlasSprite[] sprites = new TextureAtlasSprite[VARIANT_COUNT];
        for (int i = 0; i < sprites.length; i++) {
            sprites[i] = spriteGetter.apply(context.getMaterial("glass_" + i));
        }
        return new Baked(sprites, modelState, context.getTransforms(), context.isGui3d(), context.useBlockLight(), context.useAmbientOcclusion(), overrides);
    }

    public static final class Loader implements IGeometryLoader<BatteryGlassConnectedModel> {
        private Loader() {
        }

        @Override
        public BatteryGlassConnectedModel read(JsonObject jsonObject, JsonDeserializationContext deserializationContext) throws JsonParseException {
            return new BatteryGlassConnectedModel();
        }
    }

    private static final class Baked implements BakedModel {
        private static final ModelProperty<Integer> FACE_CONNECTIONS = new ModelProperty<>();
        private static final Vector3f FROM = new Vector3f(0.0F, 0.0F, 0.0F);
        private static final Vector3f TO = new Vector3f(16.0F, 16.0F, 16.0F);
        private static final BlockFaceUV FULL_FACE_UV = new BlockFaceUV(new float[]{0.0F, 0.0F, 16.0F, 16.0F}, 0);
        private static final ChunkRenderTypeSet RENDER_TYPES = ChunkRenderTypeSet.of(RenderType.cutout());

        private final TextureAtlasSprite particle;
        private final List<BakedQuad>[][] quads;
        private final ItemTransforms transforms;
        private final boolean gui3d;
        private final boolean usesBlockLight;
        private final boolean ambientOcclusion;
        private final ItemOverrides overrides;

        @SuppressWarnings("unchecked")
        private Baked(TextureAtlasSprite[] sprites, ModelState modelState, ItemTransforms transforms, boolean gui3d, boolean usesBlockLight, boolean ambientOcclusion, ItemOverrides overrides) {
            this.particle = sprites[0];
            this.quads = new List[Direction.values().length][VARIANT_COUNT];
            this.transforms = transforms;
            this.gui3d = gui3d;
            this.usesBlockLight = usesBlockLight;
            this.ambientOcclusion = ambientOcclusion;
            this.overrides = overrides;

            FaceBakery bakery = new FaceBakery();
            for (Direction face : Direction.values()) {
                for (int mask = 0; mask < VARIANT_COUNT; mask++) {
                    BlockElementFace elementFace = new BlockElementFace(face, BlockElementFace.NO_TINT, "#glass_" + mask, FULL_FACE_UV);
                    BakedQuad quad = bakery.bakeQuad(FROM, TO, elementFace, sprites[mask], face, modelState, null, true);
                    this.quads[face.ordinal()][mask] = List.of(quad);
                }
            }
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
            if (side == null && state == null) {
                return allItemQuads();
            }
            if (side == null) {
                return List.of();
            }
            return quads[side.ordinal()][0];
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData data, @Nullable RenderType renderType) {
            if (renderType != null && renderType != RenderType.cutout()) {
                return List.of();
            }
            if (side == null && state == null) {
                return allItemQuads();
            }
            if (side == null) {
                return List.of();
            }

            Integer packedConnections = data.get(FACE_CONNECTIONS);
            int mask = packedConnections == null ? 0 : (packedConnections >> (side.ordinal() * 4)) & 0xF;
            return quads[side.ordinal()][mask];
        }

        @Override
        public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
            int packedConnections = 0;
            for (Direction face : Direction.values()) {
                packedConnections |= faceConnections(level, pos, face) << (face.ordinal() * 4);
            }
            return modelData.derive().with(FACE_CONNECTIONS, packedConnections).build();
        }

        private static int faceConnections(BlockAndTintGetter level, BlockPos pos, Direction face) {
            return connectionBit(level, pos, textureTop(face), TEXTURE_TOP)
                    | connectionBit(level, pos, textureBottom(face), TEXTURE_BOTTOM)
                    | connectionBit(level, pos, textureLeft(face), TEXTURE_LEFT)
                    | connectionBit(level, pos, textureRight(face), TEXTURE_RIGHT);
        }

        private static int connectionBit(BlockAndTintGetter level, BlockPos pos, Direction direction, int bit) {
            BlockState neighbor = level.getBlockState(pos.relative(direction));
            return neighbor.getBlock() instanceof BatteryGlassBlock ? bit : 0;
        }

        private static Direction textureTop(Direction face) {
            return switch (face) {
                case DOWN -> Direction.SOUTH;
                case UP -> Direction.NORTH;
                case NORTH, SOUTH, WEST, EAST -> Direction.UP;
            };
        }

        private static Direction textureBottom(Direction face) {
            return switch (face) {
                case DOWN -> Direction.NORTH;
                case UP -> Direction.SOUTH;
                case NORTH, SOUTH, WEST, EAST -> Direction.DOWN;
            };
        }

        private static Direction textureLeft(Direction face) {
            return switch (face) {
                case DOWN, UP -> Direction.WEST;
                case NORTH -> Direction.EAST;
                case SOUTH -> Direction.WEST;
                case WEST -> Direction.NORTH;
                case EAST -> Direction.SOUTH;
            };
        }

        private static Direction textureRight(Direction face) {
            return switch (face) {
                case DOWN, UP -> Direction.EAST;
                case NORTH -> Direction.WEST;
                case SOUTH -> Direction.EAST;
                case WEST -> Direction.SOUTH;
                case EAST -> Direction.NORTH;
            };
        }

        private List<BakedQuad> allItemQuads() {
            List<BakedQuad> result = new ArrayList<>(Direction.values().length);
            for (Direction face : Direction.values()) {
                result.addAll(quads[face.ordinal()][0]);
            }
            return result;
        }

        @Override
        public boolean useAmbientOcclusion() {
            return ambientOcclusion;
        }

        @Override
        public boolean isGui3d() {
            return gui3d;
        }

        @Override
        public boolean usesBlockLight() {
            return usesBlockLight;
        }

        @Override
        public boolean isCustomRenderer() {
            return false;
        }

        @Override
        public TextureAtlasSprite getParticleIcon() {
            return particle;
        }

        @Override
        public ItemTransforms getTransforms() {
            return transforms;
        }

        @Override
        public ItemOverrides getOverrides() {
            return overrides;
        }

        @Override
        public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
            return RENDER_TYPES;
        }
    }
}
