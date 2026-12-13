package net.foxyas.changedaddon.advancements.critereon;

import com.google.gson.JsonObject;
import net.foxyas.changedaddon.ChangedAddonMod;
import net.foxyas.changedaddon.advancements.critereon.api.DynamicTransfurPredicate;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.advancements.critereon.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Objects;

public class TouchLatexInsulatorTrigger extends SimpleCriterionTrigger<TouchLatexInsulatorTrigger.TriggerInstance> {

    public static final ResourceLocation ID = ChangedAddonMod.resourceLoc("touch_latex_insulator");

    @Override
    public @NotNull ResourceLocation getId() {
        return ID;
    }

    @Override
    protected @NotNull TriggerInstance createInstance(JsonObject json, @NotNull ContextAwarePredicate playerPredicate, @NotNull DeserializationContext context) {
        DynamicTransfurPredicate transfurPredicate = DynamicTransfurPredicate.IS_TRANSFURED_ANY;
        if (json.has("transfur") && !json.get("transfur").isJsonNull()) {
            transfurPredicate = DynamicTransfurPredicate.jsonElement(json.get("transfur"));
        }

        @Nullable String triggerContext = json.has("context") && !json.get("context").isJsonNull()
                ? GsonHelper.getAsString(json, "context")
                : null;

        return new TriggerInstance(playerPredicate, transfurPredicate, triggerContext);
    }

    /**
     * Call this when the player steps into the solvent / latex insulator.
     *
     * @param player  The server player being checked.
     * @param context Optional context string (e.g. "solvent"), or null to match any context.
     */
    public void trigger(ServerPlayer player, @Nullable String context) {
        this.trigger(player, instance -> instance.matches(player, context));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        public static final String STEP_INTO = "step_into";

        private final DynamicTransfurPredicate transfurPredicate;
        @Nullable
        private final String context;

        public TriggerInstance(
                ContextAwarePredicate playerPredicate,
                DynamicTransfurPredicate transfurPredicate,
                @Nullable String context
        ) {
            super(TouchLatexInsulatorTrigger.ID, playerPredicate);
            this.transfurPredicate = transfurPredicate;
            this.context = context;
        }

        public static TriggerInstance stepIntoSolvent(@Nullable DynamicTransfurPredicate transfurPredicate) {
            return stepIntoSolvent(transfurPredicate, STEP_INTO);
        }

        public static TriggerInstance stepIntoSolvent(
                @Nullable DynamicTransfurPredicate transfurPredicate,
                @Nullable String context
        ) {
            return new TriggerInstance(
                    ContextAwarePredicate.ANY,
                    transfurPredicate != null ? transfurPredicate : DynamicTransfurPredicate.IS_TRANSFURED_ANY,
                    context
            );
        }

        public boolean matches(ServerPlayer player, @Nullable String context) {
            if (this.context != null && !Objects.equals(this.context, context)) {
                return false;
            }
            if (this.transfurPredicate != null) {
                return ProcessTransfur.getPlayerTransfurVariantSafe(player).map(transfurPredicate::matches).orElse(false);
            }
            return true;
        }

        @Override
        public @NotNull JsonObject serializeToJson(@NotNull SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            if (this.transfurPredicate != null) {
                json.add("transfur", this.transfurPredicate.toJson());
            }
            if (this.context != null) {
                json.addProperty("context", this.context);
            }
            return json;
        }

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private ContextAwarePredicate playerPredicate = ContextAwarePredicate.ANY;
            private DynamicTransfurPredicate transfurPredicate = DynamicTransfurPredicate.IS_TRANSFURED_ANY;
            @Nullable
            private String context = null;

            public Builder player(ContextAwarePredicate playerPredicate) {
                this.playerPredicate = playerPredicate;
                return this;
            }

            public Builder transfur(DynamicTransfurPredicate transfurPredicate) {
                this.transfurPredicate = transfurPredicate;
                return this;
            }

            public Builder transfur(DynamicTransfurPredicate.Builder transfurBuilder) {
                this.transfurPredicate = transfurBuilder.build();
                return this;
            }

            public Builder context(@Nullable String context) {
                this.context = context;
                return this;
            }

            public TriggerInstance build() {
                return new TriggerInstance(this.playerPredicate, this.transfurPredicate, this.context);
            }
        }
    }
}