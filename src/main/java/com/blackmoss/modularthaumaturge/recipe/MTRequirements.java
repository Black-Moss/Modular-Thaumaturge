package com.blackmoss.modularthaumaturge.recipe;

import cn.howxu.mmcr.api.capability.status.BuiltinFailureReasons;
import cn.howxu.mmcr.publicapi.recipe.IoDirection;
import cn.howxu.mmcr.publicapi.recipe.extension.*;
import cn.howxu.mmcr.publicapi.recipe.requirement.RequirementExecution;
import cn.howxu.mmcr.publicapi.recipe.requirement.RequirementExtension;
import cn.howxu.mmcr.publicapi.recipe.requirement.RequirementKind;
import cn.howxu.mmcr.publicapi.recipe.requirement.RequirementKinds;
import com.blackmoss.modularthaumaturge.ModularThaumaturge;
import com.blackmoss.modularthaumaturge.common.AuraAmounts;
import com.blackmoss.modularthaumaturge.hatch.EssentiaCapability;
import com.blackmoss.modularthaumaturge.hatch.MTHatchKinds;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.*;

public final class MTRequirements {
    private static final ResourceLocation ESSENTIA_ID = TTIds.rl("essentia");
    private static final Codec<IoDirection> IO_CODEC = Codec.STRING.comapFlatMap(
            value -> switch (value.toLowerCase(Locale.ROOT)) {
                case "input" -> DataResult.success(IoDirection.INPUT);
                case "output" -> DataResult.success(IoDirection.OUTPUT);
                default -> DataResult.error(() -> "Unknown IO direction: " + value);
            },
            value -> value == IoDirection.INPUT ? "input" : "output");
    public static final RequirementKind<EssentiaPayload> ESSENTIA = registerEssentia();
    private static final ResourceLocation VIS_ID = TTIds.rl("vis");
    public static final RequirementKind<AuraPayload> VIS =
            registerAura("vis", VIS_ID, MTHatchKinds.VIS.id(), "vis");
    private static final ResourceLocation FLUX_ID = TTIds.rl("flux");
    public static final RequirementKind<AuraPayload> FLUX =
            registerAura("flux", FLUX_ID, MTHatchKinds.FLUX.id(), "flux");

    private static RequirementKind<AuraPayload> registerAura(
            String path,
            ResourceLocation requirementId,
            ResourceLocation capabilityId,
            String tag) {
        return RequirementKinds.register(new RequirementExtension<>() {
            @Override
            public ResourceLocation id() {
                return requirementId;
            }

            @Override
            public Set<ResourceLocation> capabilityIds() {
                return Set.of(capabilityId);
            }

            @Override
            public MapCodec<AuraPayload> codec() {
                return AuraPayload.CODEC;
            }

            @Override
            public IoDirection io(AuraPayload value) {
                return value.io();
            }

            @Override
            public List<String> tags(AuraPayload value) {
                return List.of(tag);
            }

            @Override
            public AuraPayload copy(AuraPayload value) {
                return new AuraPayload(value.amount(), value.io(), value.chunkRange(),
                        value.minPerChunk(), value.maxPerChunk());
            }

            @Override
            public TypePresentation presentation() {
                return new TypePresentation(
                        "requirement." + requirementId,
                        "requirement." + requirementId + ".description");
            }

            @Override
            public RequirementExecution<AuraPayload> execution() {
                return (value, context) -> planAura(path, requirementId, capabilityId, value, context);
            }
        });
    }

    private static RequirementPlanSpec planAura(
            String path,
            ResourceLocation requirementId,
            ResourceLocation capabilityId,
            AuraPayload value,
            PlanningView context) {
        List<CapabilityAccess> caps = context.capabilities().stream()
                .filter(cap -> cap.kindId().equals(capabilityId) && cap.directions().contains(value.io()))
                .toList();
        if (caps.isEmpty() || value.amount() <= 0.0F)
            return context.blocked(context.failure(ModularThaumaturge.id("missing_" + path + "_hatch"),
                    requirementId, Map.of("reason", "missing_hatch")));

        OperationPlanner planner = getPlanner(value, caps);
        return context.deferred(context.requestedParallelism(), planner, null);
    }

    private static OperationPlanner getPlanner(AuraPayload value, List<CapabilityAccess> caps) {
        long amountMilli = AuraAmounts.toMilli(value.amount());
        CapabilityAccess cap = caps.getFirst();
        boolean insert = value.io() == IoDirection.OUTPUT;

        return (parallelism, ignored) -> {
            if (amountMilli <= 0L) return new OperationBatch(List.of(), null);
            RecipeOperation operation = cap.prepareValue(value.io(), parallelism,
                    Math.multiplyExact(parallelism, amountMilli), insert);
            return new OperationBatch(List.of(operation), null);
        };
    }

    private static RequirementKind<EssentiaPayload> registerEssentia() {
        return RequirementKinds.register(new RequirementExtension<>() {
            @Override
            public ResourceLocation id() {
                return ESSENTIA_ID;
            }

            @Override
            public Set<ResourceLocation> capabilityIds() {
                return Set.of(MTHatchKinds.ESSENTIA.id());
            }

            @Override
            public MapCodec<EssentiaPayload> codec() {
                return EssentiaPayload.CODEC;
            }

            @Override
            public IoDirection io(EssentiaPayload value) {
                return value.io();
            }

            @Override
            public List<String> tags(EssentiaPayload value) {
                return List.of("essentia");
            }

            @Override
            public EssentiaPayload copy(EssentiaPayload value) {
                return new EssentiaPayload(value.aspects(), value.io());
            }

            @Override
            public TypePresentation presentation() {
                return new TypePresentation("requirement." + ESSENTIA_ID,
                        "requirement." + ESSENTIA_ID + ".description");
            }

            @Override
            public RequirementExecution<EssentiaPayload> execution() {
                return new RequirementExecution<>() {
                    @Override
                    public RequirementPlanSpec plan(EssentiaPayload value, PlanningView context) {
                        return planEssentia(value, context);
                    }

                    @Override
                    public List<ResourceWakeupSpec<?>> resourceWakeups(EssentiaPayload value) {
                        if (value.io() == IoDirection.INPUT)
                            return List.of(new ResourceWakeupSpec<>(
                                    Set.of(BuiltinFailureReasons.MISSING_INPUT.id(), ModularThaumaturge.id("missing_essentia_bus")),
                                    ResourceWakeupSpec.Reason.INPUT_AVAILABLE,
                                    EssentiaCapability.AspectResource.class,
                                    ignored -> true));
                        return List.of(new ResourceWakeupSpec<>(
                                Set.of(BuiltinFailureReasons.MISSING_OUTPUT.id()),
                                ResourceWakeupSpec.Reason.OUTPUT_CAPACITY,
                                EssentiaCapability.AspectResource.class,
                                ignored -> true));
                    }
                };
            }
        });
    }

    private static RequirementPlanSpec planEssentia(EssentiaPayload value, PlanningView context) {
        List<CapabilityAccess> caps = context.capabilities().stream()
                .filter(cap -> cap.kindId().equals(MTHatchKinds.ESSENTIA.id())
                        && cap.directions().contains(value.io()))
                .toList();
        if (caps.isEmpty() || value.aspects().isEmpty())
            return context.blocked(context.failure(ModularThaumaturge.id("missing_essentia_bus"),
                    ESSENTIA_ID, Map.of("reason", "missing_hatch")));

        OperationPlanner planner = getPlanner(value, caps);
        return context.deferred(context.requestedParallelism(), planner, null);
    }

    private static OperationPlanner getPlanner(EssentiaPayload value, List<CapabilityAccess> caps) {
        CapabilityAccess cap = caps.getFirst();
        boolean insert = value.io() == IoDirection.OUTPUT;

        return (parallelism, ignored) -> {
            if (value.aspects().isEmpty()) return new OperationBatch(List.of(), null);
            List<ResourceAction<EssentiaCapability.AspectResource>> actions = new ArrayList<>();
            for (AspectInstance entry : value.aspects().entries()) {
                String aspectId = entry.aspect().unwrapKey().map(key -> key.location().toString()).orElse(null);
                if (aspectId == null) return new OperationBatch(List.of(), null);
                actions.add(new ResourceAction<>(0, new EssentiaCapability.AspectResource(aspectId),
                        Math.multiplyExact(parallelism, entry.amount()), insert));
            }
            RecipeOperation operation = cap.prepareResources(value.io(), parallelism, actions);
            return new OperationBatch(List.of(operation), null);
        };
    }

    public record AuraPayload(
            float amount,
            IoDirection io,
            int chunkRange,
            float minPerChunk,
            float maxPerChunk) {
        public static final MapCodec<AuraPayload> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.FLOAT.fieldOf("amount").forGetter(AuraPayload::amount),
                IO_CODEC.optionalFieldOf("io", IoDirection.INPUT).forGetter(AuraPayload::io),
                Codec.INT.optionalFieldOf("chunk_range", 0).forGetter(AuraPayload::chunkRange),
                Codec.FLOAT.optionalFieldOf("min_per_chunk", 0.0F).forGetter(AuraPayload::minPerChunk),
                Codec.FLOAT.optionalFieldOf("max_per_chunk", 32766.0F).forGetter(AuraPayload::maxPerChunk)
        ).apply(instance, AuraPayload::new));
    }

    public record EssentiaPayload(AspectList aspects, IoDirection io) {
        public static final MapCodec<EssentiaPayload> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                AspectList.CODEC.fieldOf("aspects").forGetter(EssentiaPayload::aspects),
                IO_CODEC.optionalFieldOf("io", IoDirection.INPUT).forGetter(EssentiaPayload::io)
        ).apply(instance, EssentiaPayload::new));
    }
}
