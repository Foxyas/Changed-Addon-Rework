@Override
public boolean onPattedBy(LivingEntity patter, InteractionHand hand) {
    if (!(patter.level() instanceof ServerLevel)) return false;
    if (patter instanceof ServerPlayer serverPlayer) {
        ChangedAddonCriteriaTriggers.PAT_ENTITY_TRIGGER.trigger(serverPlayer, this, "pats_on_the_beast");
    }
    if (!(patter instanceof Player player)) {
        return false;
    }

    ParticlesUtil.sendParticles(player.level(),
            ChangedParticles.emote(this, Emote.ANGRY),
            this.getX(),
            this.getY() + (double) this.getDimensions(this.getPose()).height + 0.65,
            this.getZ(),
            0.0f,
            0.0f,
            0.0f, 1, 0f
    );

    increaseAngerAt(player, 30, true);

    String id;
    if (getActiveAnger(true) >= 60) {
        if (player.hurt(this.damageSources().mobAttack(this), (float) (this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.75f))) {
            Vec3 pushVec = player.position().subtract(this.position()).normalize();
            spawnThunderBolt(player.getEyePosition(), 8f);
            FoxyasUtil.repairAllItems(player, 125);

            player.knockback(20, pushVec.x, pushVec.z);
        }

        String damageWarnId = "pat.damage_after_warn";
        // Check if it's in remaining keys, and mark it in our spoken map
        if (!patReactions.hasBeenSaid(damageWarnId)) {
            id = damageWarnId;
        } else {
            id = patReactions.getNextID(true);
        }
    } else {
        id = patReactions.getNextID(true);
    }

    // Ensures text only shows up once per ID if you check if it was already said,
    // or you can display it normally since getNextID() handles the queue rotation.
    Component reactionComponent = patReactions.getAvailableChats().get(id);
    if (reactionComponent != null && !patReactions.hasBeenSaid(id)) {
        patReactions.getSpokenChats().putIfAbsent("id", true);
        MutableComponent entityChat = this.getEntityChat(reactionComponent);
        player.displayClientMessage(entityChat, false);
    }

    applyRageBuff();

    return IExp9Logic.super.onPattedBy(patter, hand);
}



Map<String, Component> chats = new LinkedHashMap<>();
        chats.putIfAbsent("pat.damaga_after_warn",Component.translatable("entity_dialogues.changed_addon.exp9.pat.damage_after_warn"));
        for (int i = 1; i <= 3; i++) {
String key = "entity_dialogues.changed_addon.exp9.pat.type_" + i;
            chats.putIfAbsent("pat.type_" + i, Component.translatable(key));
        }

        this.patReactions = new EntityChatHandler<>(this, chats, true);