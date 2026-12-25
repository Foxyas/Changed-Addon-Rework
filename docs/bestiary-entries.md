# Bestiary Entries

Bestiary entries add lore data to one or more Changed transfur variants. They are data-driven datapack entries registered under the `bestiary_entries` registry.

The data is read in [BestiaryEntry.java](../src/main/java/net/foxyas/changedaddon/process/bestiary/BestiaryEntry.java) and matched to variants by [TransfurVariantHolder.java](../src/main/java/net/foxyas/changedaddon/process/variantsExtraStats/diets/TransfurVariantHolder.java).

## Where to place an entry

Add a JSON file to:

```text
data/<namespace>/bestiary_entries/<id>.json
```

For example:

```text
data/changed_addon/bestiary_entries/luminarctic_leopard.json
```

This creates a registry entry named:

```text
changed_addon:luminarctic_leopard
```

The mod already generates test entries in [BestiaryEntriesProvider.java](../src/main/java/net/foxyas/changedaddon/datagen/BestiaryEntriesProvider.java).

## Entry format

An entry contains the variants it describes, displayed text, unlock conditions, and a sorting value:

```json
{
  "variants": "changed:form_luminarctic_leopard/male",
  "title": {
    "text": "Luminarctic Leopard",
    "color": "gold"
  },
  "description": {
    "text": "A cold-adapted variant found around luminara crystals.",
    "italic": true
  },
  "condition": {
    "achievements": "changed_addon:crystal_adventurer",
    "reverse": false
  },
  "order": 10
}
```

### Fields

| Field         | Type                         | Required        | Description                                                       |
|---------------|------------------------------|-----------------|-------------------------------------------------------------------|
| `variants`    | string or string array       | Yes             | One or more transfur variant IDs or variant tags.                 |
| `title`       | text component               | Yes             | Heading displayed in the bestiary details.                        |
| `description` | text component               | Yes             | Lore displayed under the title.                                   |
| `condition`   | condition or condition array | Yes             | Conditions required to unlock the entry.                          |
| `order`       | integer                      | No; default `0` | Sorts entries for the bestiary. Lower values are displayed first. |

## Matching variants

A variant can be selected with its registry ID:

```json
"variants": "changed:form_gas_wolf/male"
```

Multiple variants can be assigned to one entry:

```json
"variants": [
  "changed:form_luminarctic_leopard/male",
  "changed:form_luminarctic_leopard/female"
]
```

A variant tag can be used by prefixing a tag location with `#`:

```json
"variants": "#changed_addon:latex_variant/wolf_like"
```

Tag paths point to the transfur variant tag registry. For example:

```text
data/changed_addon/tags/changed/latex_variant/wolf_like.json
```

The entry matches when `TransfurVariant.is(...)` matches at least one assigned variant or tag.

## Unlock conditions

Conditions use advancement completion:

```json
"condition": {
  "achievements": [
    "changed_addon:crystal_adventurer",
    "changed_addon:crystal_collector"
  ],
  "reverse": false
}
```

### Condition fields

| Field          | Type                                   | Required            | Description                                 |
|----------------|----------------------------------------|---------------------|---------------------------------------------|
| `achievements` | advancement ID or advancement ID array | No; default `[]`    | Every listed advancement must be completed. |
| `reverse`      | boolean                                | No; default `false` | Reverses the result of the condition.       |

For a normal condition:

- The entry is unlocked when all listed advancements are completed.
- With no achievements, the condition passes.

With `"reverse": true`:

- The entry is unlocked when the normal condition result is false.
- An empty achievement list therefore means the entry is locked.
- One or more achievements make the entry unlocked while at least one of the listed advancements is incomplete.

The condition field accepts one condition or a list. All conditions must pass:

```json
"condition": [
  {
    "achievements": "changed_addon:crystal_adventurer"
  },
  {
    "achievements": "minecraft:story/root",
    "reverse": true
  }
]
```

Creative/creative-mode players with `instabuild` enabled automatically unlock data-driven entries.

## Complete entry example

```json
{
  "variants": [
    "changed:form_gas_wolf/male",
    "changed:form_gas_wolf/female"
  ],
  "title": {
    "text": "Gas Wolf",
    "color": "gold"
  },
  "description": {
    "text": "> This entry uses the bestiary's blockquote display because the description begins with \"> \".",
    "italic": true
  },
  "condition": {
    "achievements": "changed_addon:wolfy_transfur",
    "reverse": false
  },
  "order": 20
}
```

A description beginning with `> ` is rendered as a highlighted blockquote in both bestiary screens. Other descriptions use the normal text component format.

## Text components

`title` and `description` use Minecraft text components. Simple JSON components are supported, including:

```json
"title": {
  "text": "Example Title",
  "bold": true,
  "color": "yellow"
}
```

```json
"description": {
  "text": "Example description",
  "italic": true
}
```

Translated text components can also be used:

```json
"title": {
  "translate": "bestiary.changed_addon.example.title"
}
```

Add the matching translation key to the mod's language files.

## Entity unlock fallback

In addition to data-driven entry conditions, the bestiary can unlock an entity through `IBestiaryEntityData`.

The default implementation currently unlocks an entity after the player has killed at least five of its entity type:

```java
stats.getValue(Stats.ENTITY_KILLED.get(getReferencedEntityType())) >= 5
```

This fallback is checked for both the selected entity and a referenced entity type. Entities and bosses can customize this behavior by overriding `isUnlocked(...)` or provide custom lore through `getBasicLore()` and `getBestiaryInfo()`.

The GUI unlock flow checks the data-driven entry for the selected variant first. If that entry is locked or unavailable, it may fall back to the entity data unlock check.

## Adding an entry in Java datagen

Entries can also be registered by datagen through `BootstapContext<BestiaryEntry>`:

```java
context.register(
    key("example"),
    new BestiaryEntry(
        List.of(
            new TransfurVariantHolder(
                ChangedTransfurVariants.GAS_WOLF_MALE.get()
            )
        ),
        Component.literal("Example Title").withStyle(ChatFormatting.GOLD),
        Component.literal("Example description").withStyle(ChatFormatting.ITALIC),
        List.of(new BestiaryCondition(
            List.of(ResourceLocation.parse("changed_addon:wolfy_transfur")),
            false
        )),
        10
    )
);
```

The `key(...)` helper should create a `ResourceKey<BestiaryEntry>` using `ChangedAddonBestiaryEntries.BESTIARY_ENTRIES_KEY`.

The entry is then emitted as a JSON file under:

```text
src/generated/resources/data/<namespace>/bestiary_entries/<id>.json
```

## Quick checklist

1. Choose a unique datapack entry ID.
2. Put the JSON in `data/<namespace>/bestiary_entries/`.
3. Set `variants` to exact transfur variant IDs or transfur variant tags.
4. Add a title and description text component.
5. Add an advancement condition, or use `"condition": {}` for no achievement requirement.
6. Set `order` if entry ordering matters.
7. Run or use a datapack reload and verify the entry appears in the registry.
